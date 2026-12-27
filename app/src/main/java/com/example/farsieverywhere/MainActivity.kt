package com.example.farsieverywhere

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 48, 32, 48)
        }
        layout.addView(TextView(this).apply {
            text = "Farsi Everywhere\n\nترجمه انگلیسی به فارسی"
            textSize = 23f
            gravity = Gravity.CENTER
        })
        layout.addView(TextView(this).apply {
            text = "\nبرای شروع، سرویس دسترس‌پذیری را فعال کنید. این نسخه فقط متن‌هایی را می‌خواند که برنامه‌ها از طریق Accessibility در اختیار اندروید می‌گذارند."
            textSize = 16f
        })
        layout.addView(Button(this).apply {
            text = "باز کردن تنظیمات دسترس‌پذیری"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        })
        layout.addView(TextView(this).apply {
            text = "\nاین نسخه آزمایشی است؛ متن داخل عکس‌ها و بعضی برنامه‌ها ممکن است شناسایی نشود."
            textSize = 14f
        })
        setContentView(layout)
    }
}
