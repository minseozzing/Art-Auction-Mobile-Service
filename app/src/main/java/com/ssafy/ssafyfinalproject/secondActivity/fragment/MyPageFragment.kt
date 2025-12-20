package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.cache.DiskCache
import com.bumptech.glide.signature.ObjectKey
import com.google.android.material.textfield.TextInputEditText
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentMyPageBinding
import com.ssafy.ssafyfinalproject.dto.Cash
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.dto.ItemReview
import com.ssafy.ssafyfinalproject.firstActivity.activity.MainActivity
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.secondActivity.adapter.RegistItemAdapter
import com.ssafy.ssafyfinalproject.secondActivity.adapter.SuccessfulBidAdapter
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.MyPageViewModel
import com.ssafy.ssafyfinalproject.util.RankCalculator
import com.ssafy.ssafyfinalproject.util.RankIconMapper
import com.ssafy.ssafyfinalproject.util.Tier
import com.ssafy.ssafyfinalproject.util.UserRank
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.Date
import java.util.Locale


private const val TAG = "MyPageFragment_싸피"
class MyPageFragment : BaseFragment<FragmentMyPageBinding>(FragmentMyPageBinding::bind, R.layout.fragment_my_page) {

    private lateinit var menuActivity: MenuActivity
    private lateinit var viewModel: MyPageViewModel

    private val successfulAdapter by lazy { SuccessfulBidAdapter(baseImageUrl = "${ApplicationClass.SERVER_URL}images/auction/") }
    private val registAdapter by lazy { RegistItemAdapter(baseImageUrl = "${ApplicationClass.SERVER_URL}images/auction/") }

    private val pickMedia =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri == null) {
                Log.d(TAG, "PhotoPicker, No media selected")
                return@registerForActivityResult
            }


            // userId 가져오기 (키/파일명 일관되게 login_pref 사용)
            val sharedPref = requireActivity().getSharedPreferences("login_pref", Context.MODE_PRIVATE)
            val userId = sharedPref.getString("userId", null)

            if (userId.isNullOrBlank()) {
                Toast.makeText(menuActivity, "로그인 정보가 없습니다.", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "pickMedia: userId not found")
                return@registerForActivityResult
            }

            // 업로드
            val imagePart = createImagePartFromUri(uri)

