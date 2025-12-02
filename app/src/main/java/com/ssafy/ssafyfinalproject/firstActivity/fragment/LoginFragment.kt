package com.ssafy.ssafyfinalproject.firstActivity.fragment

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.firstActivity.activity.MainActivity
import com.ssafy.ssafyfinalproject.databinding.FragmentLoginBinding
import com.ssafy.ssafyfinalproject.firstActivity.repository.LoginRepository
import com.ssafy.ssafyfinalproject.firstActivity.service.LoginService
import com.ssafy.ssafyfinalproject.firstActivity.viewModel.LoginViewModel
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.secondActivity.fragment.HomeFragment

private const val START_ID = "START_ID"
private const val ACTION_FLAG = "ACTION_FLAG"

class LoginFragment : BaseFragment<FragmentLoginBinding>(FragmentLoginBinding::bind, R.layout.fragment_login) {

    private lateinit var viewModel: LoginViewModel
    private lateinit var mainActivity: MainActivity

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val service = ApplicationClass.retrofit.create(LoginService::class.java)
        val repo = LoginRepository(service)
        viewModel = LoginViewModel(repo)

        mainActivity = requireActivity() as MainActivity

        binding.btnLogin.setOnClickListener {
            val id = binding.etId.text.toString()
            val pwd = binding.etPassword.text.toString()
            viewModel.login(id,pwd)

//            val intent = Intent(mainActivity, MenuActivity::class.java)
//            startActivity(intent)
        }
        viewModel.loginResult.observe(viewLifecycleOwner){
            if(viewModel.loginResult.value?:false) {
                Toast.makeText(requireActivity(), "로그인 성공", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireActivity(), MenuActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            }
            else{
                Toast.makeText(requireActivity(), "로그인 실패(아이디패스워드를 확인)", Toast.LENGTH_SHORT).show()
                mainActivity.changeFragment(MainActivity.START_FRAGMENT)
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
