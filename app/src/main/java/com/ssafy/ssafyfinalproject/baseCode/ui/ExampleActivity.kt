package com.ssafy.ssafyfinalproject.baseCode.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseActivity
import com.ssafy.ssafyfinalproject.baseCode.ui.home.ExampleHomeFragment
import com.ssafy.ssafyfinalproject.baseCode.ui.myPage.ExampleMyPageFragment
import com.ssafy.ssafyfinalproject.databinding.ExampleActivityBinding

class ExampleActivity :
    BaseActivity<ExampleActivityBinding>(ExampleActivityBinding::inflate) {

    private lateinit var splashScreen: SplashScreen
    private var keepSplashOnScreen = true

    override fun onCreate(savedInstanceState: Bundle?) {
        // SplashScreen 설치는 super.onCreate() 전에
        splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { keepSplashOnScreen }

        super.onCreate(savedInstanceState)

        // 2초 후에 Splash 해제
        Handler(Looper.getMainLooper()).postDelayed({
            keepSplashOnScreen = false
        }, 2_000)

        // 첫 화면: HomeFragment
        supportFragmentManager.beginTransaction()
            .replace(R.id.main_frm, ExampleHomeFragment())
            .commitAllowingStateLoss()

        // BottomNavigation 선택 처리
        binding.mainBtmNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_main_btm_nav_home -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, ExampleHomeFragment())
                        .commitAllowingStateLoss()
                    true
                }
                R.id.menu_main_btm_nav_my_page -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, ExampleMyPageFragment())
                        .commitAllowingStateLoss()
                    true
                }
                else -> false
            }
        }
    }
}
