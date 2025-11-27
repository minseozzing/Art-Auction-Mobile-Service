package com.ssafy.ssafyfinalproject.makeCode.fragment.StartUI

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.makeCode.activity.MainActivity
import com.ssafy.ssafyfinalproject.databinding.FragmentStartBinding

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER


private const val START_ID = "START_ID"
private const val ACTION_FLAG = "ACTION_FLAG"

class StartFragment : BaseFragment<FragmentStartBinding>(FragmentStartBinding::bind, R.layout.fragment_start) {

    private lateinit var mainActivity: MainActivity

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mainActivity = requireContext() as MainActivity

        binding.btnLogin.setOnClickListener {
            mainActivity.changeFragment(MainActivity.LOGIN_FRAGMENT);
        }

        binding.btnSignin.setOnClickListener {
            mainActivity.changeFragment(MainActivity.SIGNUP_FRAGMENT)
        }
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