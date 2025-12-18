package com.ssafy.ssafyfinalproject.firstActivity.activity

import android.content.Context
import android.content.Intent
import android.nfc.NdefMessage
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.NfcA
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.ssafy.ssafyfinalproject.databinding.ActivityMainBinding
import com.ssafy.ssafyfinalproject.firstActivity.fragment.LoginFragment
import com.ssafy.ssafyfinalproject.firstActivity.fragment.SignUpFragment
import com.ssafy.ssafyfinalproject.firstActivity.fragment.StartFragment
import androidx.activity.addCallback
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ssafy.ssafyfinalproject.baseCode.base.BaseActivity
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity

private const val TAG = "MainActivity_싸피"
class MainActivity : BaseActivity<ActivityMainBinding>(ActivityMainBinding::inflate) {

    private lateinit var  splashScreen: SplashScreen
    private var keepSplashOnScreen = true

    override fun onCreate(savedInstanceState: Bundle?) {

        splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { keepSplashOnScreen }

        super.onCreate(savedInstanceState)

        // 2초 후에 Splash 해제
        Handler(Looper.getMainLooper()).postDelayed({
            keepSplashOnScreen = false
        }, 2_000)

        if(intent.action == NfcAdapter.ACTION_NDEF_DISCOVERED)
        {
            changeFragment(LOGIN_FRAGMENT)

            val message = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)

            message?.forEach {
                val message = it as NdefMessage
                Log.d(TAG, "onCreate: ${message.records.size}")

                message.records.forEachIndexed { index, record ->
                    Log.d(TAG, "ndefRecord[$index] :  id : ${String(record.id)}")
                    Log.d(TAG, "ndefRecord[$index] :  type : ${String(record.type)}")
                    Log.d(TAG, "ndefRecord[$index] :  tnf : ${record.tnf}")
                    Log.d(TAG, "ndefRecord[$index] :  payload : ${String(record.payload)}")
                    Log.d(TAG, "ndefRecord[$index] :  payload : ${String(record.payload, 3, record.payload.size - 3)}")
                }
            }

            return;
        }

        changeFragment(START_FRAGMENT)


        // 뒤로 버튼을 누른 경우 현재 MainActivity에 붙어 있는 Fragment가
        // 로그인, 회원가입이면 시작 화면으로 이동하게 만들고
        // 시작 화면이면 뒤로 가기 버튼이 동작 됨
        // (민서야 신기하네~~ 뒤로 버튼 동작도 조작할 수 있다 ㄷㄷ)
        onBackPressedDispatcher.addCallback(this) {
            val current = supportFragmentManager.findFragmentById(binding.mainFragment.id)

            when(current) {
                is LoginFragment, is SignUpFragment -> {
                    changeFragment(START_FRAGMENT)
                }
                is StartFragment -> {
                    moveTaskToBack(true)
                    onBackPressedDispatcher.onBackPressed()
                }
                else -> {
                    onBackPressedDispatcher.onBackPressed()
                }

            }
        }
    }

    fun changeFragment(fragment: Int, id : Int = -1, actionFlag : Int = -1) {
        val transaction = supportFragmentManager.beginTransaction()

        // 선택된 넘버의 Fragment를 생성해 가져온다.
        val newFragment = when(fragment) {
            START_FRAGMENT -> StartFragment.newInstance(id, actionFlag)
            SIGNUP_FRAGMENT -> SignUpFragment.newInstance(id, actionFlag)
            LOGIN_FRAGMENT -> LoginFragment.newInstance(id, actionFlag)
            else -> return
        }

        //newFragment로 traction이 교체되도록 구현
        transaction.replace(binding.mainFragment.id, newFragment).commit()
    }

    companion object{
        const val START_FRAGMENT = 1
        const val SIGNUP_FRAGMENT = 2
        const val LOGIN_FRAGMENT = 3
    }
}