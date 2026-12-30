package com.example.autoreply

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.EditText
import android.view.ViewGroup
import android.graphics.Color
import android.text.InputType

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("auto_reply_settings", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(Color.WHITE)
        }

        val heading = TextView(this).apply {
            text = "Auto Reply"
            textSize = 28f
            setTextColor(Color.BLACK)
        }
        root.addView(heading)

        val intro = TextView(this).apply {
            text = "Automatically reply to supported message notifications when enabled. Replies are sent only when the app exposes an inline reply action."
            textSize = 15f
            setTextColor(Color.DKGRAY)
            setPadding(0, 12, 0, 20)
        }
        root.addView(intro)

        val enabled = Switch(this).apply {
            text = "Enable automatic replies"
            textSize = 17f
            isChecked = prefs.getBoolean("enabled", false)
        }
        root.addView(enabled)

        val label = TextView(this).apply {
            text = "Reply message"
            textSize = 16f
            setTextColor(Color.BLACK)
            setPadding(0, 24, 0, 8)
        }
        root.addView(label)

        val message = EditText(this).apply {
            setText(prefs.getString("reply_text", "Hi! I am unavailable right now. I will get back to you soon."))
            minLines = 3
            maxLines = 5
            gravity = android.view.Gravity.TOP
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            hint = "Type your automatic reply"
        }
        root.addView(message, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        val save = Button(this).apply {
            text = "Save settings"
            setOnClickListener {
                prefs.edit()
                    .putBoolean("enabled", enabled.isChecked)
                    .putString("reply_text", message.text.toString().trim())
                    .apply()
                intro.text = "Settings saved. Automatic replies are ${if (enabled.isChecked) "enabled" else "disabled"}."
            }
        }
        root.addView(save)

        val permission = Button(this).apply {
            text = "Grant notification access"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }
        root.addView(permission)

        val note = TextView(this).apply {
            text = "Important: Android requires you to grant notification access in Settings. Keep automatic replies off until you have reviewed the reply text. Replies may not work for every app or notification."
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setPadding(0, 18, 0, 0)
        }
        root.addView(note)

        setContentView(root)
    }
}
