package com.ssafy.ssafyfinalproject.secondActivity.activity

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.addCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.ApplicationClass
import androidx.appcompat.widget.SwitchCompat
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseActivity
import com.ssafy.ssafyfinalproject.databinding.ActivityMenuBinding
import com.ssafy.ssafyfinalproject.dto.ItemReview
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuctionViewModel
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.MyPageViewModel
import com.ssafy.ssafyfinalproject.util.HttpStatus
import com.ssafy.ssafyfinalproject.util.PermissionChecker
import org.altbeacon.beacon.Beacon
import org.altbeacon.beacon.BeaconManager
import org.altbeacon.beacon.BeaconParser
import org.altbeacon.beacon.Identifier
import org.altbeacon.beacon.MonitorNotifier
import org.altbeacon.beacon.RangeNotifier
import org.altbeacon.beacon.Region
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

private const val TAG = "MenuActivity_싸피"

class MenuActivity : BaseActivity<ActivityMenuBinding>(ActivityMenuBinding::inflate) {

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

    //beacon
    private lateinit var beaconManager: BeaconManager
    private lateinit var bluetoothAdapter: BluetoothAdapter

    // Notification
    private var lastNotificationTime = 0L
    private var lastNotifiedHall: String? = null


    /** permission check **/
    private val checker = PermissionChecker(this)
    private val runtimePermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.POST_NOTIFICATIONS
        )
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    } else {
        arrayOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }
    /** permission check **/

    private val region = Region("all-beacons-region", null, null, null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel()

        // Toolbar 아이콘 클릭 리스너 설정
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.menu_toolbar_btn_notification -> {
                    // 알림 아이콘 클릭 시 실행할 코드
                    showToast("알림 아이콘 클릭!")
                    true
                }
                R.id.menu_toolbar_btn_nfc -> {
                    // NFC 아이콘 클릭 시 실행할 코드 (필요하다면)
                    showToast("NFC 아이콘 클릭!")
                    true
                }
                else -> false
            }
        }

        // Switch 리스너 설정
        val switchItem = binding.toolbar.menu.findItem(R.id.menu_toolbar_switch)
        val switchView = switchItem.actionView?.findViewById<SwitchCompat>(R.id.toolbar_switch)
        switchView?.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                showToast("스위치 ON")
                // 스위치가 켜졌을 때의 동작
                if (!checker.checkPermission(this, runtimePermissions)) {
                    checker.setOnGrantedListener {
                        startScan()
                    }
                    checker.requestPermissionLauncher.launch(runtimePermissions)
                } else {
                    startScan()
                }
            } else {
                showToast("스위치 OFF")
                // 스위치가 꺼졌을 때의 동작
                stopScan()
            }
        }

        // ===== Navigation 유지 =====
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_activity_menu) as NavHostFragment
        val navController = navHostFragment.navController
        binding.navView.setupWithNavController(navController)

        handleBackPress(navController)

        // NFC 어댑터 초기화
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        observeViewModels()

        //BeaconManager 지정
        beaconManager = BeaconManager.getInstanceForApplication(this)
        //		estimo 비컨을 분석 하도록 하기 위하여 beacon parser 오프셋, 버전등을 setLayout으로 지정한다.
