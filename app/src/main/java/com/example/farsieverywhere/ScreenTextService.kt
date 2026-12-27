package com.example.farsieverywhere

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.TextView
import com.google.mlkit.nl.translate.*

class ScreenTextService : AccessibilityService() {
    private var translator: Translator? = null
    private var overlay: TextView? = null
    private var lastSource = ""
    private var lastShown = ""

    override fun onServiceConnected() {
        super.onServiceConnected()
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage("fa")
            .build()
        translator = Translation.getClient(options)
        translator?.downloadModelIfNeeded()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val activeTranslator = translator ?: return
        val root = rootInActiveWindow ?: return
        val collected = StringBuilder()
        collectText(root, collected, 0)
        val text = collected.toString().trim()
        if (text.isBlank() || text == lastSource || text.length > 2000) return
        lastSource = text
        activeTranslator.translate(text)
            .addOnSuccessListener { translated ->
                if (translated.isNotBlank() && translated != lastShown) {
                    lastShown = translated
                    showOverlay(translated)
                }
            }
    }

    private fun collectText(node: AccessibilityNodeInfo?, out: StringBuilder, depth: Int) {
        if (node == null || depth > 16 || out.length > 2000) return
        val value = node.text?.toString()?.trim()
        if (!value.isNullOrBlank() && value.any { it.code in 65..90 || it.code in 97..122 }) {
            if (out.isNotEmpty()) out.append("\n")
            out.append(value)
        }
        for (i in 0 until node.childCount) collectText(node.getChild(i), out, depth + 1)
    }

    private fun showOverlay(text: String) {
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val view = overlay ?: TextView(this).also {
            it.textSize = 16f
            it.setTextColor(0xFFFFFFFF.toInt())
            it.setBackgroundColor(0xDD202020.toInt())
            it.setPadding(24, 18, 24, 18)
            it.textDirection = TextView.TEXT_DIRECTION_RTL
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.BOTTOM }
            wm.addView(it, params)
            overlay = it
        }
        view.text = text
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        overlay?.let { (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(it) }
        translator?.close()
        super.onDestroy()
    }
}
