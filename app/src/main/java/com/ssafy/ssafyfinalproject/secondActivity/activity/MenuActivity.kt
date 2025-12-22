package com.ssafy.ssafyfinalproject.secondActivity.activity

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.bumptech.glide.Glide
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.ai.Helper
import com.ssafy.ssafyfinalproject.baseCode.base.BaseActivity
import com.ssafy.ssafyfinalproject.databinding.ActivityMenuBinding
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuctionViewModel
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.MyPageViewModel
import com.ssafy.ssafyfinalproject.util.HttpStatus
import com.ssafy.ssafyfinalproject.util.PermissionChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
private const val TAG = "MenuActivity_싸피"

class MenuActivity :
    BaseActivity<ActivityMenuBinding>(ActivityMenuBinding::inflate) {

    private val viewModel: MyPageViewModel by viewModels()
    private val auctionViewModel: AuctionViewModel by viewModels()

    // 포그라운드 NFC 태깅용 Adapter
    private var nAdapter: NfcAdapter? = null

    // 리뷰 다이얼로그 떠 있는 동안 연속 태깅 방지용
    private var currentDialog: AlertDialog? = null


    // NFC 기반 사용자가 작성한 리뷰 띄우기
    private var dialogView: View? = null
    private var ivItemImage: ImageView? = null
    private var tvTitle: TextView? = null
    private var tvAuthor: TextView? = null
    private var tvContext: TextView? = null
    private var ratingBar: RatingBar? = null
    private var etReview: EditText? = null
    private var btnDelete: Button? = null
    private var btnSubmit: Button? = null

    override fun onResume() {
        super.onResume()

        val adapter = nAdapter ?: return

        // 앱이 켜진 상태에서 NFC 태깅 처리
        adapter.enableReaderMode(
            this,
            { tag -> handleTag(tag) },
            NfcAdapter.FLAG_READER_NFC_A or
                    NfcAdapter.FLAG_READER_NFC_B or
                    NfcAdapter.FLAG_READER_NFC_F or
                    NfcAdapter.FLAG_READER_NFC_V,
            null
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 온 디바이스 AI 모델 초기화 작업
        initOnDeviceAI()

        // 로그인 정보 없으면 MenuActivity 진입 자체를 막는다
        val pref = getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        if (pref.getString("userId", null).isNullOrBlank()) {
            finish()
            return
        }

        checkPermission()

        // NFC Adapter 초기화
        nAdapter = NfcAdapter.getDefaultAdapter(this)

        val navController = findNavController(R.id.nav_host_fragment_activity_menu)
        setSupportActionBar(binding.toolbar)

        // BottomNavigation 연결
        binding.navView.setupWithNavController(navController)

        val topLevelDestinations = setOf(
            R.id.nav_home_graph,
            R.id.nav_auction_graph,
            R.id.navigation_my_page,
            R.id.navigation_ai
        )
        val appBarConfiguration = AppBarConfiguration(topLevelDestinations)
        setupActionBarWithNavController(navController, appBarConfiguration)

        // 홈에서는 앱 백그라운드, 그 외에는 navigateUp
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (navController.currentDestination?.id == R.id.navigation_home) {
                    moveTaskToBack(true)
                } else {
                    navController.navigateUp()
                }
            }
        })

        // MainActivity / LoginFragment에서 전달된 NFC 데이터 처리
        handleLaunchIntent(intent)



        // 변경 사항 관찰
        registerObserve();
    }

    private fun initOnDeviceAI() {
        lifecycleScope.launch(Dispatchers.Default) {
            try {
                Helper.initialize(applicationContext)

                Log.d(TAG, "On-device AI initialized")
            } catch (e : Exception) {
                Log.e(TAG, "AI init failed", e)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MenuActivity, "AI 모델 초기화 실패", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        nAdapter?.disableReaderMode(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_activity_menu)
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    /**
     * MainActivity에서 putExtra로 넘어온 NFC 데이터 처리
     * (백그라운드 → 태깅 → MenuActivity 재사용 케이스 포함)
     */
    private fun handleLaunchIntent(intent: Intent) {
        val extraItemId = intent.getStringExtra("itemId")
        val extraUserId = intent.getStringExtra("userId")

        Log.d(TAG, "MenuActivity extras itemId=$extraItemId userId=$extraUserId")

        if (!extraItemId.isNullOrBlank()) {
            handleParsed(extraItemId, extraUserId)
        }
    }

    /**
     * ReaderMode 기반 포그라운드 NFC 태깅 처리
     */
    private fun handleTag(tag: Tag) {
        // 리뷰 다이얼로그 떠 있으면 연속 태깅 무시
        if (currentDialog?.isShowing == true) return

        val msg = readNdefMessage(tag) ?: return
        val (itemId, userId) = parseFromMessage(msg)

        runOnUiThread {
            handleParsed(itemId, userId)
        }
    }

    /**
     * NFC 파싱 결과에 따른 분기 처리
     */
    private fun handleParsed(itemId: String?, userId: String?) {
        if (currentDialog?.isShowing == true) return

        // itemId는 필수
        if (itemId.isNullOrBlank()) {
            Toast.makeText(this, "NFC 데이터에 itemId가 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        val itemIdInt = itemId.toIntOrNull()
        if (itemIdInt == null) {
            Toast.makeText(this, "itemId 형식 오류", Toast.LENGTH_SHORT).show()
            return
        }

        // userId가 같이 오면 → 리뷰 X / 수령 처리
        if (!userId.isNullOrBlank()) {
            handleItemWithUser(itemIdInt, userId)
            return
        }

        // itemId만 오면 → 리뷰 다이얼로그
        showReviewDialog(itemIdInt)
    }

    /**
     * itemId + userId NFC → 경매 물품 수령 처리
     */
    private fun handleItemWithUser(itemId: Int, userId: String) {

        val pref = getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        val sharedUserId = pref.getString("userId", null) ?: return

        if(userId != sharedUserId) {
            Toast.makeText(
                this,
                "수령 대상자가 아닙니다.",
                Toast.LENGTH_SHORT
            ).show()
            return;
        }

        viewModel.confirmReceive(itemId, userId)

        // registerObserve에 수령 여부와 관련된 코드 존재
    }

    private fun registerObserve() {

        // NFC 기반 미수령 물품 수령에 따른 Toast 메시지
        viewModel.receiveStatusCode.observe(this) { code ->
            when (code) {
                HttpStatus.OK ->
                    Toast.makeText(this, "수령이 완료되었습니다.", Toast.LENGTH_SHORT).show()
                HttpStatus.BAD_REQUEST ->
                    Toast.makeText(this, "이미 수령한 상품입니다.", Toast.LENGTH_SHORT).show()
                HttpStatus.NETWORK_ERROR ->
                    Toast.makeText(this, "네트워크 오류가 발생했습니다.", Toast.LENGTH_SHORT).show()
            }
        }

        auctionViewModel.selectedItem.observe(this) { item ->

            Log.d("IMAGE_DEBUG", "item = $item")


            if (currentDialog == null || dialogView == null) return@observe
            if (item == null) return@observe

            tvTitle?.text = item.title
            tvAuthor?.text = item.author ?: ""
            tvContext?.text = item.context ?: ""

            val imageUrl = "${ApplicationClass.SERVER_URL}images/auction/${item.image}"

            Log.d("IMAGE_DEBUG", "imageUrl = $imageUrl")

            Glide.with(ivItemImage!!)
                .load(imageUrl)
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.error)
                .into(ivItemImage!!)
        }
    }

    private fun parseFromMessage(msg: NdefMessage): Pair<String?, String?> {
        var localItemId: String? = null
        var localUserId: String? = null

        msg.records.forEach { record ->
            if (!isTextRecord(record)) return@forEach
            val text = readText(record.payload)

            when {
                text.startsWith("itemId=", true) ->
                    localItemId = text.substringAfter("=").trim()
                text.startsWith("userId=", true) ->
                    localUserId = text.substringAfter("=").trim().ifBlank { null }
                text.all { it.isDigit() } && localItemId == null ->
                    localItemId = text
            }
        }
        return localItemId to localUserId
    }

    private fun readNdefMessage(tag: Tag): NdefMessage? {
        val ndef = Ndef.get(tag) ?: return null
        return try {
            ndef.connect()
            ndef.ndefMessage ?: ndef.cachedNdefMessage
        } catch (e: Exception) {
            null
        } finally {
            runCatching { ndef.close() }
        }
    }

    private fun isTextRecord(record: NdefRecord): Boolean {
        return record.tnf == NdefRecord.TNF_WELL_KNOWN &&
                record.type.contentEquals(NdefRecord.RTD_TEXT)
    }

    /**
     * NFC Forum Text Record 디코딩
     */
    private fun readText(payload: ByteArray): String {
        val status = payload[0].toInt()
        val langLen = status and 0x3F
        val start = 1 + langLen
        return String(payload, start, payload.size - start, Charsets.UTF_8).trim()
    }

    // ================= Review Dialog =================
    private fun showReviewDialog(itemId: Int) {
        val sharedPref = getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        val userId = sharedPref.getString("userId", null) ?: return

        // 서버 요청 먼저
        viewModel.loadReviewByItemAndUser(itemId, userId)
        auctionViewModel.getSelectedItem(itemId)

        dialogView = layoutInflater.inflate(R.layout.dialog_review_nfc, null)

        ivItemImage = dialogView!!.findViewById(R.id.iv_item_image)
        tvTitle = dialogView!!.findViewById(R.id.tv_item_title)
        tvAuthor = dialogView!!.findViewById(R.id.tv_author_name)
        tvContext = dialogView!!.findViewById(R.id.tv_item_context)
        ratingBar = dialogView!!.findViewById(R.id.ratingBar)
        etReview = dialogView!!.findViewById(R.id.etReview)
        btnDelete = dialogView!!.findViewById(R.id.btnDelete)
        btnSubmit = dialogView!!.findViewById(R.id.btnSubmit)

        val btnCancel = dialogView!!.findViewById<Button>(R.id.btnCancel)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        currentDialog = dialog
        dialog.show()

        dialog.setOnDismissListener {
            currentDialog = null
            dialogView = null
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
    }

    /** permission check **/
    private val checker = PermissionChecker(this)
    private val runtimePermissions = arrayOf(Manifest.permission.POST_NOTIFICATIONS)
    /** permission check **/

    private fun checkPermission() {
        /** permission check **/
        if (!checker.checkPermission(this, runtimePermissions)) {
            checker.setOnGrantedListener{ //퍼미션 획득 성공일때
                init()
            }

            checker.requestPermissionLauncher.launch(runtimePermissions) // 권한없으면 창 띄움
        } else { //이미 전체 권한이 있는 경우
            init()
        }
        /** permission check **/
    }

    private fun init(){
        initFCM()
        createNotificationChannel(channel_id, "ssafy")
    }

    private fun initFCM(){
        // FCM 토큰 수신
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "FCM 토큰 얻기에 실패하였습니다.", task.exception)
                return@OnCompleteListener
            }
            // token log 남기기
            Log.d(TAG, "token: ${task.result?:"task.result is null"}")
            if(task.result != null){
                val pref = getSharedPreferences("login_pref", Context.MODE_PRIVATE)
                uploadToken(pref.getString("userId", null)?:"-1", task.result!!)
            }
        })
    }

    // Notification 수신을 위한 체널 추가
    private fun createNotificationChannel(id: String, name: String){
        val importance = NotificationManager.IMPORTANCE_HIGH
        val notificationManager: NotificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.createNotificationChannel(NotificationChannel(id, name, importance))
        }
    }

    companion object {

        const val channel_id = "ssafy_channel"

        fun uploadToken(userId: String, token: String) {

            val SERVER_URL =
                ApplicationClass.SERVER_URL + "token/$userId"

            Log.d(TAG, "uploadToken: userId=$userId, token=$token")

            Thread {
                val url = URL(SERVER_URL)
                val connection = url.openConnection() as HttpURLConnection

                runCatching {
                    connection.requestMethod = "POST"
                    connection.setRequestProperty(
                        "Content-Type",
                        "application/x-www-form-urlencoded"
                    )
                    connection.doOutput = true
                    connection.doInput = true

                    val out = BufferedWriter(
                        OutputStreamWriter(connection.outputStream)
                    )

                    // 서버에서 @RequestParam 으로 받는 값들
                    val body =
                        "token=$token&deviceType=android"

                    out.write(body)
                    out.flush()
                    out.close()

                    val `in` = BufferedReader(
                        InputStreamReader(connection.inputStream)
                    )

                    val response = StringBuilder()
                    var line: String?

                    while (`in`.readLine().also { line = it } != null) {
                        response.append(line)
                    }

                    Log.d(TAG, "from Server : $response")

                }.onFailure {
                    it.printStackTrace()
                    Log.e(TAG, "uploadToken: Token upload 실패")

                    if (connection.responseCode >= 400) {
                        val error = BufferedReader(
                            InputStreamReader(connection.errorStream)
                        )
                        val errorMsg = StringBuilder()
                        var line: String?

                        while (error.readLine().also { line = it } != null) {
                            errorMsg.append(line)
                        }

                        Log.e(TAG, "error response: $errorMsg")
                    }
                }
            }.start()
        }
    }
}
