package com.ssafy.ssafyfinalproject.secondActivity.activity

import android.content.Context
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.ai.Helper
import com.ssafy.ssafyfinalproject.baseCode.base.BaseActivity
import com.ssafy.ssafyfinalproject.databinding.ActivityMenuBinding
import com.ssafy.ssafyfinalproject.dto.ItemReview
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuctionViewModel
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.MyPageViewModel
import com.ssafy.ssafyfinalproject.util.HttpStatus
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

private const val TAG = "MenuActivity_싸피"

class MenuActivity :
    BaseActivity<ActivityMenuBinding>(ActivityMenuBinding::inflate) {

    private val auctionViewModel: AuctionViewModel by viewModels()
    private val myPageViewModel: MyPageViewModel by viewModels()

    private var currentDialog: AlertDialog? = null

    // NFC
    private var nfcAdapter: NfcAdapter? = null

    // Dialog View refs
    private var ivItemImage: ImageView? = null
    private var tvTitle: TextView? = null
    private var tvAuthor: TextView? = null
    private var tvContext: TextView? = null
    private var ratingBar: RatingBar? = null
    private var etReview: EditText? = null
    private var btnSubmit: Button? = null
    private var btnDelete: Button? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ===== On Device AI 세팅 =====
        Helper.initializeAsync(this)
        
        // ===== Navigation 유지 =====
        val navHostFragment =
            supportFragmentManager.findFragmentById(
                R.id.nav_host_fragment_activity_menu
            ) as NavHostFragment

        val navController = navHostFragment.navController
        binding.navView.setupWithNavController(navController)
        handleBackPress(navController)

        // NFC
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        observeViewModels()
    }

    // ===== 뒤로가기 처리 =====
    private fun handleBackPress(navController: NavController) {
        onBackPressedDispatcher.addCallback(this) {
            if (navController.currentDestination?.id == R.id.navigation_home) {
                moveTaskToBack(true)
            } else {
                navController.popBackStack()
            }
        }
    }

    // ===== NFC ReaderMode =====
    override fun onResume() {
        super.onResume()

        // 앱이 화면에 보이는 상태가 될 때 NFC 읽기 모드를 활성화한다.
        // - 사용자가 앱을 보고 있을 때만 NFC 태그를 읽도록 하기 위함
        // - 불필요한 백그라운드 NFC 처리 방지
        nfcAdapter?.enableReaderMode(
            this,

            // NFC 태그가 인식되면 호출되는 콜백
            // 콜백은 "백그라운드 스레드"에서 호출됨
            { tag -> handleTag(tag) },

            // 지원할 NFC 태그 타입들
            // A/B/F/V 대부분의 실물 NFC 태그 커버
            NfcAdapter.FLAG_READER_NFC_A or
                    NfcAdapter.FLAG_READER_NFC_B or
                    NfcAdapter.FLAG_READER_NFC_F or
                    NfcAdapter.FLAG_READER_NFC_V,
            null
        )
    }

    override fun onPause() {
        super.onPause()

        // 앱이 화면에서 사라질 때 NFC 읽기 모드를 비활성화한다.
        // - 다른 앱(NFC 결제, 교통카드 등)이 NFC를 사용할 수 있도록 하기 위함
        // - 백그라운드에서 의도치 않은 NFC 태깅 방지
        nfcAdapter?.disableReaderMode(this)
    }

    // ===== NFC 처리 핵심 =====
    private fun handleTag(tag: Tag) {
        try {
            val ndef = Ndef.get(tag) ?: return
            ndef.connect()

            val message = ndef.ndefMessage ?: return

            var itemId: Int? = null
            var userId: String? = null

            for (record in message.records) {
                val payload = String(record.payload, Charsets.UTF_8)
                val text = payload.drop(3) // 언어코드 제거

                when {
                    text.startsWith("itemId=") ->
                        itemId = text.substringAfter("itemId=").toIntOrNull()

                    text.startsWith("userId=") ->
                        userId = text.substringAfter("userId=")
                }
            }

            runOnUiThread {
                if (itemId == null) return@runOnUiThread

                Log.d(TAG, "NFC itemId=$itemId userId=$userId")

                // userId 있으면 → 수령
                if (!userId.isNullOrBlank()) {
                    handleItemWithUser(itemId!!, userId!!)
                } else {
                    // 없으면 → 리뷰 다이얼로그
                    val pref = getSharedPreferences("login_pref", MODE_PRIVATE)
                    val myUserId = pref.getString("userId", null) ?: return@runOnUiThread
                    showReviewDialog(itemId!!, myUserId)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "NFC 처리 오류", e)
        }
    }

    // ===== 수령 처리 =====
    private fun handleItemWithUser(itemId: Int, userId: String) {

        val pref = getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        val myUserId = pref.getString("userId", null) ?: return

        if (userId != myUserId) {
            Toast.makeText(this, "수령 대상자가 아닙니다.", Toast.LENGTH_SHORT).show()
            return
        }

        myPageViewModel.confirmReceive(itemId, userId)
    }

    // ===== 리뷰 다이얼로그 =====
    private fun showReviewDialog(itemId: Int, userId: String) {

        auctionViewModel.getSelectedItem(itemId)
        myPageViewModel.loadReviewByItemAndUser(itemId, userId)

        val dialogView = layoutInflater.inflate(R.layout.dialog_review_nfc, null)

        ivItemImage = dialogView.findViewById(R.id.iv_item_image)
        tvTitle = dialogView.findViewById(R.id.tv_item_title)
        tvAuthor = dialogView.findViewById(R.id.tv_author_name)
        tvContext = dialogView.findViewById(R.id.tv_item_context)
        ratingBar = dialogView.findViewById(R.id.ratingBar)
        etReview = dialogView.findViewById(R.id.etReview)

        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        btnDelete = dialogView.findViewById(R.id.btnDelete)
        btnSubmit = dialogView.findViewById(R.id.btnSubmit)

        currentDialog?.dismiss()
        currentDialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        currentDialog?.show()

        btnCancel.setOnClickListener {
            currentDialog?.dismiss()
        }

        btnSubmit?.setOnClickListener {
            val rating = ratingBar?.rating?.toInt() ?: 0
            val content = etReview?.text?.toString() ?: ""

            if (rating == 0) {
                Toast.makeText(this, "별점을 선택하세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val review = ItemReview(
                itemId = itemId,
                userId = userId,
                starRating = rating,
                review = content
            )

            if (myPageViewModel.fetchedReview.value == null) {
                myPageViewModel.createReview(itemId, review)
            } else {
                myPageViewModel.updateReview(itemId, review)
            }
        }

        btnDelete?.setOnClickListener {
            myPageViewModel.deleteReview(itemId, userId)
        }
    }

    // ===== ViewModel Observe =====
    private fun observeViewModels() {

        auctionViewModel.selectedItem.observe(this) { item ->
            if (currentDialog == null || item == null) return@observe

            tvTitle?.text = item.title
            tvAuthor?.text = item.author ?: ""
            tvContext?.text = item.context ?: ""

            val imageUrl =
                "${ApplicationClass.SERVER_URL}images/auction/${item.image}"

            Glide.with(this)
                .load(imageUrl)
                .into(ivItemImage!!)
        }

        myPageViewModel.fetchedReview.observe(this) { review ->
            if (currentDialog == null) return@observe

            if (review == null) {
                ratingBar?.rating = 0f
                etReview?.setText("")
                btnSubmit?.text = "등록"
                btnDelete?.visibility = View.GONE
            } else {
                ratingBar?.rating = review.starRating.toFloat()
                etReview?.setText(review.review)
                btnSubmit?.text = "수정"
                btnDelete?.visibility = View.VISIBLE
            }
        }

        myPageViewModel.operationResult.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "처리 완료", Toast.LENGTH_SHORT).show()
                currentDialog?.dismiss()
            }
        }

        myPageViewModel.receiveStatusCode.observe(this) { code ->
            when(code) {
                HttpStatus.OK -> {
                    Toast.makeText(this, "수령 완료", Toast.LENGTH_SHORT).show()

                    // 미수령 목록 갱신 요청
                    myPageViewModel.notifyUnreceivedChanged()
                }
                HttpStatus.BAD_REQUEST -> {
                    Toast.makeText(this, "이미 수령된 상품 입니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /* ===== FCM 토큰 업로드 (기존 유지) ===== */
    companion object {

        fun uploadToken(userId: String, token: String) {
            val serverUrl = ApplicationClass.SERVER_URL + "token/$userId"

            Thread {
                try {
                    val conn = URL(serverUrl).openConnection() as HttpURLConnection
                    conn.requestMethod = "POST"
                    conn.doOutput = true

                    BufferedWriter(OutputStreamWriter(conn.outputStream)).use {
                        it.write("token=$token&deviceType=android")
                    }

                    conn.inputStream.bufferedReader().use {
                        Log.d(TAG, "uploadToken success: ${it.readText()}")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "uploadToken 실패", e)
                }
            }.start()
        }
    }
}