//		m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24
//		설명: 0 ~ 1 바이트는 제조사를 나타내는 필드로 파싱하지 않는다.
//		        2~3 바이트는 0x02, 0x15 이다.
//		        4~19 바이트들을 첫번째 ID로 매핑한다.(UUID)
//				20~21 바이트들을 두번째 ID로 매핑한다.(Major)
//				22-23 바이트들을 세번째 ID로 매핑한다.(Minor)
//				24~24 바이트들을 txPower로 매핑한다.
        beaconManager.beaconParsers.add(BeaconParser().setBeaconLayout("m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24"))

        val bluetoothManager = getSystemService(BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = bluetoothManager.adapter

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
        nfcAdapter?.enableReaderMode(
            this,

            // NFC 태그가 인식되면 호출되는 콜백
            { tag -> handleTag(tag) },

            // 지원할 NFC 태그 타입들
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
                    text.startsWith("itemId=") -> itemId = text.substringAfter("itemId=").toIntOrNull()
                    text.startsWith("userId=") -> userId = text.substringAfter("userId=")
                }
            }

            runOnUiThread {
                if (itemId == null) return@runOnUiThread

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
                    myPageViewModel.notifyUnreceivedChanged()
                }
                HttpStatus.BAD_REQUEST -> {
                    Toast.makeText(this, "이미 수령된 상품 입니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    //--------beacon ----------
    private fun startScan() {
        if (!bluetoothAdapter.isEnabled) {
            val intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            requestBLEActivity.launch(intent)
            return
        }

        Log.d(TAG, "startScan")

        beaconManager.removeAllMonitorNotifiers()
        beaconManager.removeAllRangeNotifiers()

        beaconManager.addMonitorNotifier(monitorNotifier)
        beaconManager.addRangeNotifier(rangeNotifier)

        beaconManager.startMonitoring(region)
        beaconManager.startRangingBeacons(region)
    }

    private fun stopScan() {
        Log.d(TAG, "stopScan")
        beaconManager.stopMonitoring(region)
        beaconManager.stopRangingBeacons(region)
    }
    private val requestBLEActivity: ActivityResultLauncher<Intent> = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult() ){
        // 사용자의 블루투스 사용이 가능한지 확인
        if (bluetoothAdapter.isEnabled) {
            startScan()
        }
    }
    //모니터링 결과를 처리할 Notifier를 지정.
    // region에 해당하는 beacon 유무 판단
    var monitorNotifier: MonitorNotifier = object : MonitorNotifier {
        override fun didEnterRegion(region: Region) { //발견 함.
            Log.d(TAG, "I just saw an beacon for the first time!")
        }

        override fun didExitRegion(region: Region) { //발견 못함.
            Log.d(TAG, "I no longer see an beacon")
        }

        override fun didDetermineStateForRegion(state: Int, region: Region) { //상태변경
            Log.d(TAG, "I have just switched from seeing/not seeing beacons: $state")
        }
    }
    //매초마다 해당 리전의 beacon 정보들을 collection으로 제공받아 처리한다.
    var rangeNotifier: RangeNotifier = object : RangeNotifier {
        override fun didRangeBeaconsInRegion(beacons: MutableCollection<Beacon>?, region: Region?) {
            beacons?.forEach { beacon ->
                if (beacon.distance <= BEACON_DISTANCE) {
                    val hallName = beaconHallMap[beacon.bluetoothAddress]
                    if (hallName != null) {
                        Log.d(TAG, "Beacon in range: ${beacon.bluetoothAddress} -> $hallName")
                        runOnUiThread {
                            showBeaconNotification(hallName)
                        }
                    }
                }
            }
        }
    }

    // ========================= Notification =========================
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = NOTIFICATION_CHANNEL_NAME
            val descriptionText = "Beacon detection notifications"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(NOTIFICATION_CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showBeaconNotification(hallName: String) {
        val currentTime = System.currentTimeMillis()
        val timeSinceLastNotification = TimeUnit.MILLISECONDS.toSeconds(currentTime - lastNotificationTime)

        // 1시간 이내에 같은 전시관 알림은 무시
        if (hallName == lastNotifiedHall && timeSinceLastNotification < 60*60) {
            return
        }

        lastNotificationTime = currentTime
        lastNotifiedHall = hallName

        val intent = Intent(this, MenuActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val builder = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_home_black_24dp) // TODO: 적절한 아이콘으로 변경
            .setContentTitle("전시관 도착")
            .setContentText("'$hallName'에 오신 것을 환영합니다!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL) // 소리, 진동 등

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "Notification permission not granted")
            return
        }
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, builder.build())
    }


    /* ===== FCM 토큰 업로드 ===== */
    companion object {

        private const val BEACON_DISTANCE = 5.0 // 거리

        // Notification
        private const val NOTIFICATION_CHANNEL_ID = "BEACON_CHANNEL"
        private const val NOTIFICATION_CHANNEL_NAME = "비콘 알림"
        private const val NOTIFICATION_ID = 1001

        private val beaconHallMap = mapOf(
            "C3:00:00:1C:5E:78" to "르네상스관",
            "00:81:F9:44:39:58" to "인상주의관" // 예시: 다른 비콘 주소와 전시관
        )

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
