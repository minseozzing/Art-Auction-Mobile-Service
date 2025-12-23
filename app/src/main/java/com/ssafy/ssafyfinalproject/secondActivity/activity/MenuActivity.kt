package com.ssafy.ssafyfinalproject.secondActivity.activity

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.*
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SwitchCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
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
import com.ssafy.ssafyfinalproject.firstActivity.activity.MainActivity
import com.ssafy.ssafyfinalproject.secondActivity.beacon.BeaconManager
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuctionViewModel
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.MyPageViewModel
import com.ssafy.ssafyfinalproject.util.HttpStatus
import com.ssafy.ssafyfinalproject.util.NotificationDialogFragment
import com.ssafy.ssafyfinalproject.util.NotificationStore
import com.ssafy.ssafyfinalproject.util.PermissionChecker
import java.io.BufferedWriter
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

private const val TAG = "MenuActivity_싸피"
private const val BEACON_NOTIFICATION_CHANNEL_ID = "BEACON_CHANNEL_V2"

class MenuActivity : BaseActivity<ActivityMenuBinding>(ActivityMenuBinding::inflate) {

    private val auctionViewModel: AuctionViewModel by viewModels()
    private val myPageViewModel: MyPageViewModel by viewModels()
    private lateinit var beaconScanner: BeaconManager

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
    private lateinit var sharedUserId : String
    private lateinit var permissionChecker: PermissionChecker
    private lateinit var navController: NavController


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        val pref = getSharedPreferences("login_pref", MODE_PRIVATE)
        sharedUserId = pref.getString("userId", null) ?: ""

        if (sharedUserId.isBlank()) {
            redirectToLoginIfNeeded(intent)
            finish()
            return
        }

        // PermissionChecker 초기화
        permissionChecker = PermissionChecker(this)

        checkNotificationPermission()

        Helper.initializeAsync(this)

        // BeaconManager 초기화
        beaconScanner = BeaconManager(this) { message ->
            showBeaconNotification(message)
        }

