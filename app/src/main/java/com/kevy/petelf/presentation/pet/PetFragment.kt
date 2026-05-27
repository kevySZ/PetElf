package com.kevy.petelf.presentation.pet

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
import com.kevy.petelf.presentation.game.GameFragment
import kotlinx.coroutines.launch

class PetFragment : Fragment() {
    private val viewModel: PetViewModel by viewModels {
        val container = (requireActivity() as MainActivity).appContainer
        SimpleViewModelFactory {
            PetViewModel(
                container.observeDisplayPetUseCase,
                container.observeDisplayJourneyUseCase,
                container.feedPetUseCase,
                container.interactWithPetUseCase,
                container.startJourneyUseCase,
                container.completeJourneyUseCase,
                container.openDiscoveryUseCase,
            )
        }
    }

    override fun onCreateView(inflater: android.view.LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val name = TextView(requireContext()).apply {
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(resources.getColor(R.color.text_primary, null))
        }
        val petArt = TextView(requireContext()).apply {
            text = "◜•ᴗ•◝"
            textSize = 56f
            gravity = Gravity.CENTER
            setTextColor(resources.getColor(R.color.grass_green, null))
        }
        val status = TextView(requireContext()).apply {
            gravity = Gravity.CENTER
            setTextColor(resources.getColor(R.color.text_secondary, null))
        }
        val stats = TextView(requireContext()).apply {
            gravity = Gravity.CENTER
            setTextColor(resources.getColor(R.color.text_primary, null))
        }
        val feed = Button(requireContext()).apply {
            text = "喂食"
            setOnClickListener { viewModel.feed() }
        }
        val interact = Button(requireContext()).apply {
            text = "互动"
            setOnClickListener { viewModel.interact() }
        }
        val journey = Button(requireContext()).apply {
            text = "闯江湖"
            setOnClickListener { viewModel.journey() }
        }
        val discover = Button(requireContext()).apply {
            text = "发现"
            setOnClickListener { viewModel.discover() }
        }
        val actions = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(feed, LinearLayout.LayoutParams(0, 96, 1f))
            addView(interact, LinearLayout.LayoutParams(0, 96, 1f))
            addView(journey, LinearLayout.LayoutParams(0, 96, 1f))
            addView(discover, LinearLayout.LayoutParams(0, 96, 1f))
        }
        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 32, 24, 32)
            addView(name, LinearLayout.LayoutParams(-1, -2))
            addView(petArt, LinearLayout.LayoutParams(-1, 260))
            addView(status, LinearLayout.LayoutParams(-1, -2))
            addView(stats, LinearLayout.LayoutParams(-1, -2))
            addView(actions, LinearLayout.LayoutParams(-1, -2))
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect {
                    name.text = it.name
                    status.text = it.status
                    stats.text = it.stats
                    feed.isEnabled = it.hasPet
                    interact.isEnabled = it.hasPet
                    journey.text = it.journeyButtonText
                    journey.isEnabled = it.hasPet && it.journeyEnabled
                    discover.isEnabled = it.hasPet
                }
                launch {
                    viewModel.events.collect {
                        Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                    }
                }
                launch {
                    viewModel.navigation.collect {
                        when (it) {
                            PetNavigation.OpenDiscovery -> (parentFragment as? GameFragment)?.showDiscovery()
                        }
                    }
                }
            }
        }
        return root
    }
}
