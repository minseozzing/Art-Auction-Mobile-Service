package com.ssafy.ssafyfinalproject.util

import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.ssafyfinalproject.R

private const val TAG = "NotificationDialogFragm_싸피"
class NotificationDialogFragment : DialogFragment() {

    private lateinit var adapter: NotificationAdapter

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val context = requireContext()
        val store = NotificationStore(context)

        val view = LayoutInflater.from(context)
            .inflate(R.layout.dialog_notification_list, null)

        val recyclerView = view.findViewById<RecyclerView>(R.id.listView)
        val btnClose = view.findViewById<Button>(R.id.btnClose)

        adapter = NotificationAdapter(mutableListOf()) { notification ->
            store.remove(notification.id)
            refresh()
        }

        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter

        btnClose.setOnClickListener { dismiss() }

        refresh() // ⭐ 여기서 실제 로딩

        return AlertDialog.Builder(context)
            .setView(view)
            .create()
    }

    private fun refresh() {
        val store = NotificationStore(requireContext())
        val list = store.getNotifications().toMutableList()

        Log.d(TAG, "refresh: ${list}")

        if (list.isEmpty()) {
            dismiss()
            return
        }

        adapter.updateData(list)

        requireContext().sendBroadcast(
                Intent("refresh_notification_badge")
        )
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        requireContext().sendBroadcast(
                Intent("refresh_notification_badge")
        )
    }
}


class NotificationAdapter(
    private var notifications: MutableList<StoredNotification>,
    private val onItemClick: (StoredNotification) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.title)
        val body: TextView = view.findViewById(R.id.body)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = notifications[position]
        holder.title.text = notification.title
        holder.body.text = notification.body

        holder.itemView.setOnClickListener {
            onItemClick(notification)
        }
    }


    override fun getItemCount() = notifications.size

    fun updateData(newNotifications: MutableList<StoredNotification>) {
        notifications = newNotifications
        notifyDataSetChanged()
    }
}
