package com.ssafy.ssafyfinalproject.secondActivity.activity

import android.os.Bundle
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseActivity
import com.ssafy.ssafyfinalproject.databinding.ActivityMenuBinding
import androidx.activity.OnBackPressedCallback
import androidx.activity.addCallback

class MenuActivity : BaseActivity<ActivityMenuBinding>(ActivityMenuBinding::inflate) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val navController = findNavController(R.id.nav_host_fragment_activity_menu)

        setSupportActionBar(binding.toolbar)

        // 바텀 네비와 NavController 연결
        binding.navView.setupWithNavController(navController)

        // AppBarConfiguration: 바텀 네비에 있는 최상위 destination 설정
        val topLevelDestinations = setOf(
            R.id.nav_home_graph,
            R.id.nav_auction_graph, // Nested Graph 기준
            R.id.navigation_my_page,
            R.id.navigation_ai
        )
        val appBarConfiguration = AppBarConfiguration(topLevelDestinations)
        setupActionBarWithNavController(navController, appBarConfiguration)

        // 시스템 뒤로가기 처리
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val navController = findNavController(R.id.nav_host_fragment_activity_menu)
                if (!navController.navigateUp()) {
                    moveTaskToBack(true)
                }
            }
        })
    }
    // 뒤로가기 버튼 눌렀을 때 NavController 처리
    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_activity_menu)
        return navController.navigateUp() || super.onSupportNavigateUp()
    }


}