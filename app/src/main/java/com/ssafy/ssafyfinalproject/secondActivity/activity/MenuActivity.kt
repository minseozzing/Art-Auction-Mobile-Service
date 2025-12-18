package com.ssafy.ssafyfinalproject.secondActivity.activity

import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NdefMessage
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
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
import androidx.annotation.OptIn
import androidx.core.view.isVisible
import com.google.android.material.badge.BadgeDrawable
import com.google.android.material.badge.BadgeUtils
import com.google.android.material.badge.ExperimentalBadgeUtils

private const val TAG = "MenuActivity_싸피"
class MenuActivity : BaseActivity<ActivityMenuBinding>(ActivityMenuBinding::inflate) {
    // 배지 객체를 저장할 변수
    private var notificationBadge: BadgeDrawable? = null
    private lateinit var nAdapter: NfcAdapter
    private lateinit var pIntent: PendingIntent
    private lateinit var filters: Array<IntentFilter>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //nfc----------
        nAdapter = NfcAdapter.getDefaultAdapter(this)
        val i = Intent(this, MenuActivity::class.java)
        i.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        pIntent = PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_MUTABLE)

        val filter1 = IntentFilter(NfcAdapter.ACTION_NDEF_DISCOVERED)
        filter1.addDataType("text/*")
        filters = arrayOf(filter1)
        //--------------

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
    override fun onResume() {
        super.onResume()

        nAdapter.enableForegroundDispatch(this, pIntent, filters, null)
    }

    override fun onPause() {
        super.onPause()
        nAdapter.disableForegroundDispatch(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // 이후 다른 method에서 getIntent() 호출시 newIntent에서 받은 Intent를 사용하기 위함.
        // set하지 않으면 기존의 intent인 action Main이 나옴.
        setIntent(intent)
        getNFCData(getIntent())
    }

    private fun getNFCData(intent: Intent) {
        Toast.makeText(this, "수신 액션 : " + getIntent().action, Toast.LENGTH_SHORT).show()
        val action = intent.action
        Log.d(TAG, "getNFCData: " + action)
        if (action == NfcAdapter.ACTION_NDEF_DISCOVERED || action == NfcAdapter.ACTION_TECH_DISCOVERED || action == NfcAdapter.ACTION_TAG_DISCOVERED) {

            //dialog로 리뷰작성할 수 있도록 하기
        }

    }

    // ---------------------------------------------------------------
    // [추가됨] 툴바 메뉴 생성 (여기서 아이콘을 그립니다)
    // ---------------------------------------------------------------
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // res/menu/toolbar_menu.xml 파일을 만들어야 합니다!
        // 만약 파일명이 다르다면 R.menu.toolbar_menu 부분을 수정하세요.
        menuInflater.inflate(R.menu.menu_toolbar_notice_and_nfc, menu)

        // 메뉴가 그려진 직후 배지(숫자) 달기
        binding.toolbar.post {
            // R.id.action_notification은 menu xml에 있는 아이콘 ID여야 합니다.
            setupBadge(R.id.menu_toolbar_btn_notification, 5) // 테스트용 숫자 5
        }
        return true
    }

    // ---------------------------------------------------------------
    // [추가됨] 툴바 아이콘 클릭 이벤트
    // ---------------------------------------------------------------
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_toolbar_btn_notification -> {
                // TODO: 알림 클릭 시 동작 (예: 알림 화면으로 이동)
                // findNavController(R.id.nav_host_fragment_activity_menu).navigate(R.id.action_global_notification)

                // 클릭하면 숫자 지우기 (선택사항)
                updateBadgeCount(0)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // ---------------------------------------------------------------
    // [추가됨] 배지 생성 및 붙이기
    // ---------------------------------------------------------------
    @OptIn(ExperimentalBadgeUtils::class)
    private fun setupBadge(menuItemId: Int, count: Int) {
        // 배지가 없으면 새로 생성
        if (notificationBadge == null) {
            notificationBadge = BadgeDrawable.create(this)
        }

        notificationBadge?.let { badge ->
            badge.isVisible = count > 0 // 0보다 클 때만 보임
            badge.number = count

            // 배지 위치 조정 (필요하다면)
            // badge.horizontalOffset = 10
            // badge.verticalOffset = 10

            // 툴바의 특정 메뉴 아이템에 배지 부착
            try {
                BadgeUtils.attachBadgeDrawable(badge, binding.toolbar, menuItemId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 외부(Fragment 등)에서 배지 숫자를 변경할 때 호출할 함수
    @OptIn(ExperimentalBadgeUtils::class)
    fun updateBadgeCount(count: Int) {
        notificationBadge?.let { badge ->
            badge.number = count
            badge.isVisible = count > 0

            // 갱신을 위해 다시 부착 (아이디는 menu xml의 아이디와 같아야 함)
            BadgeUtils.attachBadgeDrawable(badge, binding.toolbar, R.id.menu_toolbar_btn_notification)
        }
    }


    // 뒤로가기 버튼 눌렀을 때 NavController 처리
    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_activity_menu)
        return navController.navigateUp() || super.onSupportNavigateUp()
    }


}