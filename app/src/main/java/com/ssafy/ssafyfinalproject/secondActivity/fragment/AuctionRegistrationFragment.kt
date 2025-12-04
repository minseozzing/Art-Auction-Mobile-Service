package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.annotation.SuppressLint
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
            Log.d(TAG, "PhotoPicker, Selected URI $uri")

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
    }

    private fun registerAuction() {
        val imageUri = selectedImageUri

        // 현재 외래키 때문에 있는 id 사용 해야함
        val registerUserId = "user01" // TODO: 실제 유저 ID
        val title = binding.etAuctionTitle.text.toString().trim()
        val author = binding.etAuctionAuthor.text.toString().trim()
        val startPriceText  = binding.etAuctionStartPrice.text.toString().trim()
        val context = binding.etAuctionDescription.text.toString().trim()

        if (imageUri == null
            || title.isBlank()
            || author.isBlank()
            || startPriceText.isBlank()
            || context.isBlank()
        ) {
            Toast.makeText(requireContext(), "모든 정보를 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val startPrice = startPriceText.toLong()
        if (startPrice == 0L || (startPriceText.length > 1 && startPriceText.startsWith("0"))) {
            Toast.makeText(requireContext(), "가격 입력을 확인해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        // Fragment 에서는 Uri → Multipart 까지만 처리
        val imagePart = createImagePartFromUri(imageUri)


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
        val resolver = menuActivity.contentResolver

        val mimeType = resolver.getType(uri) ?: "image/jpeg"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("이미지 읽기 실패")

        val requestBody = bytes.toRequestBody(mimeType.toMediaType())
        val ext = if (mimeType == "image/png") "png" else "jpg"

        return MultipartBody.Part.createFormData(
            name = "file",
            filename = "upload.$ext",
            body = requestBody
        )
    }
}
