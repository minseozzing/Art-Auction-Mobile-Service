package com.ssafy.ssafyfinalproject.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.databinding.ActivityMainBinding
import com.ssafy.ssafyfinalproject.fragment.StartUI.LoginFragment
import com.ssafy.ssafyfinalproject.fragment.StartUI.SignInFragment
import com.ssafy.ssafyfinalproject.fragment.StartUI.StartFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()



        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        if (savedInstanceState == null) {
            changeFragment(START_FRAGMENT)
        }

    }

    fun changeFragment(fragment: Int, id : Int = -1, actionFlag : Int = -1) {
        val transaction = supportFragmentManager.beginTransaction()

        when(fragment)
        {
            START_FRAGMENT -> {
                val startFragment = StartFragment.newInstance(id, actionFlag)
                transaction.replace(binding.mainFragment.id, startFragment)
                    .commit()
            }
            SIGNIN_FRAGMENT -> {
                val signInFragment = SignInFragment.newInstance(id, actionFlag)
                transaction.replace(binding.mainFragment.id, signInFragment)
                    .commit()
            }
            LOGIN_FRAGMENT -> {
                val loginFragment = LoginFragment.newInstance(id, actionFlag)
                transaction.replace(binding.mainFragment.id, loginFragment)
                    .commit()
            }
        }
    }

    companion object{
        const val START_FRAGMENT = 1
        const val SIGNIN_FRAGMENT = 2
        const val LOGIN_FRAGMENT = 3
    }
}