//            // 이미지 보이게 설정
//            // 이미지를 변경하더라도 바로 변경된 이미지가 가시적으로 보이게 해줌
//            binding.ivProfile.setImageURI(uri)

            Log.d(TAG, "Uploading profile: userId=$userId, uri=$uri")

            viewModel.postUserProfile(userId, imagePart)
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        menuActivity = requireActivity() as MenuActivity

        viewModel = ViewModelProvider(this).get(MyPageViewModel::class.java)

        initRecyclerViews()
        observeViewModel()

        val sharedPref = requireActivity().getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        val userId = sharedPref.getString("userId", null)!!

        // userId가 존재하면 요청 실행
        if (userId != null) {
            viewModel.fetchMyInfo(userId)
        } else {
            // 저장된 userId 없을 경우 — 필요하면 토스트나 로그
            Log.e("MyPageFragment", "userId not found in SharedPreferences")
        }

        binding.btnChargeCash.setOnClickListener {

            val infalter = LayoutInflater.from(context)
            val dialogView = infalter.inflate(R.layout.dialog_cash_edit, null)

            val etInputCash = dialogView.findViewById<TextInputEditText>(R.id.et_inputCash);

            AlertDialog.Builder(menuActivity)
                .setView(dialogView)
                .setPositiveButton(R.string.ok) { d, _ ->
                    val text = etInputCash.text.toString()

                    if (text.isEmpty()) {
                        // 필요하면 토스트
                        Toast.makeText(
                            menuActivity,
                            getString(R.string.cash_input_error_empty),
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }

                    val deltaCash = text.toLongOrNull()

                    if (deltaCash == null || deltaCash < 5000L) {
                        Toast.makeText(
                            menuActivity,
                            getString(R.string.cash_input_error_invalid),
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }

                    Toast.makeText(
                        menuActivity,
                        getString(R.string.cash_input_success),
                        Toast.LENGTH_SHORT
                    ).show()

                    viewModel.updateCash(Cash(userId, deltaCash));

                    d.dismiss()
                }
                .setNegativeButton(R.string.cancel) { d, _ -> d.dismiss() }
                .show()
        }
        binding.btnLogout.setOnClickListener {

            val sharedPref = requireActivity().getSharedPreferences("login_pref", Context.MODE_PRIVATE)
            with(sharedPref.edit()) {
                clear()   // 특정 키만 삭제
                apply()
            }
            Toast.makeText(menuActivity, "로그아웃 완료", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireActivity(), MainActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }

        binding.ivProfile.setOnClickListener {
            pickMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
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

    private fun initRecyclerViews() {
        // 낙찰내역 - 가로 스크롤
        binding.rvBidList.apply {
            adapter = successfulAdapter
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            setHasFixedSize(true)
        }

        // 출품내역 - 가로 스크롤
        binding.rvSellList.apply {
            adapter = registAdapter
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            setHasFixedSize(true)
        }

        // (옵션) 아이템 클릭 처리
        successfulAdapter.onItemClick = { item ->
            // dialog띄움
            //item에 따른
            showReviewDialog(item.itemId)

        }
        registAdapter.onItemClick = { item ->
            // 클릭 시 행동
            showRegistManageDialog(item)
        }
    }

    private fun observeViewModel() {

        // 이미지 버전 가져오기

        viewModel.myInfo.observe(viewLifecycleOwner) { info ->
            if (info == null) return@observe


            binding.tvName.text = info.nickname ?: "-"
            binding.tvRank.text = "등급: ${info.rank ?: "-"}"
            binding.tvCash.text = "보유 캐시: ${info.cash?.let { String.format("%,d원", it) } ?: "0원"}"

            Log.d(TAG, "observeViewModel: ${info.rank}")

            val rank : UserRank = RankCalculator.calculate(info.rank);

            // 등급 텍스트 표기
            binding.tvRank.text = "등급 : " + if(rank.tier == Tier.CHALLENGER) "CHALLENGER" else "${rank.tier.name} ${rank.division}"

            // 등급 이미지 표기
            binding.ivTier.setImageResource(RankIconMapper.iconRes(rank))

            // 프로필 이미지
            val profileUrl = info.image?.let { "${ApplicationClass.SERVER_URL.trimEnd('/')}$it" }

            Log.d(TAG, "observeViewModel: profileUrl=$profileUrl, version=${info.imageVersion}")
            
            if (!profileUrl.isNullOrBlank()) {

                // latestVersion 사용 이유
                // 같은 이미지이면 -> 캐시 사용 => 이미지를 변경해도 같은 이미지로 보이게 됨
                // 다른 이미지이면 -> 캐시 무시하고 새로 다운로드
                
                // => 버전으로 이미지 변경이 있을 경우 새로 이미지 가져오게 만듬
                Glide.with(binding.ivProfile)
                    .load(profileUrl)
                    .signature(ObjectKey(info.imageVersion)) // 같은 URL이라도 매번 새로 받게 설정
                    .placeholder(R.drawable.placeholder) 
                    .error(R.drawable.error)
                    .centerCrop()
                    .into(binding.ivProfile)
            } else {
                binding.ivProfile.setImageResource(R.drawable.error)
            }

            Log.d("PROFILE", "image=${info.image}, url=$profileUrl")
        }

        // 금액 변동 반영
        viewModel.currentCash.observe(viewLifecycleOwner) {
            binding.tvCash.text = "보유 캐시: ${it?.let { String.format("%,d원", it) } ?: "0원"}"
        }

        viewModel.successfulList.observe(viewLifecycleOwner) { list ->
            successfulAdapter.submitList(list)
        }

        viewModel.registList.observe(viewLifecycleOwner) { list ->
            registAdapter.submitList(list)
        }

        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let {
                showToast("내 정보 로드 실패: $it")
            }
        }
    }



    // 다이얼로그 띄우는 함수
    private fun showReviewDialog(itemId: Int?) {
        // 필수 체크
        if (itemId == null) {
            Toast.makeText(requireContext(), "아이템 정보를 불러올 수 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        // SharedPreferences에서 userId 가져오기
        val sharedPref = requireActivity().getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        val userId = sharedPref.getString("userId", null)
        if (userId == null) {
            Toast.makeText(requireContext(), "로그인이 필요합니다.", Toast.LENGTH_SHORT).show()
            return
        }
        // 서버에서 리뷰 로드 요청 (null이면 없음)
        viewModel.loadReviewByItemAndUser(itemId, userId)

        val dialogView = layoutInflater.inflate(R.layout.dialog_review, null)
        val ratingBar = dialogView.findViewById<RatingBar>(R.id.ratingBar)
        val etReview = dialogView.findViewById<EditText>(R.id.etReview)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnDelete = dialogView.findViewById<Button>(R.id.btnDelete)
        val btnSubmit = dialogView.findViewById<Button>(R.id.btnSubmit)

        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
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
        viewModel.fetchedReview.observe(viewLifecycleOwner, fetchedObserver)

        // 취소는 단순히 닫기
        btnCancel.setOnClickListener {
            dialog.dismiss() }

        // 등록/수정 버튼 클릭 처리
        btnSubmit.setOnClickListener {
            val star = ratingBar.rating.toInt()
            val reviewText = etReview.text.toString().trim()

            if (reviewText.isBlank()) {
                Toast.makeText(requireContext(), "리뷰 내용을 입력하세요.", Toast.LENGTH_SHORT).show()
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
                            requireContext(),
                            if (existing == null) "리뷰 등록 완료" else "리뷰 수정 완료",
                            Toast.LENGTH_SHORT
                        ).show()
                        // 필요 시 리스트/뷰 갱신 호출 (viewModel.fetchMyInfo 등)
                    } else {
                        Toast.makeText(requireContext(), "작업 실패", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                    viewModel.operationResult.removeObserver(this)
                }
            }
            viewModel.operationResult.observe(viewLifecycleOwner, opObserver)
        }

        // 삭제 버튼 클릭 (existing이 null이면 이미 숨겨져 있음)
        btnDelete.setOnClickListener {
            // 안전 체크: itemId, userId 필요
            val existing = viewModel.fetchedReview.value
            if (existing == null) {
                Toast.makeText(requireContext(), "삭제할 리뷰가 없습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 삭제 요청
            viewModel.deleteReview(itemId, userId)

            // 결과 한 번만 관찰
            val delObserver = object : androidx.lifecycle.Observer<Boolean> {
                override fun onChanged(value: Boolean) {
                    if (value == true) {
                        Toast.makeText(requireContext(), "리뷰 삭제 완료", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "삭제 실패", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                    viewModel.operationResult.removeObserver(this)
                }
            }
            viewModel.operationResult.observe(viewLifecycleOwner, delObserver)
        }
    }

    private fun showRegistManageDialog(item: Item) {

        val itemId = item.itemId
        if (itemId == null) {
            Toast.makeText(requireContext(), "아이템 정보를 불러올 수 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        // userId
        val sharedPref = requireActivity().getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        val userId = sharedPref.getString("userId", null)
        if (userId == null) {
            Toast.makeText(requireContext(), "로그인이 필요합니다.", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogView = layoutInflater.inflate(R.layout.dialog_regist_manage, null)

        // View binding
        val ivImage = dialogView.findViewById<ImageView>(R.id.ivItemImage)
        val etTitle = dialogView.findViewById<EditText>(R.id.etTitle)
        val etAuthor = dialogView.findViewById<EditText>(R.id.etAuthor)
        val etContext = dialogView.findViewById<EditText>(R.id.etContext)

        val tvStartPrice = dialogView.findViewById<TextView>(R.id.tvStartPrice)
        val tvCurrentPrice = dialogView.findViewById<TextView>(R.id.tvCurrentPrice)
        val tvDeadline = dialogView.findViewById<TextView>(R.id.tvDeadline)
        val tvBidStatus = dialogView.findViewById<TextView>(R.id.tvBidStatus)

        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnSubmit = dialogView.findViewById<Button>(R.id.btnSubmit)

        // ===== 데이터 바인딩 =====

        Glide.with(requireContext())
            .load("${ApplicationClass.SERVER_URL}images/auction/${item.image}")
            .placeholder(R.drawable.placeholder)
            .into(ivImage)

        etTitle.setText(item.title)
        etAuthor.setText(item.author)
        etContext.setText(item.context)

        tvStartPrice.text = "시작가: ${String.format("%,d원", item.startPrice)}"

        tvCurrentPrice.text =
            item.currentPrice?.let { "현재가: ${String.format("%,d원", it)}" }
                ?: "현재가: 없음"

        val now = Date()

        tvBidStatus.text = when {
            item.deadline != null && item.deadline.before(now) ->
                "입찰 상태: 입찰 완료"

            item.currentPrice == null ->
                "입찰 상태: 입찰 없음"

            else ->
                "입찰 상태: 입찰 진행 중"
        }

        val dateFormat = java.text.SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault())
        tvDeadline.text =
            item.deadline?.let { "마감일: ${dateFormat.format(it)}" } ?: "마감일: -"

        // ===== 다이얼로그 생성 =====
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.show()

        // 취소
        btnCancel.setOnClickListener { dialog.dismiss() }

        // 수정
        btnSubmit.setOnClickListener {
            val newTitle = etTitle.text.toString().trim()
            val newAuthor = etAuthor.text.toString().trim()
            val newContext = etContext.text.toString().trim()

            if (newTitle.isBlank() || newAuthor.isBlank() || newContext.isBlank()) {
                Toast.makeText(requireContext(), "모든 항목을 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.updateItemInfo(
                itemId = itemId,
                title = newTitle,
                author = newAuthor,
                context = newContext
            )

            // 결과 한 번만 관찰
            val observer = object : androidx.lifecycle.Observer<Boolean> {
                override fun onChanged(success: Boolean) {
                    if (success) {
                        Toast.makeText(requireContext(), "수정 완료", Toast.LENGTH_SHORT).show()
                        viewModel.fetchMyInfo(userId) // ⭐ 리스트 즉시 갱신
                    } else {
                        Toast.makeText(requireContext(), "수정 실패", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                    viewModel.operationResult.removeObserver(this)
                }
            }
            viewModel.operationResult.observe(viewLifecycleOwner, observer)
        }
    }
}

