package com.ssafy.ssafyfinalproject.makeCode.fragment.StartUI

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.makeCode.activity.MainActivity
import com.ssafy.ssafyfinalproject.databinding.FragmentLoginBinding
import com.ssafy.ssafyfinalproject.makeCode.repository.LoginRepository
import com.ssafy.ssafyfinalproject.makeCode.service.LoginService
import com.ssafy.ssafyfinalproject.makeCode.viewModel.LoginViewModel
import kotlinx.coroutines.launch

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
        }
        viewModel.loginResult.observe(viewLifecycleOwner){
            if(viewModel.loginResult.value?:false) {
                Toast.makeText(requireActivity(), "로그인 성공", Toast.LENGTH_SHORT).show()
                // 1. FragmentManager 가져오기
                val fragmentManager = parentFragmentManager // 또는 requireActivity().supportFragmentManager

                // 2. 트랜잭션 시작
                val transaction = fragmentManager.beginTransaction()

                // 3. 컨테이너 ID와 HomeFragment 인스턴스를 사용하여 교체
                // '컨테이너 ID'는 프래그먼트가 들어갈 뷰의 ID입니다.
                // 예를 들어, MainActivity의 레이아웃에 있는 FrameLayout의 ID가 'fragment_container'라면 다음과 같이 작성합니다.
                transaction.replace(R.id.main_fragment, HomeFragment())
                // (선택) 뒤로가기 스택에 추가하지 않음: 로그인 후에는 보통 이전 화면으로 돌아가지 않음
                // .addToBackStack(null)

                // 4. 트랜잭션 실행
                transaction.commit()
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
