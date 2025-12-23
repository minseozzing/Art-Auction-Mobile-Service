package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.databinding.FragmentAiBinding
import com.ssafy.ssafyfinalproject.secondActivity.adapter.AiChatAdapter

import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AiChatViewModel

class AiFragment : Fragment() {

    private var _binding: FragmentAiBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AiChatViewModel by viewModels()
    private val chatAdapter = AiChatAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAiBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true   // 항상 아래부터 보이게
            }
            adapter = chatAdapter
        }
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    private fun setupClickListeners() {
        binding.sendButton.setOnClickListener {
            val text = binding.inputEditText.text.toString().trim()

            if (text.isEmpty()) {
                Toast.makeText(requireContext(), "메시지를 입력해주세요", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.sendMessage(text)
            binding.inputEditText.text?.clear()
        }
    }

    private fun observeViewModel() {
        viewModel.messages.observe(viewLifecycleOwner) { list ->
            chatAdapter.submitList(list)
            if (list.isNotEmpty()) {
                binding.recyclerView.scrollToPosition(list.size - 1)
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.sendButton.isEnabled = !isLoading
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            errorMsg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}