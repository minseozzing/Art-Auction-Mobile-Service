package com.ssafy.ssafyfinalproject.util

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class StoredNotification(
    val id: Long,
    val title: String,
    val body: String,
    val timestamp: Long
)

class NotificationStore(context: Context) {

    private val prefs =
        context.getSharedPreferences("notification_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LIST = "notification_list"
    }

    /** 알림 저장 */
    fun addNotification(title: String?, body: String?) {
        val list = getNotifications().toMutableList()

        list.add(
                StoredNotification(
                        id = System.currentTimeMillis(),
                        title = title ?: "알림",
                        body = body ?: "",
                        timestamp = System.currentTimeMillis()
                )
        )

        saveList(list)
    }

    /** 전체 조회 */
    fun getNotifications(): List<StoredNotification> {
        val json = prefs.getString(KEY_LIST, null) ?: return emptyList()
        val array = JSONArray(json)

        return (0 until array.length()).map {
            val obj = array.getJSONObject(it)
            StoredNotification(
                    id = obj.getLong("id"),
                    title = obj.getString("title"),
                    body = obj.getString("body"),
                    timestamp = obj.getLong("timestamp")
            )
        }
    }

    /** 개별 삭제 */
    fun remove(id: Long) {
        val filtered = getNotifications().filterNot { it.id == id }
        saveList(filtered)
    }

    /** 전체 삭제 */
    fun clear() {
        prefs.edit().remove(KEY_LIST).apply()
    }

    private fun saveList(list: List<StoredNotification>) {
        val array = JSONArray()
        list.forEach {
            array.put(
                    JSONObject().apply {
                        put("id", it.id)
                        put("title", it.title)
                        put("body", it.body)
                        put("timestamp", it.timestamp)
                    }
            )
        }
        prefs.edit().putString(KEY_LIST, array.toString()).commit()

    }

    /** 🔴 빨간 점 표시용 */
    fun hasUnread(): Boolean = getNotifications().isNotEmpty()
}
