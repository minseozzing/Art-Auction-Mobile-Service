package com.ssafy.ssafyfinalproject.util

import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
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

class NotificationDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val context = requireContext()
        val store = NotificationStore(context)
        val notifications = store.getNotifications().toMutableList()

        if (notifications.isEmpty()) {
            Toast.makeText(context, "알림이 없습니다.", Toast.LENGTH_SHORT).show()
            dismiss()
        }

        val view = LayoutInflater.from(context)
            .inflate(R.layout.dialog_notification_list, null)

        val recyclerView = view.findViewById<RecyclerView>(R.id.listView)
        val btnClose = view.findViewById<Button>(R.id.btnClose)

        val adapter = NotificationAdapter(notifications) { notification ->
            store.remove(notification.id)
            val index = notifications.indexOf(notification)
            if (index != -1) {
                notifications.removeAt(index)
            }
            // HACK: This is not the most efficient way, but it's the simplest fix.
            (recyclerView.adapter as NotificationAdapter).updateData(notifications)

            // 🔴 빨간 점 갱신 요청
            requireContext().sendBroadcast(
                Intent("refresh_notification_badge")
            )

            if (notifications.isEmpty()) {
                dismiss()
            }
        }

        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter

        btnClose.setOnClickListener { dismiss() }

        return AlertDialog.Builder(context)
            .setTitle("알림 내역")
            .setView(view)
            .create()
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
        val text1: TextView = view.findViewById(android.R.id.text1)
        val text2: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = notifications[position]
        holder.text1.text = notification.title
        holder.text2.text = notification.body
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