        // ===== Navigation 유지 =====
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_activity_menu) as NavHostFragment
        navController = navHostFragment.navController
        binding.navView.setupWithNavController(navController)

        handleBackPress(navController)

        handleNotificationNavigation(intent)

        // NFC 어댑터 초기화
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        observeViewModels()

        setupToolbarMenu()
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationNavigation(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        beaconScanner.stopScanning()
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Log.d(TAG, "알림 권한 체크 불필요 (Android 12 이하)")
            return
        }

        val permissions = arrayOf(Manifest.permission.POST_NOTIFICATIONS)

        if (permissionChecker.checkPermission(this, permissions)) {
            Log.d(TAG, "알림 권한 이미 허용됨")
        } else {
            permissionChecker.setOnGrantedListener {
                Log.d(TAG, "알림 권한 허용됨")
            }
            permissionChecker.requestPermissionLauncher.launch(permissions)
        }
    }

    private fun setupToolbarMenu() {
        val switchItem = binding.toolbar.menu.findItem(R.id.menu_toolbar_switch)
        val switchView = switchItem.actionView?.findViewById<SwitchCompat>(R.id.toolbar_switch)

        switchView?.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                beaconScanner.startScanning()
                Toast.makeText(this, "비콘 스캔 시작", Toast.LENGTH_SHORT).show()
            } else {
                beaconScanner.stopScanning()
                Toast.makeText(this, "비콘 스캔 중지", Toast.LENGTH_SHORT).show()
            }
        }

        binding.toolbar.setOnMenuItemClickListener { item ->
            Log.d(TAG, "Toolbar 메뉴 클릭: ${item.itemId}")

            when (item.itemId) {
                R.id.menu_toolbar_btn_notification -> {
                    showNotificationDialog()
                    true
                }
                else -> false
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun showBeaconNotification(message: String) {
        val builder = NotificationCompat.Builder(this, BEACON_NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_home_black_24dp)
            .setContentTitle("비콘 감지")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(this)) {
            notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }

    private fun handleBackPress(navController: NavController) {
        onBackPressedDispatcher.addCallback(this) {
            if (navController.currentDestination?.id == R.id.navigation_home) {
                moveTaskToBack(true)
            } else {
                navController.popBackStack()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter?.enableReaderMode(
            this,
            { tag -> handleTag(tag) },
            NfcAdapter.FLAG_READER_NFC_A or
                    NfcAdapter.FLAG_READER_NFC_B or
                    NfcAdapter.FLAG_READER_NFC_F or
                    NfcAdapter.FLAG_READER_NFC_V,
            null
        )
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableReaderMode(this)
    }

    private fun handleTag(tag: Tag) {
        try {
            val ndef = Ndef.get(tag) ?: return
            ndef.connect()
            val message = ndef.ndefMessage ?: return
            var itemId: Int? = null
            var userId: String? = null
            for (record in message.records) {
                val payload = String(record.payload, Charsets.UTF_8)
                val text = payload.drop(3)
                when {
                    text.startsWith("itemId=") -> itemId = text.substringAfter("itemId=").toIntOrNull()
                    text.startsWith("userId=") -> userId = text.substringAfter("userId=")
                }
            }
            runOnUiThread {
                if (itemId == null) return@runOnUiThread
                if (!userId.isNullOrBlank()) {
                    handleItemWithUser(itemId, userId)
                } else {
                    showReviewDialog(itemId, sharedUserId)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "NFC 처리 오류", e)
        }
    }

    private fun handleItemWithUser(itemId: Int, userId: String) {
        if (userId != sharedUserId) {
            Toast.makeText(this, "수령 대상자가 아닙니다.", Toast.LENGTH_SHORT).show()
            return
        }
        myPageViewModel.confirmReceive(itemId, userId)
    }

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

        btnCancel.setOnClickListener { currentDialog?.dismiss() }

        btnSubmit?.setOnClickListener {
            val rating = ratingBar?.rating?.toInt() ?: 0
            val content = etReview?.text?.toString() ?: ""
            if (rating == 0) {
                Toast.makeText(this, "별점을 선택하세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val review = ItemReview(itemId, userId, rating, content)
            if (myPageViewModel.fetchedReview.value == null) {
                myPageViewModel.createReview(itemId, review)
            } else {
                myPageViewModel.updateReview(itemId, review)
            }
        }
        btnDelete?.setOnClickListener { myPageViewModel.deleteReview(itemId, userId) }
    }

    private fun observeViewModels() {
        auctionViewModel.selectedItem.observe(this) { item ->
            if (currentDialog == null || item == null) return@observe
            tvTitle?.text = item.title
            tvAuthor?.text = item.author ?: ""
            tvContext?.text = item.context ?: ""
            val imageUrl = "${ApplicationClass.SERVER_URL}images/auction/${item.image}"
            Glide.with(this).load(imageUrl).into(ivItemImage!!)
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
                    myPageViewModel.notifyUnreceivedChanged()
                }
                HttpStatus.BAD_REQUEST -> Toast.makeText(this, "이미 수령된 상품 입니다.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleNotificationNavigation(intent: Intent?) {
        if (intent == null) return
        Log.d(TAG, "handleNotificationNavigation extras=" + intent.extras?.keySet())

        val actionType = intent.getStringExtra("navigate_to")
            ?: intent.getStringExtra("actionType")
            ?: intent.getStringExtra("data1")
        val itemId = intent.getIntExtra("data_value", -1).let { value ->
            if (value != -1) value
            else intent.getStringExtra("itemId")?.toIntOrNull()
                ?: intent.getStringExtra("data2")?.toIntOrNull()
                ?: -1
        }
        Log.d(TAG, "handleNotificationNavigation actionType=$actionType itemId=$itemId")

        if (actionType.isNullOrBlank() && itemId == -1) return

        if (sharedUserId.isBlank()) {
            redirectToLoginIfNeeded(intent)
            finish()
            return
        }

        if (itemId <= 0) return

        binding.navView.selectedItemId = R.id.nav_auction_graph
        val args = Bundle().apply {
            putInt("item_id", itemId)
        }
        navController.navigate(R.id.auctionBiddingFragment, args)
    }

    private fun redirectToLoginIfNeeded(intent: Intent?) {
        val actionType = intent?.getStringExtra("navigate_to")
            ?: intent?.getStringExtra("actionType")
            ?: intent?.getStringExtra("data1")
        val itemId = intent?.getIntExtra("data_value", -1)?.let { value ->
            if (value != -1) value
            else intent.getStringExtra("itemId")?.toIntOrNull()
                ?: intent.getStringExtra("data2")?.toIntOrNull()
                ?: -1
        } ?: -1

        if (!actionType.isNullOrBlank() || itemId != -1) {
            val pendingPref = getSharedPreferences("pending_nav_pref", MODE_PRIVATE)
            pendingPref.edit()
                .putString("navigate_to", actionType)
                .putInt("data_value", itemId)
                .apply()
        }

        val loginIntent = Intent(this, MainActivity::class.java).apply {
            if (!actionType.isNullOrBlank() || itemId != -1) {
                putExtra("navigate_to", actionType)
                putExtra("data_value", itemId)
            }
        }
        startActivity(loginIntent)
    }

    private fun showNotificationDialog() {
        NotificationDialogFragment().show(supportFragmentManager, "notification_dialog")
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val store = NotificationStore(this)
        val item = menu.findItem(R.id.menu_toolbar_btn_notification)
        if (store.hasUnread()) item.icon?.alpha = 255 else item.icon?.alpha = 80
        return super.onPrepareOptionsMenu(menu)
    }

    private val badgeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            invalidateOptionsMenu()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onStart() {
        super.onStart()
        val filter = IntentFilter("refresh_notification_badge")
        registerReceiver(badgeReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(badgeReceiver)
    }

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
