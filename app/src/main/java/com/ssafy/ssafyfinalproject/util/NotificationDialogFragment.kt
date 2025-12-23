package com.ssafy.ssafyfinalproject.util

import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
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

        val listView = view.findViewById<ListView>(R.id.listView)
        val btnClose = view.findViewById<Button>(R.id.btnClose)

        val adapter = object : ArrayAdapter<StoredNotification>(
                context,
                android.R.layout.simple_list_item_2,
                android.R.id.text1,
                notifications
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent)
                v.findViewById<TextView>(android.R.id.text1).text = notifications[position].title
                v.findViewById<TextView>(android.R.id.text2).text = notifications[position].body
                return v
            }
        }

        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            store.remove(notifications[position].id)
            notifications.removeAt(position)
            adapter.notifyDataSetChanged()

            // 🔴 빨간 점 갱신 요청
            requireContext().sendBroadcast(
                    Intent("refresh_notification_badge")
            )

            if (notifications.isEmpty()) {
                dismiss()
            }
        }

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
