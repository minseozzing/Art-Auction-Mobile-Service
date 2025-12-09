package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.os.Bundle
import android.view.View
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentMyPageBinding
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity

class MyPageFragment : BaseFragment<FragmentMyPageBinding>(FragmentMyPageBinding::bind, R.layout.fragment_my_page) {

    private lateinit var menuActivity: MenuActivity

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        menuActivity = requireActivity() as MenuActivity
    }
}