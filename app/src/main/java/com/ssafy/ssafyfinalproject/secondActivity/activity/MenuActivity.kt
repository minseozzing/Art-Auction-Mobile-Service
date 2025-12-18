package com.ssafy.ssafyfinalproject.secondActivity.activity

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NdefMessage
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.TextView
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
import androidx.activity.viewModels
import androidx.annotation.OptIn
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.google.android.material.badge.BadgeDrawable
import com.google.android.material.badge.BadgeUtils
import com.google.android.material.badge.ExperimentalBadgeUtils
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.dto.ItemReview
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuctionViewModel
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.MyPageViewModel

private const val TAG = "MenuActivity_싸피"
class MenuActivity : BaseActivity<ActivityMenuBinding>(ActivityMenuBinding::inflate) {
    private val viewModel: MyPageViewModel by viewModels()
    private val auctionViewModel: AuctionViewModel by viewModels()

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
        val action = intent.action
        Log.d(TAG, "getNFCData action: $action")

        if (
            action == NfcAdapter.ACTION_NDEF_DISCOVERED ||
            action == NfcAdapter.ACTION_TECH_DISCOVERED ||
            action == NfcAdapter.ACTION_TAG_DISCOVERED
        ) {

            val rawMessages =
                intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)

            if (rawMessages == null || rawMessages.isEmpty()) {
                Toast.makeText(this, "NFC 데이터가 없습니다", Toast.LENGTH_SHORT).show()
                return
            }

            val ndefMessage = rawMessages[0] as NdefMessage
            val record = ndefMessage.records[0]

            val payload = record.payload

            // ⭐️ Text Record 디코딩
            val text = parseTextRecord(payload)

            Log.d(TAG, "NFC payload text: $text")

            // 예: NFC에 itemId만 들어있다면
            val itemId = text.toIntOrNull()

            if (itemId != null) {
                showReviewDialog(itemId)
            } else {
                Toast.makeText(this, "유효하지 않은 NFC 데이터", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun parseTextRecord(payload: ByteArray): String {
        /*
         * payload 구조
         * [0] : 상태 바이트 (언어 코드 길이)
         * [1..n] : 언어 코드
         * [n+1..] : 실제 텍스트
         */

        val languageCodeLength = payload[0].toInt() and 0x3F
        return String(
            payload,
            languageCodeLength + 1,
            payload.size - languageCodeLength - 1,
            Charsets.UTF_8
        )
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

    // 다이얼로그 띄우는 함수
    private fun showReviewDialog(itemId: Int?) {
        // 필수 체크
        if (itemId == null) {
            Toast.makeText(this, "아이템 정보를 불러올 수 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        // SharedPreferences에서 userId 가져오기
        val sharedPref = this.getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        val userId = sharedPref.getString("userId", null)
        if (userId == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show()
            return
        }
        // 서버에서 리뷰 로드 요청 (null이면 없음)
        viewModel.loadReviewByItemAndUser(itemId, userId)
        auctionViewModel.getSelectedItem(itemId)

        val dialogView = layoutInflater.inflate(R.layout.dialog_review_nfc, null)
        val ratingBar = dialogView.findViewById<RatingBar>(R.id.ratingBar)
        val etReview = dialogView.findViewById<EditText>(R.id.etReview)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnDelete = dialogView.findViewById<Button>(R.id.btnDelete)
        val btnSubmit = dialogView.findViewById<Button>(R.id.btnSubmit)
        val tvItemTitle = dialogView.findViewById<TextView>(R.id.tv_item_title)
        val tvAuthor = dialogView.findViewById<TextView>(R.id.tv_author_name)
        val tvContext = dialogView.findViewById<TextView>(R.id.tv_item_context)

        auctionViewModel.selectedItem.observe(this) { item ->
            if (item == null) return@observe

            val imageUrl =
                "${ApplicationClass.SERVER_URL}images/auction/${item.image}"

            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.placeholder)
                .into(dialogView.findViewById(R.id.iv_item_image))

            tvItemTitle.text = "작품: ${item.title}"
            tvAuthor.text = "작가: ${item.author}"
            tvContext.text = item.context
        }


        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        // 다이얼로그 표시
        dialog.show()
        // fetchedReview를 한 번만 관찰해서 UI 초기화 (observer 제거)
        val fetchedObserver = object : androidx.lifecycle.Observer<ItemReview?> {
            override fun onChanged(fetched: ItemReview?) {
                // 초기 값 채우기 (null-safe)
                ratingBar.rating = fetched?.starRating?.toFloat() ?: 0f
                etReview.setText(fetched?.review ?: "")

                // UI: 있으면 수정 모드, 없으면 등록 모드
                if (fetched == null) {
                    btnDelete.visibility = View.GONE
                    btnSubmit.text = "등록"
                } else {
                    btnDelete.visibility = View.VISIBLE
                    btnSubmit.text = "수정"
                }
            }
        }
        viewModel.fetchedReview.observe(this, fetchedObserver)



        dialog.setOnDismissListener {
            viewModel.fetchedReview.removeObserver(fetchedObserver)
            auctionViewModel.selectedItem.removeObservers(this)
        }


        // 취소는 단순히 닫기
        btnCancel.setOnClickListener {
            dialog.dismiss() }

        // 등록/수정 버튼 클릭 처리
        btnSubmit.setOnClickListener {
            val star = ratingBar.rating.toInt()
            val reviewText = etReview.text.toString().trim()

            if (reviewText.isBlank()) {
                Toast.makeText(this, "리뷰 내용을 입력하세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 현재 로드된 리뷰가 있는지 확인하여 create/update 결정
            val existing = viewModel.fetchedReview.value

            // author: 닉네임 있으면 사용, 없으면 userId
            val author = viewModel.myInfo.value?.nickname ?: userId

            val dto = ItemReview(
                itemId = itemId,
                userId = userId,
                author = author,
                starRating = star,
                review = reviewText
            )

            if (existing == null) {
                // 생성
                viewModel.createReview(itemId, dto)
            } else {
                // 수정
                viewModel.updateReview(itemId, dto)
            }

            // operationResult를 한 번만 관찰하여 결과 반영
            val opObserver = object : androidx.lifecycle.Observer<Boolean> {
                override fun onChanged(value: Boolean) {
                    if (value == true) {
                        Toast.makeText(
                            this@MenuActivity,
                            if (existing == null) "리뷰 등록 완료" else "리뷰 수정 완료",
                            Toast.LENGTH_SHORT
                        ).show()
                        // 필요 시 리스트/뷰 갱신 호출 (viewModel.fetchMyInfo 등)
                    } else {
                        Toast.makeText(this@MenuActivity, "작업 실패", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                    viewModel.operationResult.removeObserver(this)
                }
            }
            viewModel.operationResult.observe(this, opObserver)
        }

        // 삭제 버튼 클릭 (existing이 null이면 이미 숨겨져 있음)
        btnDelete.setOnClickListener {
            // 안전 체크: itemId, userId 필요
            val existing = viewModel.fetchedReview.value
            if (existing == null) {
                Toast.makeText(this, "삭제할 리뷰가 없습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 삭제 요청
            viewModel.deleteReview(itemId, userId)

            // 결과 한 번만 관찰
            val delObserver = object : androidx.lifecycle.Observer<Boolean> {
                override fun onChanged(value: Boolean) {
                    if (value == true) {
                        Toast.makeText(this@MenuActivity, "리뷰 삭제 완료", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@MenuActivity, "삭제 실패", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                    viewModel.operationResult.removeObserver(this)
                }
            }
            viewModel.operationResult.observe(this, delObserver)
        }
    }




}