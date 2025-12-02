package com.ssafy.ssafyfinalproject.firstActivity.fragment

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.firstActivity.activity.MainActivity
import com.ssafy.ssafyfinalproject.databinding.FragmentSignUpBinding
import com.ssafy.ssafyfinalproject.util.HttpStatus
import com.ssafy.ssafyfinalproject.firstActivity.service.SignUp
import com.ssafy.ssafyfinalproject.firstActivity.viewModel.UserViewModel

private const val START_ID = "START_ID"
private const val ACTION_FLAG = "ACTION_FLAG"

class SignUpFragment :
    BaseFragment<FragmentSignUpBinding>(FragmentSignUpBinding::bind, R.layout.fragment_sign_up) {

    private lateinit var mainActivity: MainActivity

    private val viewModel: UserViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mainActivity = requireActivity() as MainActivity

        binding.btnLogin.setOnClickListener {
            mainActivity.changeFragment(MainActivity.LOGIN_FRAGMENT)
        }

        binding.btnRequestSingin.setOnClickListener {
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

        viewModel.signUpResult.observe(viewLifecycleOwner) { code ->
            when (code) {
                HttpStatus.CREATED -> {
                    Toast.makeText(requireContext(), "회원가입 성공!", Toast.LENGTH_SHORT).show()
                    mainActivity.changeFragment(MainActivity.START_FRAGMENT)
                }
                HttpStatus.CONFLICT -> {
                    Toast.makeText(requireContext(), "이미 사용 중인 아이디입니다.", Toast.LENGTH_SHORT).show()
                }
                HttpStatus.BAD_REQUEST -> {
                    Toast.makeText(requireContext(), "입력 값을 다시 확인해주세요.", Toast.LENGTH_SHORT).show()
                }
                HttpStatus.NETWORK_ERROR, -1 -> {
                    Toast.makeText(requireContext(), "네트워크 오류입니다.", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    Toast.makeText(requireContext(), "알 수 없는 오류: $code", Toast.LENGTH_SHORT).show()
                }
            }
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
