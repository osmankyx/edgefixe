package com.example.edgemask

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

class EdgeMaskService : AccessibilityService() {
    private lateinit var wm: WindowManager
    private var left: View? = null
    private var right: View? = null
    private val targets = setOf("com.google.android.youtube", "com.instagram.android")

    override fun onServiceConnected() {
        super.onServiceConnected()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg in targets) show() else if (pkg != packageName) hide()
    }

    private fun show() {
        if (left != null && right != null) return
        val w = (5 * resources.displayMetrics.density).toInt().coerceAtLeast(5)
        left = View(this).apply { setBackgroundColor(Color.BLACK) }
        right = View(this).apply { setBackgroundColor(Color.BLACK) }
        wm.addView(left, params(Gravity.START, w))
        wm.addView(right, params(Gravity.END, w))
    }

    private fun params(gravity: Int, w: Int) = WindowManager.LayoutParams(
        w, WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.OPAQUE
    ).apply { this.gravity = gravity }

    private fun hide() {
        left?.let { runCatching { wm.removeView(it) } }
        right?.let { runCatching { wm.removeView(it) } }
        left = null; right = null
    }

    override fun onInterrupt() = hide()
    override fun onDestroy() { hide(); super.onDestroy() }
}
