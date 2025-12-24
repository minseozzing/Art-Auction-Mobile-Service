package com.ssafy.ssafyfinalproject.util

import android.content.Context
import android.content.Intent
import androidx.navigation.NavController
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.firstActivity.activity.MainActivity

class NotificationRouter(private val context: Context) {

    data class NavigationArgs(val actionType: String?, val itemId: Int)

    fun parseNavigationArgs(intent: Intent?): NavigationArgs? {
        if (intent == null) return null
        val actionType = intent.getStringExtra("navigate_to")
            ?: intent.getStringExtra("actionType")
            ?: intent.getStringExtra("data1")
        val itemId = intent.getIntExtra("data_value", -1).let { value ->
            if (value != -1) value
            else intent.getStringExtra("itemId")?.toIntOrNull()
                ?: intent.getStringExtra("data2")?.toIntOrNull()
                ?: -1
        }
        return if (actionType.isNullOrBlank() && itemId == -1) null else NavigationArgs(actionType, itemId)
    }

    fun savePendingNavigation(args: NavigationArgs) {
        val pendingPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        pendingPref.edit()
            .putString(KEY_ACTION, args.actionType)
            .putInt(KEY_ITEM_ID, args.itemId)
            .apply()
    }

    fun buildLoginIntent(args: NavigationArgs): Intent {
        return Intent(context, MainActivity::class.java).apply {
            putExtra("navigate_to", args.actionType)
            putExtra("data_value", args.itemId)
        }
    }

    fun navigateToAuction(
        navController: NavController,
        selectAuctionTab: () -> Unit,
        itemId: Int
    ) {
        if (itemId <= 0) return
        selectAuctionTab()
        val bundle = android.os.Bundle().apply {
            putInt("item_id", itemId)
        }
        navController.navigate(R.id.auctionBiddingFragment, bundle)
    }

    companion object {
        private const val PREF_NAME = "pending_nav_pref"
        private const val KEY_ACTION = "navigate_to"
        private const val KEY_ITEM_ID = "data_value"
    }
}
