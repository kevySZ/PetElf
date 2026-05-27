package com.kevy.petelf.presentation.petlist

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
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

class PetListFragment : Fragment() {
    private val viewModel: PetListViewModel by viewModels {
        val container = (requireActivity() as MainActivity).appContainer
        SimpleViewModelFactory {
            PetListViewModel(
                container.observeOwnedPetsUseCase,
                container.setDisplayPetUseCase,
                container.releasePetUseCase,
            )
        }
    }

    override fun onCreateView(inflater: android.view.LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val list = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 32)
        }
        val release = Button(requireContext()).apply {
            text = "放生非展示伙伴"
            setOnClickListener { viewModel.releaseFirstNonDisplayPet() }
        }
        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
            addView(release, LinearLayout.LayoutParams(-1, 96))
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        list.removeAllViews()
                        list.addView(title("伙伴 ${state.lines.size}/10"))
                        if (state.lines.isEmpty()) {
                            list.addView(line("暂无伙伴"))
                        } else {
                            state.lines.forEach { list.addView(line(it)) }
                        }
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
