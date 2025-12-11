package com.ssafy.ssafyfinalproject.firstActivity.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.firstActivity.activity.MainActivity
import com.ssafy.ssafyfinalproject.databinding.FragmentLoginBinding
import com.ssafy.ssafyfinalproject.firstActivity.service.Login
import com.ssafy.ssafyfinalproject.firstActivity.viewModel.UserViewModel
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.util.HttpStatus

private const val START_ID = "START_ID"
private const val ACTION_FLAG = "ACTION_FLAG"

class LoginFragment :
    BaseFragment<FragmentLoginBinding>(FragmentLoginBinding::bind, R.layout.fragment_login) {

    private val viewModel: UserViewModel by activityViewModels()
    private lateinit var mainActivity: MainActivity

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mainActivity = requireActivity() as MainActivity
        val sharedPref = requireActivity().getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        val savedUserId = sharedPref.getString("userId", null)
        // 자동 아이디 채우기
        savedUserId?.let {
            binding.etId.setText(it)
            val intent = Intent(requireActivity(), MenuActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }

        binding.btnLogin.setOnClickListener {
            val id = binding.etId.text.toString()
            val pwd = binding.etPassword.text.toString()
            viewModel.login(Login(id, pwd))
        }

        viewModel.loginResult.observe(viewLifecycleOwner) {
            when(viewModel.loginResult.value){
                HttpStatus.OK ->{
                    Toast.makeText(requireActivity(), "로그인 성공", Toast.LENGTH_SHORT).show()

                    // SharedPreferences에 userId 저장
                    val sharedPref = requireActivity().getSharedPreferences("login_pref", Context.MODE_PRIVATE)
                    with(sharedPref.edit()) {
                        putString("userId", viewModel.userId) // viewModel에 userId가 있다고 가정
                        apply()
                    }


                    val intent = Intent(requireActivity(), MenuActivity::class.java)
                    startActivity(intent)
                    requireActivity().finish()
                }
                HttpStatus.BAD_REQUEST ->{
                    Toast.makeText(
                        requireActivity(),
                        "로그인 실패(아이디패스워드를 확인)",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                else ->{}
            }
        }

        binding.btnSignIn.setOnClickListener {
            mainActivity.changeFragment(MainActivity.SIGNUP_FRAGMENT)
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
