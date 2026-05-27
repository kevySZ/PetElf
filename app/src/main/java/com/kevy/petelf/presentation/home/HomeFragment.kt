package com.kevy.petelf.presentation.home

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.kevy.petelf.MainActivity
import com.kevy.petelf.R
import com.kevy.petelf.presentation.common.SimpleViewModelFactory
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private val viewModel: HomeViewModel by viewModels {
        val container = (requireActivity() as MainActivity).appContainer
        SimpleViewModelFactory {
            HomeViewModel(container.observeHomeStateUseCase, container.startNewGameUseCase)
        }
    }

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val title = TextView(requireContext()).apply {
            text = "PetElf"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(resources.getColor(R.color.text_primary, null))
        }
        val pet = TextView(requireContext()).apply {
            text = "绒耳团"
            textSize = 42f
            gravity = Gravity.CENTER
            setTextColor(resources.getColor(R.color.grass_green, null))
        }
        val summary = TextView(requireContext()).apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(resources.getColor(R.color.text_secondary, null))
        }
        val primary = Button(requireContext()).apply {
            setOnClickListener { viewModel.onPrimaryClick() }
        }
        val about = TextView(requireContext()).apply {
            text = "玩法介绍  ·  关于"
            gravity = Gravity.CENTER
            setTextColor(resources.getColor(R.color.text_secondary, null))
        }
        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 48, 32, 48)
            setBackgroundColor(resources.getColor(R.color.morning_white, null))
            addView(title, LinearLayout.LayoutParams(-1, -2))
            addView(pet, LinearLayout.LayoutParams(-1, 220))
            addView(summary, LinearLayout.LayoutParams(-1, -2))
            addView(primary, LinearLayout.LayoutParams(-1, 120))
            addView(about, LinearLayout.LayoutParams(-1, -2))
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect {
                        primary.text = it.buttonText
                        summary.text = it.petSummary
                    }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            HomeEvent.OpenGame -> (requireActivity() as MainActivity).showGame()
                            is HomeEvent.Message -> Toast.makeText(requireContext(), event.text, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
        return root
    }
}
