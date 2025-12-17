package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.viewModels
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionRegistrationBinding
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuctionViewModel
import com.ssafy.ssafyfinalproject.util.HttpStatus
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
    private var imeVisible = false
    private var selectedImageUri: Uri? = null

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            Log.d(TAG, "PhotoPicker, Selected URI Auction Item $uri")

            // 나중에 서버 전송/사용을 위해 문자열로 저장
            selectedImageUri = uri

            // 이미지 버튼에 가져온 사진 표기
            binding.ibtnAuction.setImageURI(uri)
        } else {
            Log.d(TAG, "PhotoPicker, No media selected")
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        menuActivity = requireActivity() as MenuActivity

        // IME(키보드) 보이는지 감지
        ViewCompat.setOnApplyWindowInsetsListener(binding.scrollAuction) { v, insets ->
            imeVisible = insets.isVisible(WindowInsetsCompat.Type.ime())
            insets
        }

        // 키보드 안 보일 때는 스크롤 터치 막기
        binding.scrollAuction.setOnTouchListener { _, _ ->
            !imeVisible   // imeVisible == false 이면 true 리턴 → 터치 소비 → 스크롤 안 됨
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
        observeRegisterResult();
    }

    private fun registerAuction() {
        val imageUri = selectedImageUri

        // 이미지 없으면 파일 전송 자체가 불가능하니 이것만 최소로 체크
        if (imageUri == null) {
            Toast.makeText(menuActivity, "이미지를 선택해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val sharedPref = menuActivity.getSharedPreferences("login_pref", Context.MODE_PRIVATE)

        val registerUserId = sharedPref.getString("userId", null)!!
        val title = binding.etAuctionTitle.text.toString()
        val author = binding.etAuctionAuthor.text.toString()
        val startPriceText = binding.etAuctionStartPrice.text.toString()
        val context = binding.etAuctionDescription.text.toString()

        if (title.isBlank() || author.isBlank() || startPriceText.isBlank() || context.isBlank()
        ) {
            Toast.makeText(requireContext(), "모든 정보를 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }
        
        // 가격을 숫자로 변환
        val startPrice = startPriceText.toLongOrNull() ?: 0L

        if (startPrice == 0L || (startPriceText.length > 1 && startPriceText.startsWith("0"))
        ) {
            Toast.makeText(requireContext(), "가격 입력을 확인해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        // 그렇구만...
        // Uri → Multipart 로 변환
        // Multipart를 이용해 JSON 형식으로 이미지를 서버에 전송할 수 있게 변환
        // JSON은 String, Int, Double 같은 타입만 전송 가능
        // 이미지 같은 타입은 전송 불가능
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
        
        // openInputStream을 통해 해당 uri의 메모리  전부를 읽어옴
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
}
