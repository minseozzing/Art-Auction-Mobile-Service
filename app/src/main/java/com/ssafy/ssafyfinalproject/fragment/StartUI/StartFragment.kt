package com.ssafy.ssafyfinalproject.fragment.StartUI

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.ssafy.ssafyfinalproject.activity.MainActivity
import com.ssafy.ssafyfinalproject.databinding.FragmentStartBinding

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER


private const val START_ID = "START_ID"
private const val ACTION_FLAG = "ACTION_FLAG"

/**
 * A simple [Fragment] subclass.
 * Use the [StartFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class StartFragment : Fragment() {

    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private var _binding : FragmentStartBinding? = null
    private val binding get() = _binding!!

    private lateinit var mainActivity: MainActivity


    override fun onResume() {
        super.onResume()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 민서야 화면 회전이나 앱이 강제로 종료 당했을 경우 Bundle에서 값 저장해놓고 가져다 쓰는 부분인데
        // viewModel로 할거라 주석처리했어 혹시 필요하면 사용해

//        arguments?.let {
//            param1 = it.getString(ARG_PARAM1)
//            param2 = it.getString(ARG_PARAM2)
//        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentStartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mainActivity = requireContext() as MainActivity

        // 시작화면에서만 본인 프래그먼트를 addToBackStack으로
        // 뒤로 버튼 누를 경우 다시 본인 프래그먼트로 돌아올 수 있게 지정
        binding.btnLogin.setOnClickListener {
            mainActivity.changeFragment(MainActivity.LOGIN_FRAGMENT);
        }

        binding.btnSignIn.setOnClickListener {
            mainActivity.changeFragment(MainActivity.SIGNIN_FRAGMENT)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment StartFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(id: Int, actionFlag: Int) : Fragment {
            val fragment = StartFragment()
            val args = Bundle()
            args.putInt(START_ID, id)
            args.putInt(ACTION_FLAG, actionFlag)
            fragment.arguments = args
            return fragment
        }

    }
}