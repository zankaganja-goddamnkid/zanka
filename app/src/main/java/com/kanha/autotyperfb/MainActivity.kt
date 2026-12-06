package com.kanha.autotyperfb

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (16 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        val triggerInput = EditText(this).apply { hint = "Trigger word (e.g. hi)" }
        val replyInput = EditText(this).apply { hint = "Reply message" }
        val toggleBot = Switch(this).apply {
            text = "Enable Auto-Replier"
            setOnCheckedChangeListener { _, isChecked ->
                AutoTypeService.isBotEnabled = isChecked
                AutoTypeService.replyMessage = replyInput.text.toString()
                AutoTypeService.triggerWord = triggerInput.text.toString()
            }
        }
        val enableServiceBtn = Button(this).apply {
            text = "Enable Accessibility Service"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        layout.addView(enableServiceBtn)
        layout.addView(triggerInput)
        layout.addView(replyInput)
        layout.addView(toggleBot)
        setContentView(layout)
    }
}
