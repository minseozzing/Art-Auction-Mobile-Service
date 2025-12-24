package com.ssafy.ssafyfinalproject.firstActivity.activity

import android.content.Context
import android.content.Intent
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.addCallback
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ssafy.ssafyfinalproject.baseCode.base.BaseActivity
import com.ssafy.ssafyfinalproject.databinding.ActivityMainBinding
import com.ssafy.ssafyfinalproject.firstActivity.fragment.LoginFragment
import com.ssafy.ssafyfinalproject.firstActivity.fragment.SignUpFragment
import com.ssafy.ssafyfinalproject.firstActivity.fragment.StartFragment
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.util.UserSessionStore

private const val TAG = "MainActivity_싸피"

class MainActivity :
    BaseActivity<ActivityMainBinding>(ActivityMainBinding::inflate) {

    private lateinit var splashScreen: SplashScreen
    private var keepSplashOnScreen = true

    // NFC 결과 저장
    private var itemId: String? = null
    private var userId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { keepSplashOnScreen }
        super.onCreate(savedInstanceState)

        Handler(Looper.getMainLooper()).postDelayed({
            keepSplashOnScreen = false
        }, 1500)

        val handledNotification = handleNotificationIntent(intent)
        if (!handledNotification) {
            changeFragment(START_FRAGMENT)
            handleNfcIntent(intent)
        }

        // 뒤로가기 처리
        onBackPressedDispatcher.addCallback(this) {
            val current =
                supportFragmentManager.findFragmentById(binding.mainFragment.id)

            when (current) {
                is LoginFragment, is SignUpFragment ->
                    changeFragment(START_FRAGMENT)

                is StartFragment ->
                    moveTaskToBack(true)

                else -> {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val handledNotification = handleNotificationIntent(intent)
        if (!handledNotification) {
            handleNfcIntent(intent)
        }
    }

    private fun handleNotificationIntent(intent: Intent?): Boolean {
        if (intent == null) return false

        Log.d(TAG, "handleNotificationIntent extras=" + intent.extras?.keySet())
        val actionType = resolveActionType(intent)
        val dataValue = resolveDataValue(intent)
        Log.d(TAG, "handleNotificationIntent actionType=$actionType dataValue=$dataValue")

        if (actionType.isNullOrBlank() && dataValue == -1) return false

        val pendingPref = getSharedPreferences("pending_nav_pref", Context.MODE_PRIVATE)
        pendingPref.edit()
            .putString("navigate_to", actionType)
            .putInt("data_value", dataValue)
            .apply()

        val savedUserId = getSavedUserId()

        if (savedUserId.isNullOrBlank()) {
            changeFragment(LOGIN_FRAGMENT)
            return true
        }

        startActivity(Intent(this, MenuActivity::class.java).apply {
            putExtra("navigate_to", actionType)
            putExtra("data_value", dataValue)
            addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            )
        })
        finish()
        return true
    }

    private fun handleNfcIntent(intent: Intent?) {
        if (intent == null) return

        val action = intent.action ?: return
        if (action != NfcAdapter.ACTION_NDEF_DISCOVERED &&
            action != NfcAdapter.ACTION_TAG_DISCOVERED &&
            action != NfcAdapter.ACTION_TECH_DISCOVERED
        ) return

        val (localItemId, localUserId) = parseFromIntent(intent)
        Log.d(TAG, "NFC itemId=$localItemId userId=$localUserId")

        afterParsed(localItemId, localUserId)
    }

    private fun afterParsed(localItemId: String?, localUserId: String?) {
        if (localItemId.isNullOrBlank()) return

        itemId = localItemId
        userId = localUserId

        val savedUserId = getSavedUserId()

        // 로그인 안 돼 있으면 MenuActivity 이동 금지
        if (savedUserId.isNullOrBlank()) {
            changeFragment(LOGIN_FRAGMENT)
            return
        }

        // 로그인 되어 있을 때만 MenuActivity 이동
        startActivity(Intent(this, MenuActivity::class.java).apply {
            putExtra("itemId", itemId)
            putExtra("userId", userId)
            addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            )
        })
        finish()
    }

    private fun parseFromIntent(intent: Intent): Pair<String?, String?> {
        val raw = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)
            ?: return null to null
        val first = raw.firstOrNull() as? NdefMessage ?: return null to null
        return parseFromMessage(first)
    }

    private fun parseFromMessage(msg: NdefMessage): Pair<String?, String?> {
        var localItemId: String? = null
        var localUserId: String? = null

        msg.records.forEach { record ->
            if (record.tnf == NdefRecord.TNF_WELL_KNOWN &&
                record.type.contentEquals(NdefRecord.RTD_TEXT)
            ) {
                val text = readText(record.payload)
                when {
                    text.startsWith("itemId=", true) ->
                        localItemId = text.substringAfter("=").trim()

                    text.startsWith("userId=", true) ->
                        localUserId =
                            text.substringAfter("=").trim().ifBlank { null }
                }
            }
        }
        return localItemId to localUserId
    }

    // NFC Text Record 디코딩
    private fun readText(payload: ByteArray): String {
        if (payload.isEmpty()) return ""
        val status = payload[0].toInt()
        val langLen = status and 0x3F
        val start = 1 + langLen
        return String(payload, start, payload.size - start, Charsets.UTF_8).trim()
    }

    fun changeFragment(fragment: Int) {
        val newFragment = when (fragment) {
            START_FRAGMENT -> StartFragment()
            LOGIN_FRAGMENT -> LoginFragment()
            SIGNUP_FRAGMENT -> SignUpFragment()
            else -> return
        }

        supportFragmentManager.beginTransaction()
            .replace(binding.mainFragment.id, newFragment)
            .commit()
    }

    private fun getSavedUserId(): String? {
        return UserSessionStore(this).getUserId()
    }

    private fun resolveActionType(intent: Intent): String? {
        return intent.getStringExtra("navigate_to")
            ?: intent.getStringExtra("actionType")
            ?: intent.getStringExtra("data1")
    }

    private fun resolveDataValue(intent: Intent): Int {
        val direct = intent.getIntExtra("data_value", -1)
        if (direct != -1) return direct
        return intent.getStringExtra("itemId")?.toIntOrNull()
            ?: intent.getStringExtra("data2")?.toIntOrNull()
            ?: -1
    }

    companion object {
        const val START_FRAGMENT = 1
        const val LOGIN_FRAGMENT = 2
        const val SIGNUP_FRAGMENT = 3
    }
}
