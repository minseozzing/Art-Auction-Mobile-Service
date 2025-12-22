package com.ssafy.ssafyfinalproject.firstActivity.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentLoginBinding
import com.ssafy.ssafyfinalproject.dto.Login
import com.ssafy.ssafyfinalproject.firstActivity.activity.MainActivity
import com.ssafy.ssafyfinalproject.firstActivity.viewModel.UserViewModel
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.util.HttpStatus

class LoginFragment :
    BaseFragment<FragmentLoginBinding>(FragmentLoginBinding::bind, R.layout.fragment_login) {

    private val viewModel: UserViewModel by activityViewModels()
    private lateinit var mainActivity: MainActivity
    private var pendingNfcIntent: Intent? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingNfcIntent = arguments?.getParcelable("nfc_intent")
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mainActivity = requireActivity() as MainActivity

        val pref = mainActivity.getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        val savedUserId = pref.getString("userId", null)

        // 이미 로그인 상태
        if (!savedUserId.isNullOrBlank()) {
            moveToMenu()
            return
        }

        binding.btnLogin.setOnClickListener {
            val id = binding.etId.text.toString()
            val pw = binding.etPassword.text.toString()
            viewModel.login(Login(id, pw))
        }

        viewModel.loginResult.observe(viewLifecycleOwner) {
            when (it) {
                HttpStatus.OK -> {
                    pref.edit()
                        .putString("userId", viewModel.userId ?: binding.etId.text.toString())
                        .apply()
                    moveToMenu()
                }
                HttpStatus.UNAUTHORIZED ->
                    Toast.makeText(mainActivity, "아이디 또는 비밀번호 오류", Toast.LENGTH_SHORT).show()
                else -> {}
            }
        }

        binding.btnSignIn.setOnClickListener {
            mainActivity.changeFragment(MainActivity.SIGNUP_FRAGMENT)
        }
    }

    private fun moveToMenu() {
        val intent = Intent(mainActivity, MenuActivity::class.java).apply {
            pendingNfcIntent?.let { putExtras(it) }
        }
        startActivity(intent)
        requireActivity().finish()
    }
}
