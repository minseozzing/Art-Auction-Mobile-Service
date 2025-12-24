package com.ssafy.ssafyfinalproject.firstActivity.fragment

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.activityViewModels
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentSignUpBinding
import com.ssafy.ssafyfinalproject.dto.SignUp
import com.ssafy.ssafyfinalproject.firstActivity.activity.MainActivity
import com.ssafy.ssafyfinalproject.firstActivity.viewModel.UserViewModel
import com.ssafy.ssafyfinalproject.util.HttpStatus

private const val START_ID = "START_ID"
private const val ACTION_FLAG = "ACTION_FLAG"

class SignUpFragment :
    BaseFragment<FragmentSignUpBinding>(FragmentSignUpBinding::bind, R.layout.fragment_sign_up) {

    private lateinit var mainActivity: MainActivity

    private val viewModel: UserViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        applyKeyboardInsets(binding.scrollSignUp)

        mainActivity = requireActivity() as MainActivity

        binding.btnLogin.setOnClickListener {
            mainActivity.changeFragment(MainActivity.LOGIN_FRAGMENT)
        }

        binding.btnRequestSingUp.setOnClickListener {
            val userId = binding.etId.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val nickname = binding.etNickname.text.toString().trim()

            if (userId.isEmpty() || password.isEmpty() || nickname.isEmpty()) {
                Toast.makeText(requireContext(), "모든 항목을 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val signUp = SignUp(
                userId = userId,
                password = password,
                nickname = nickname
            )

            viewModel.signUp(signUp)
        }

        registerSignUp()
    }

    // Fragment 뷰가 파괴될 때 LiveData 값을 초기화해서
    // 다음에 회원가입 화면으로 돌아와도 이전 값이 바로 재사용되지 않도록 한다.
    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.clearSignUpResult()
    }

    private fun registerSignUp(){
        viewModel.signUpResult.observe(viewLifecycleOwner) { code ->
            code ?: return@observe
            handleSignUpResult(code)
        }
    }

    private fun handleSignUpResult(code: Int) {
        when (code) {
            HttpStatus.CREATED -> {
                Toast.makeText(requireContext(), "회원가입 성공!", Toast.LENGTH_SHORT).show()
                mainActivity.changeFragment(MainActivity.START_FRAGMENT)
            }
            HttpStatus.CONFLICT -> {
                Toast.makeText(requireContext(), "이미 사용 중인 아이디입니다.", Toast.LENGTH_SHORT).show()
            }
            HttpStatus.UNPROCESSABLE_ENTITY -> {
                Toast.makeText(requireContext(), "이미 사용 중인 닉네임입니다.", Toast.LENGTH_SHORT).show()
            }
            HttpStatus.BAD_REQUEST -> {
                Toast.makeText(requireContext(), "입력 값을 다시 확인해주세요.", Toast.LENGTH_SHORT).show()
            }
            HttpStatus.NETWORK_ERROR -> {
                Toast.makeText(requireContext(), "네트워크 오류입니다.", Toast.LENGTH_SHORT).show()
            }
            HttpStatus.INTERNAL_SERVER_ERROR -> {
                Toast.makeText(requireContext(), "서버 오류입니다.", Toast.LENGTH_SHORT).show()
            }
            else -> {
                Toast.makeText(requireContext(), "알 수 없는 오류: $code", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun applyKeyboardInsets(targetView: View) {
        ViewCompat.setOnApplyWindowInsetsListener(targetView) { v, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val imeVisible = insets.isVisible(WindowInsetsCompat.Type.ime())

            v.updatePadding(
                left = v.paddingLeft,
                top = v.paddingTop,
                right = v.paddingRight,
                bottom = if (imeVisible) imeInsets.bottom else systemBarsInsets.bottom
            )
            insets
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(id: Int = -1, actionFlag: Int) =
            SignUpFragment().apply {
                arguments = Bundle().apply {
                    putInt(START_ID, id)
                    putInt(ACTION_FLAG, actionFlag)
                }
            }
    }
}
