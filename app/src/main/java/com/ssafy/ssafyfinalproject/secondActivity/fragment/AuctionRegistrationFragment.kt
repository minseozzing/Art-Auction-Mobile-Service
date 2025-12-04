package com.ssafy.ssafyfinalproject.secondActivity.activity

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseActivity
import com.ssafy.ssafyfinalproject.databinding.ActivityMenuBinding

class MenuActivity : BaseActivity<ActivityMenuBinding>(ActivityMenuBinding::inflate) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 키보드 인셋 적용 (Activity 루트에)
        applyKeyboardInsets(binding.root)

        val navController = findNavController(R.id.nav_host_fragment_activity_menu)

        setSupportActionBar(binding.toolbar)

        // 바텀 네비와 NavController 연결
        binding.navView.setupWithNavController(navController)

        // AppBarConfiguration: 바텀 네비에 있는 최상위 destination 설정
        val topLevelDestinations = setOf(
            R.id.navigation_home,
            R.id.nav_auction_graph, // Nested Graph 기준
            R.id.navigation_my_page,
            R.id.navigation_ai
        )
        val appBarConfiguration = AppBarConfiguration(topLevelDestinations)
        setupActionBarWithNavController(navController, appBarConfiguration)

        // 시스템 뒤로가기 처리
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val currentDest = navController.currentDestination?.id
                val auctionGraphDestinations =
                    setOf(R.id.navigation_auction, R.id.auctionBiddingFragment, R.id.auction_registration)

                // 현재 destination이 Nested Graph 내부면 pop
                if (auctionGraphDestinations.contains(currentDest)) {
                    navController.popBackStack()
                } else {
                    // 백그라운드에 넣기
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

    private fun applyKeyboardInsets(targetView: android.view.View) {
        ViewCompat.setOnApplyWindowInsetsListener(targetView) { view, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            val imeVisible = insets.isVisible(WindowInsetsCompat.Type.ime())

            view.updatePadding(
                left = view.paddingLeft,
                top = view.paddingTop,
                right = view.paddingRight,
                bottom = if (imeVisible) imeInsets.bottom else systemBarsInsets.bottom
            )

            insets
        }
    }
}
