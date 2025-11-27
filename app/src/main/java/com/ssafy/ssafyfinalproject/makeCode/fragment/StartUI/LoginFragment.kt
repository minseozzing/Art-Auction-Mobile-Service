package com.ssafy.ssafyfinalproject.makeCode.fragment.StartUI

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.makeCode.activity.MainActivity
import com.ssafy.ssafyfinalproject.databinding.FragmentLoginBinding
import com.ssafy.ssafyfinalproject.makeCode.service.LoginService
import com.ssafy.ssafyfinalproject.makeCode.viewModel.LoginViewModel
import kotlinx.coroutines.launch

private const val START_ID = "START_ID"
private const val ACTION_FLAG = "ACTION_FLAG"

class LoginFragment : BaseFragment<FragmentLoginBinding>(FragmentLoginBinding::bind, R.layout.fragment_login) {

    private val loginViewModel: LoginViewModel by activityViewModels()

//    //ui내부에 잠깐 보관하는거는 괜찮
//    data class LoginBody(
//        val userId: String,
//        val password: String
//    )


    private lateinit var mainActivity: MainActivity

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mainActivity = requireActivity() as MainActivity

        binding.btnLogin.setOnClickListener {
            val id = binding.etId.text.toString()
            val pwd = binding.etPassword.text.toString()
            login(id, pwd)
        }

         binding.btnSignIn.setOnClickListener {
            mainActivity.changeFragment(MainActivity.SIGNUP_FRAGMENT)
         }

    }

    private fun login(id: String, pwd: String) {
        loginViewModel.login(id, pwd)
        val service = ApplicationClass.retrofit.create(LoginService::class.java)

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
//                service.login(body)
            }.onSuccess {
                // TODO: 로그인 성공 처리
            }.onFailure {
                // TODO: 로그인 실패 처리
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(id: Int = -1, actionFlag: Int = -1) =
            LoginFragment().apply {
                arguments = Bundle().apply {
                    putInt(START_ID, id)
                    putInt(ACTION_FLAG, actionFlag)
                }
            }
    }
}
