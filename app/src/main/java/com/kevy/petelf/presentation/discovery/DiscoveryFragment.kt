package com.kevy.petelf.presentation.discovery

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

class DiscoveryFragment : Fragment() {
    private val viewModel: DiscoveryViewModel by viewModels {
        val container = (requireActivity() as MainActivity).appContainer
        SimpleViewModelFactory {
            DiscoveryViewModel(container.observeDiscoveryUseCase, container.attemptCaptureUseCase)
        }
    }

    override fun onCreateView(inflater: android.view.LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val title = TextView(requireContext()).apply {
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(resources.getColor(R.color.text_primary, null))
        }
        val scene = TextView(requireContext()).apply {
            text = "草丛轻轻晃动"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(resources.getColor(R.color.grass_green, null))
        }
        val desc = TextView(requireContext()).apply {
            gravity = Gravity.CENTER
            setTextColor(resources.getColor(R.color.text_secondary, null))
        }
        val capture = Button(requireContext()).apply {
            text = "使用基础捕捉工具"
            setOnClickListener { viewModel.captureWithBasicTool() }
        }
        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 32, 24, 32)
            addView(title, LinearLayout.LayoutParams(-1, -2))
            addView(scene, LinearLayout.LayoutParams(-1, 220))
            addView(desc, LinearLayout.LayoutParams(-1, -2))
            addView(capture, LinearLayout.LayoutParams(-1, 96))
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect {
                        title.text = it.title
                        desc.text = it.description
                        capture.isEnabled = it.active
                    }
                }
                launch {
                    viewModel.events.collect {
                        Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        return root
    }
}
