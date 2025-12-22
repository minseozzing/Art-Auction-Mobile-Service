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

        changeFragment(START_FRAGMENT)
        routeNfcToLogin(intent)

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
        routeNfcToLogin(intent)
    }

    private fun routeNfcToLogin(intent: Intent?) {
        if (intent == null) return

        val action = intent.action
        val isNfc =
            action == NfcAdapter.ACTION_TAG_DISCOVERED ||
                    action == NfcAdapter.ACTION_TECH_DISCOVERED ||
                    action == NfcAdapter.ACTION_NDEF_DISCOVERED

        if (!isNfc) return

        val bundle = Bundle().apply {
            putParcelable("nfc_intent", intent)
        }

        changeFragment(LOGIN_FRAGMENT, bundle)
    }

    fun changeFragment(fragment: Int, bundle: Bundle? = null) {
        val newFragment = when (fragment) {
            START_FRAGMENT -> StartFragment()
            LOGIN_FRAGMENT -> LoginFragment().apply { arguments = bundle }
            SIGNUP_FRAGMENT -> SignUpFragment()
            else -> return
        }

        supportFragmentManager.beginTransaction()
            .replace(binding.mainFragment.id, newFragment)
            .commit()
    }

    companion object {
        const val START_FRAGMENT = 1
        const val LOGIN_FRAGMENT = 2
        const val SIGNUP_FRAGMENT = 3
    }
}
