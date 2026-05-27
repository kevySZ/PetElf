package com.kevy.petelf

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.kevy.petelf.app.PetElfApplication
import com.kevy.petelf.presentation.home.HomeFragment
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    val appContainer get() = (application as PetElfApplication).appContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = FrameLayout(this).apply {
            id = R.id.main_container
            setBackgroundColor(getColor(R.color.morning_white))
        }
        setContentView(container)
        lifecycleScope.launch {
            appContainer.databaseSeeder.seedIfNeeded()
        }
        if (savedInstanceState == null) {
            showHome()
        }
    }

    fun showHome() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.main_container, HomeFragment())
            .commit()
    }

    fun showGame() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.main_container, com.kevy.petelf.presentation.game.GameFragment())
            .commit()
    }

    fun startFloatingPet() {
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, com.kevy.petelf.floating.FloatingPetService::class.java))
        } else {
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName"),
                ),
            )
        }
    }
}
