package com.ssafy.ssafyfinalproject.makeCode.activity

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.databinding.ActivityMainBinding
import com.ssafy.ssafyfinalproject.makeCode.fragment.StartUI.LoginFragment
import com.ssafy.ssafyfinalproject.makeCode.fragment.StartUI.SignUpFragment
import com.ssafy.ssafyfinalproject.makeCode.fragment.StartUI.StartFragment
import androidx.activity.addCallback
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ssafy.ssafyfinalproject.baseCode.base.BaseActivity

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
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
                else -> {
                    isEnabled = false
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