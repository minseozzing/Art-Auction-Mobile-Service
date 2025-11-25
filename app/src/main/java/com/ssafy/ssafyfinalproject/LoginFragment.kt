package com.ssafy.ssafyfinalproject

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.ssafy.ssafyfinalproject.databinding.FragmentLoginBinding
import com.ssafy.ssafyfinalproject.service.LoginService
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    data class LoginBody(
        val userId: String,
        val password: String
    )

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLogin.setOnClickListener {
            val id = binding.etId.text.toString()
            val pwd = binding.etPassword.text.toString()


            val loginBody = LoginBody(id, pwd)


            login(loginBody)
        }

        binding.btnRegister.setOnClickListener {
            // 회원가입 이동 처리
        }
    }


    private fun login(body: LoginBody) {
        val service = ApplicationClass.retrofit.create(LoginService::class.java)

        lifecycleScope.launch {
            runCatching {
                service.login(body)
            }.onSuccess {
                // 로그인 성공 처리
            }.onFailure {
                // 로그인 실패 처리
            }
        }
    }
}
