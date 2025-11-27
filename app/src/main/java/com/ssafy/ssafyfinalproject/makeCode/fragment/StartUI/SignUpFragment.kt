package com.ssafy.ssafyfinalproject.makeCode.fragment.StartUI

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.makeCode.activity.MainActivity
import com.ssafy.ssafyfinalproject.databinding.FragmentSignUpBinding
import com.ssafy.ssafyfinalproject.makeCode.dto.SignUp
import com.ssafy.ssafyfinalproject.makeCode.dto.User
import com.ssafy.ssafyfinalproject.makeCode.service.SignUpService
import com.ssafy.ssafyfinalproject.makeCode.util.HttpStatus
import com.ssafy.ssafyfinalproject.makeCode.viewModel.SiginUpViewModel


private const val START_ID = "START_ID"
private const val ACTION_FLAG = "ACTION_FLAG"

class SignUpFragment : BaseFragment<FragmentSignUpBinding>(FragmentSignUpBinding::bind, R.layout.fragment_sign_up) {


    private lateinit var mainActivity: MainActivity
    private lateinit var signInService : SignUpService

    private val viewModel: SiginUpViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        signInService = ApplicationClass.retrofit.create(SignUpService::class.java)

        mainActivity = requireContext() as MainActivity

        binding.btnLogin.setOnClickListener {
            mainActivity.changeFragment(MainActivity.LOGIN_FRAGMENT)
        }


        binding.btnRequestSingin.setOnClickListener {
            val userId = binding.etId.text.toString()
            val password = binding.etPassword.text.toString()
            val nickname = binding.etNickname.text.toString()

            val singIn = SignUp(userId, password, nickname)

            viewModel.signUp(singIn)

            //TODO:: 토스트 메시지 뜨게 만들고 회원가입 성공의 경우 StartFragment로 이동하게 한다.
            viewModel.signUpResult.observe(viewLifecycleOwner){code->
                when(code)
                {
                    HttpStatus.CREATED -> {
                        "회원가입 성공!"
                        mainActivity.changeFragment(MainActivity.START_FRAGMENT)
                    }
                    HttpStatus.CONFLICT -> "다른 아이디를 사용해주세요!"
                    HttpStatus.BAD_REQUEST -> "입력을 확인해주세요!"
                    HttpStatus.NETWORK_ERROR -> "네트워크 오류입니다!"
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