package com.arosiclair.tvlimiter

import android.os.Bundle
import android.view.KeyEvent
import android.widget.ImageButton
import androidx.fragment.app.FragmentActivity

/**
 * Loads [MainFragment].
 */
class MainActivity : FragmentActivity() {

    private lateinit var settingsButton: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.main_browse_fragment, MainFragment())
                .commitNow()
        }

        setupSettingsButton()
    }

    private fun setupSettingsButton() {
        settingsButton = findViewById(R.id.settings_button)
        settingsButton.setOnClickListener {
            showSettingsDialog()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val fragment = supportFragmentManager.findFragmentById(R.id.main_browse_fragment) as? MainFragment

        // Navigate UP from top row -> focus settings button
        if (keyCode == KeyEvent.KEYCODE_DPAD_UP && !settingsButton.hasFocus()) {
            if (fragment != null && fragment.selectedPosition == 0) {
                settingsButton.requestFocus()
                return true
            }
        }

        // Navigate DOWN from settings button -> return to browse fragment
        if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN && settingsButton.hasFocus()) {
            fragment?.view?.requestFocus()
            return true
        }

        return super.onKeyDown(keyCode, event)
    }

    private fun showSettingsDialog() {
        val dialog = SettingsDialogFragment.newInstance()
        dialog.show(supportFragmentManager, SettingsDialogFragment.TAG)
    }
}
