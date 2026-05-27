package com.kevy.petelf.presentation.game

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.kevy.petelf.MainActivity
import androidx.fragment.app.Fragment
import com.kevy.petelf.R
import com.kevy.petelf.presentation.inventory.InventoryFragment
import com.kevy.petelf.presentation.pet.PetFragment
import com.kevy.petelf.presentation.petlist.PetListFragment
import com.kevy.petelf.presentation.discovery.DiscoveryFragment

class GameFragment : Fragment() {
    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val content = FrameLayout(requireContext()).apply {
            id = R.id.game_content_container
        }
        val tabs = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val top = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(20, 12, 20, 12)
        }
        val title = TextView(requireContext()).apply {
            text = "PetElf"
            textSize = 20f
            setTextColor(resources.getColor(R.color.text_primary, null))
        }
        val floating = Button(requireContext()).apply {
            text = "桌宠"
            setOnClickListener { (requireActivity() as MainActivity).startFloatingPet() }
        }
        top.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(floating, LinearLayout.LayoutParams(-2, -2))
        val pet = Button(requireContext()).apply {
            text = "宠物"
            setOnClickListener { show(PetFragment()) }
        }
        val inventory = Button(requireContext()).apply {
            text = "背包"
            setOnClickListener { show(InventoryFragment()) }
        }
        val partners = Button(requireContext()).apply {
            text = "伙伴"
            setOnClickListener { show(PetListFragment()) }
        }
        tabs.addView(pet, LinearLayout.LayoutParams(0, -1, 1f))
        tabs.addView(inventory, LinearLayout.LayoutParams(0, -1, 1f))
        tabs.addView(partners, LinearLayout.LayoutParams(0, -1, 1f))
        return LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(resources.getColor(R.color.morning_white, null))
            addView(top, LinearLayout.LayoutParams(-1, -2))
            addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
            addView(tabs, LinearLayout.LayoutParams(-1, 72))
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        if (savedInstanceState == null) show(PetFragment())
    }

    private fun show(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(R.id.game_content_container, fragment)
            .commit()
    }

    fun showDiscovery() {
        show(DiscoveryFragment())
    }
}
