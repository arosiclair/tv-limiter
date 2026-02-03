package com.arosiclair.tvlimiter

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.arosiclair.tvlimiter.util.UsageStatsHelper

class SettingsDialogFragment : DialogFragment() {

    private lateinit var usageStatsHelper: UsageStatsHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NO_FRAME, android.R.style.Theme_Translucent_NoTitleBar)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        usageStatsHelper = UsageStatsHelper(requireContext())
        return createSettingsView()
    }

    private fun createSettingsView(): View {
        val context = requireContext()

        // Main container with semi-transparent dark background
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#CC000000"))
            gravity = Gravity.CENTER
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setPadding(48, 48, 48, 48)
            isClickable = true
            isFocusable = true
            setOnClickListener { dismiss() }
        }

        // Dialog card
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(context, R.color.default_background))
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(64, 48, 64, 48)
            isClickable = true
            setOnClickListener { /* consume click to prevent dismiss */ }
        }

        // Title
        val title = TextView(context).apply {
            text = getString(R.string.row_settings)
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        card.addView(title)

        // Permission button (only show if permission not granted)
        if (!usageStatsHelper.hasPermission()) {
            val permissionButton = createStyledButton(getString(R.string.grant_permission)).apply {
                setOnClickListener {
                    usageStatsHelper.openPermissionSettings()
                    dismiss()
                }
            }
            card.addView(permissionButton)
        } else {
            // Show a message that all permissions are granted
            val statusText = TextView(context).apply {
                text = "All permissions granted"
                textSize = 18f
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER
                setPadding(0, 16, 0, 32)
            }
            card.addView(statusText)
        }

        // Close button
        val closeButton = createStyledButton("Close").apply {
            setOnClickListener { dismiss() }
        }
        card.addView(closeButton)

        container.addView(card)
        return container
    }

    private fun createStyledButton(text: String): Button {
        return Button(requireContext()).apply {
            this.text = text
            textSize = 20f
            setTextColor(Color.WHITE)
            setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.fastlane_background))
            isFocusable = true
            isFocusableInTouchMode = true
            setPadding(48, 24, 48, 24)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 16, 0, 16)
            layoutParams = params
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }

    companion object {
        const val TAG = "SettingsDialogFragment"

        fun newInstance(): SettingsDialogFragment {
            return SettingsDialogFragment()
        }
    }
}
