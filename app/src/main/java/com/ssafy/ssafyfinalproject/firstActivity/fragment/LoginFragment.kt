package com.ssafy.ssafyfinalproject.firstActivity.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.messaging.FirebaseMessaging
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.user.UserApiClient
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.firstActivity.activity.MainActivity
import com.ssafy.ssafyfinalproject.databinding.FragmentLoginBinding
import com.ssafy.ssafyfinalproject.dto.Login
import com.ssafy.ssafyfinalproject.firstActivity.viewModel.UserViewModel
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.util.HttpStatus
import kotlinx.coroutines.launch

private const val START_ID = "START_ID"
private const val ACTION_FLAG = "ACTION_FLAG"
private const val TAG = "LoginFragment_싸피"
class LoginFragment :
    BaseFragment<FragmentLoginBinding>(FragmentLoginBinding::bind, R.layout.fragment_login) {

    private val viewModel: UserViewModel by activityViewModels()
    private lateinit var mainActivity: MainActivity

    // [START declare_auth]
    private lateinit var auth: FirebaseAuth
    // [END declare_auth]

    // [START declare_credential_manager]
    private lateinit var credentialManager: CredentialManager
    // [END declare_credential_manager]

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)



        mainActivity = requireActivity() as MainActivity
        val sharedPref = mainActivity.getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        val savedUserId = sharedPref.getString("userId", null)
        // 자동 아이디 채우기
        savedUserId?.let {
            binding.etId.setText(it)
            val intent = Intent(requireActivity(), MenuActivity::class.java)
            consumePendingNavigation()?.let { (actionType, itemId) ->
                intent.putExtra("navigate_to", actionType)
                intent.putExtra("data_value", itemId)
            }
            startActivity(intent)
            requireActivity().finish()
        }

        binding.btnLogin.setOnClickListener {
            val id = binding.etId.text.toString()
            val pwd = binding.etPassword.text.toString()
            viewModel.login(Login(id, pwd))
        }

        // [START initialize_auth]
        // Initialize Firebase Auth
        auth = Firebase.auth
        // [END initialize_auth]

        // [START initialize_credential_manager]
        // Initialize Credential Manager
        credentialManager = CredentialManager.create(requireContext())
        // [END initialize_credential_manager]
        binding.btnGoogleLogin.setOnClickListener {
            launchCredentialManager()
        }

        viewModel.loginResult.observe(viewLifecycleOwner) {
            when(viewModel.loginResult.value){
                HttpStatus.OK ->{
                    Toast.makeText(mainActivity, "로그인 성공", Toast.LENGTH_SHORT).show()

                    // SharedPreferences에 userId 저장
                    val sharedPref = mainActivity.getSharedPreferences("login_pref", Context.MODE_PRIVATE)
                    with(sharedPref.edit()) {
                        // 만약 viewModel.userId가 null이라면 입력했던 ID를 대신 넣습니다.
                        val idToSave = viewModel.userId ?: binding.etId.text.toString()
                        putString("userId", idToSave)
                        apply()
                    }

                    // 🔥🔥🔥 FCM 토큰 강제 재발급
                    FirebaseMessaging.getInstance().deleteToken()
                        .addOnCompleteListener {
                            FirebaseMessaging.getInstance().token
                                .addOnSuccessListener { token ->
                                    Log.d(TAG, "강제 발급 토큰: $token")
                                    // 여기서 서버 전송도 가능
                                }
                        }


                    val intent = Intent(mainActivity, MenuActivity::class.java)
                    consumePendingNavigation()?.let { (actionType, itemId) ->
                        intent.putExtra("navigate_to", actionType)
                        intent.putExtra("data_value", itemId)
                    }
                    startActivity(intent)
                    requireActivity().finish()
                }
                HttpStatus.UNAUTHORIZED ->{
                    Toast.makeText(
                        requireActivity(),
                        "아이디, 패스워드를 확인해주세요",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                else ->{}
            }
        }

        binding.btnSignIn.setOnClickListener {
            mainActivity.changeFragment(MainActivity.SIGNUP_FRAGMENT)
        }

        binding.btnKakaoLogin.setOnClickListener {
            kakaoLogin()
        }
    }

    // 인증 성공 여부에 따른 화면 처리
    private fun consumePendingNavigation(): Pair<String?, Int>? {
        val pendingPref = mainActivity.getSharedPreferences("pending_nav_pref", Context.MODE_PRIVATE)
        val actionType = pendingPref.getString("navigate_to", null)
        val itemId = pendingPref.getInt("data_value", -1)

        if (actionType.isNullOrBlank() && itemId == -1) return null

        pendingPref.edit()
            .remove("navigate_to")
            .remove("data_value")
            .apply()
        return actionType to itemId
    }

    private fun updateUI(user: FirebaseUser?) {
        if(user != null){
            Log.d(TAG, "updateUI: ${user.email}")
            Log.d(TAG, "updateUI: ${user.phoneNumber}")
            Log.d(TAG, "updateUI: ${user.email}")
            Log.d(TAG, "updateUI: ${user.photoUrl}")
        }else{
            Toast.makeText(requireContext(), "인증 실패", Toast.LENGTH_SHORT).show()
            // setText("인증 실패")
        }
    }

    private fun launchCredentialManager() {
        // [START create_credential_manager_request]
        // Instantiate a Google sign-in request
        val googleIdOption = GetGoogleIdOption.Builder()
            // Your server's client ID, not your Android client ID.
            .setServerClientId(getString(R.string.default_web_client_id))
            // Only show accounts previously used to sign in.
            .setFilterByAuthorizedAccounts(false)
            .build()

        // Create the Credential Manager request
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        // [END create_credential_manager_request]

        lifecycleScope.launch {
            try {
                // Launch Credential Manager UI
                val result = credentialManager.getCredential(
                    context = requireContext(),
                    request = request
                )

                // Extract credential from the result returned by Credential Manager
                handleSignIn(result.credential)
            } catch (e: GetCredentialException) {
                Log.e(TAG, "Couldn't retrieve user's credentials: ${e.localizedMessage}")
                if(e.type == android.credentials.GetCredentialException.TYPE_NO_CREDENTIAL){
                    val intent = Intent(Settings.ACTION_ADD_ACCOUNT)
                    startActivity(intent)
                }
            }
        }
    }
    // [START handle_sign_in]
    private fun handleSignIn(credential: Credential) {
        // Check if credential is of type Google ID
        if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            // Create Google ID Token
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

            // Sign in to Firebase with using the token
            firebaseAuthWithGoogle(googleIdTokenCredential.idToken)
        } else {
            Log.w(TAG, "Credential is not of type Google ID!")
        }
    }
    // [END handle_sign_in]

    // [START auth_with_google]
    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(requireActivity()) { task ->
                if (task.isSuccessful) {
                    // Sign in success, update UI with the signed-in user's information
                    Log.d(TAG, "signInWithCredential:success")
                    val user = auth.currentUser

                    // 🔥 Firebase ID Token 발급
                    user?.getIdToken(true)
                        ?.addOnSuccessListener { result ->
                            val firebaseIdToken = result.token
                            Log.d(TAG, "Firebase ID Token: $firebaseIdToken")

                            // 🔥 서버로 전송
                            firebaseIdToken?.let {
                                viewModel.socialLogin("google", it)
                            }
                        }


                    updateUI(user)
                } else {
                    // If sign in fails, display a message to the user
                    Log.w(TAG, "signInWithCredential:failure", task.exception)
                    updateUI(null)
                }
            }
    }
    // [END auth_with_google]



    private fun sendKakaoTokenToServer(accessToken: String) {
        viewModel.socialLogin("kakao", accessToken)
    }


    private fun kakaoLogin() {

        // 카카오계정 로그인 fallback callback
        val callback: (OAuthToken?, Throwable?) -> Unit = { token, error ->
            if (error != null) {
                Log.e(TAG, "카카오계정 로그인 실패", error)
            } else if (token != null) {
                Log.d(TAG, "카카오 로그인 성공: ${token.accessToken}")
                sendKakaoTokenToServer(token.accessToken)
            }
        }

        if (UserApiClient.instance.isKakaoTalkLoginAvailable(requireContext())) {
            // 카카오톡 로그인
            UserApiClient.instance.loginWithKakaoTalk(requireContext()) { token, error ->
                if (error != null) {
                    Log.e(TAG, "카카오톡 로그인 실패", error)

                    // ❗ 그냥 카카오계정 로그인으로 fallback
                    UserApiClient.instance.loginWithKakaoAccount(
                        requireContext(),
                        callback = callback
                    )
                } else if (token != null) {
                    Log.d(TAG, "카카오톡 로그인 성공: ${token.accessToken}")
                    sendKakaoTokenToServer(token.accessToken)
                }
            }
        } else {
            // 카카오톡 미설치 → 카카오계정 로그인
            UserApiClient.instance.loginWithKakaoAccount(
                requireContext(),
                callback = callback
            )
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
