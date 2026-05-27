package com.kevy.petelf.presentation.inventory

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.kevy.petelf.MainActivity
import com.kevy.petelf.R
import com.kevy.petelf.presentation.common.SimpleViewModelFactory
import kotlinx.coroutines.launch

class InventoryFragment : Fragment() {
    private val viewModel: InventoryViewModel by viewModels {
        val container = (requireActivity() as MainActivity).appContainer
        SimpleViewModelFactory { InventoryViewModel(container.observeInventoryUseCase) }
    }

    override fun onCreateView(inflater: android.view.LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val list = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 32)
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    list.removeAllViews()
                    list.addView(title("全部 · 食物 · 道具 · 秘籍"))
                    if (state.lines.isEmpty()) {
                        list.addView(line("背包还是空的"))
                    } else {
                        state.lines.forEach { list.addView(line(it)) }
                    }
                }
            }
        }
        return list
    }

    private fun title(text: String) = line(text).apply {
        textSize = 18f
        setTextColor(resources.getColor(R.color.text_primary, null))
    }

    private fun line(text: String) = TextView(requireContext()).apply {
        this.text = text
        textSize = 15f
        setPadding(0, 12, 0, 12)
        setTextColor(resources.getColor(R.color.text_secondary, null))
    }
}
