package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.ai.Helper
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionRegistrationBinding
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuctionViewModel
import com.ssafy.ssafyfinalproject.util.HttpStatus
import com.ssafy.ssafyfinalproject.util.UserSessionStore
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

private const val TAG = "AuctionRegistrationFrag_싸피"

class AuctionRegistrationFragment :
    BaseFragment<FragmentAuctionRegistrationBinding>(
        FragmentAuctionRegistrationBinding::bind,
        R.layout.fragment_auction_registration
    ) {

    private lateinit var menuActivity: MenuActivity
    private val auctionViewModel: AuctionViewModel by viewModels()
    private var selectedImageUri: Uri? = null
    private var analysisRequestId = 0

    private val pickMedia =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                Log.d(TAG, "PhotoPicker, Selected URI Auction Item $uri")

                if (Helper.isProcessing()) {
                    Toast.makeText(requireContext(), "분석 중입니다. 완료 후 다시 선택해주세요.", Toast.LENGTH_SHORT).show()
                    return@registerForActivityResult
                }

                selectedImageUri = uri
                binding.ibtnAuction.setImageURI(uri)

                // 이미지 선택되면 placeholder 숨김
                updateImagePlaceholder()

                startArtworkAnalysis(uri)
            } else {
                Log.d(TAG, "PhotoPicker, No media selected")

                // 선택 취소면 이미지 없음 상태로
                selectedImageUri = null
                binding.ibtnAuction.setImageDrawable(null)

                // placeholder 다시 표시
                updateImagePlaceholder()
            }
        }


    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        menuActivity = requireActivity() as MenuActivity

        val authors = resources.getStringArray(R.array.authors_array)
        val adapter = ArrayAdapter(binding.tilAuctionAuthor.context, R.layout.dropdown_item_author, authors)
        binding.actvAuctionAuthor.setAdapter(adapter)

        updateImagePlaceholder()

        binding.etAuctionDescription.setOnTouchListener { v, event ->
            // EditText 스크롤 중에는 부모(NestedScrollView)가 터치 가로채지 못하게
            v.parent.requestDisallowInterceptTouchEvent(true)

            // 손을 떼면 다시 부모에게 터치 허용
            if (event.action == MotionEvent.ACTION_UP) {
                v.parent.requestDisallowInterceptTouchEvent(false)
            }
            false
        }

        binding.ibtnAuction.setOnClickListener {
            pickMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        binding.btnAuctionRegister.setOnClickListener {
            registerAuction()
        }

        // 서버 응답 코드 관찰
        observeRegisterResult()
    }

    private fun updateImagePlaceholder() {
        val hasImage = selectedImageUri != null
        binding.tvImagePlaceholder.visibility = if (hasImage) View.GONE else View.VISIBLE
    }

    private fun startArtworkAnalysis(uri: Uri) {
        val bitmap = uriToBitmap(uri) ?: return

        analysisRequestId += 1
        val requestId = analysisRequestId

        Helper.analyzeArtwork(
            "이 작품을 분석해줘",
            bitmap
        ) { result ->
            if (!isAdded) {
                return@analyzeArtwork
            }

            val trimmed = result.trim()
            Log.d(TAG, "AI 결과 수신 len=${trimmed.length}")
            menuActivity.runOnUiThread {
                if (!isAdded || requestId != analysisRequestId) return@runOnUiThread

                binding.etAuctionDescription.setText(trimmed)

                // 결과에서 마지막 숫자 덩어리를 가격으로 파싱 (콤마/원 표기 허용)
                val priceMatch = Regex("(\\d[\\d,]*)\\s*(원)?\\s*$").find(trimmed)
                if (priceMatch != null) {
                    val rawPrice = priceMatch.groupValues[1]
                    val price = rawPrice.replace(",", "")
                    val descriptionText = trimmed
                        .removeSuffix(priceMatch.value)
                        .trim()

                    if (descriptionText.isNotBlank()) {
                        binding.etAuctionDescription.setText(descriptionText)
                    }
                    binding.etAuctionStartPrice.setText(price)
                    Log.d(TAG, "AI 결과 반영: price=$price, descLen=${descriptionText.length}")
                } else {
                    Log.w(TAG, "가격 파싱 실패: $trimmed")
                }

                Toast.makeText(requireContext(), "AI 분석 완료", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun registerAuction() {
        val imageUri = selectedImageUri

        // 이미지 없으면 파일 전송 자체가 불가능하니 이것만 최소로 체크
        if (imageUri == null) {
            Toast.makeText(menuActivity, "이미지를 선택해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val registerUserId = getUserId()
        if (registerUserId.isNullOrBlank()) {
            Toast.makeText(menuActivity, "로그인 정보가 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }
        val title = binding.etAuctionTitle.text.toString()
        val author = binding.actvAuctionAuthor.text.toString()
        val startPriceText = binding.etAuctionStartPrice.text.toString()
        val context = binding.etAuctionDescription.text.toString()

        if (title.isBlank() || author.isBlank() || startPriceText.isBlank() || context.isBlank()) {
            Toast.makeText(requireContext(), "모든 정보를 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        // 가격을 숫자로 변환
        val startPrice = startPriceText.toLongOrNull() ?: 0L

        if (startPrice == 0L || (startPriceText.length > 1 && startPriceText.startsWith("0"))) {
            Toast.makeText(requireContext(), "가격 입력을 확인해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        // Uri → Multipart 로 변환
        val imagePart = createImagePartFromUri(imageUri)

        // ViewModel 통해 서버로 전송
        auctionViewModel.postItem(
            imagePart = imagePart,
            title = title,
            author = author,
            startPrice = startPrice,
            registerUserId = registerUserId,
            context = context
        )
    }

    private fun createImagePartFromUri(uri: Uri): MultipartBody.Part {
        // Uri로 된 데이터에 접근해서 읽게 해주는 접근 통로
        val resolver = menuActivity.contentResolver

        // 이미지 가져오기
        // 이미지가 png, jpg가 아니면 png로 가정
        val mimeType = resolver.getType(uri) ?: "image/png"

        // openInputStream을 통해 해당 uri의 메모리 전부를 읽어옴
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("이미지 읽기 실패")

        // 서버로 보내기 위해서 request Body 생성
        val requestBody = bytes.toRequestBody(mimeType.toMediaType())

        // 파일 형식을 png 혹은 jpg로 통일
        val ext = if (mimeType == "image/png") "png" else "jpg"

        // 파일 파트 만들기
        return MultipartBody.Part.createFormData(
            name = "file",
            filename = "upload.$ext",
            body = requestBody
        )
    }

    private fun observeRegisterResult() {
        auctionViewModel.registerResult.observe(viewLifecycleOwner) { code ->
            when (code) {
                HttpStatus.CREATED -> {
                    Toast.makeText(requireContext(), "경매가 등록되었습니다.", Toast.LENGTH_SHORT).show()

                    // Auction Fragment로 이동
                    parentFragmentManager.popBackStack()
                }
                HttpStatus.BAD_REQUEST -> {
                    Toast.makeText(requireContext(), "입력값을 다시 확인해주세요.", Toast.LENGTH_SHORT).show()
                }
                HttpStatus.CONFLICT -> {
                    Toast.makeText(requireContext(), "이미 경매에 등록된 상품 입니다.", Toast.LENGTH_SHORT).show()
                }
                HttpStatus.NETWORK_ERROR -> {
                    Toast.makeText(requireContext(), "네트워크 오류가 발생했습니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        Helper.cancelCurrentSession()
        super.onDestroyView()
    }

    private fun getUserId(): String? {
        return UserSessionStore(requireContext()).getUserId()
    }

    private fun uriToBitmap(uri: Uri): Bitmap? {
        return try {
            val resolver = menuActivity.contentResolver
            resolver.openInputStream(uri).use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error converting Uri to Bitmap: ${e.message}")
            null
        }
    }
}
