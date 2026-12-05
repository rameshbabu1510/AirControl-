package com.example.aircontrol

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class GestureAccessibilityService : AccessibilityService() {

    companion object {
        var instance: GestureAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    fun performDoubleTap(isForward: Boolean) {
        val dm = resources.displayMetrics
        val x = if (isForward) dm.widthPixels * 0.8f else dm.widthPixels * 0.2f
        val y = dm.heightPixels * 0.5f

        val path = Path().apply { moveTo(x, y) }
        val stroke1 = GestureDescription.StrokeDescription(path, 0, 40)
        val stroke2 = GestureDescription.StrokeDescription(path, 90, 40)

        val gesture = GestureDescription.Builder()
            .addStroke(stroke1)
            .addStroke(stroke2)
            .build()
        dispatchGesture(gesture, null, null)
    }

    fun performSwipe(isNext: Boolean) {
        val dm = resources.displayMetrics
        val startX = if (isNext) dm.widthPixels * 0.8f else dm.widthPixels * 0.2f
        val endX = if (isNext) dm.widthPixels * 0.2f else dm.widthPixels * 0.8f
        val y = dm.heightPixels * 0.5f

        val path = Path().apply {
            moveTo(startX, y)
            lineTo(endX, y)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, 220)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }
}
