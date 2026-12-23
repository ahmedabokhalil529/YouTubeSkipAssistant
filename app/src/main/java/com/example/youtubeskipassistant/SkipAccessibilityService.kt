
package com.example.youtubeskipassistant

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log
import android.os.SystemClock

class SkipAccessibilityService : AccessibilityService() {

    private var lastClickTime = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("YT_SKIP_V2", "SERVICE CONNECTED")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.packageName?.toString() != "com.google.android.youtube") return

        val root = rootInActiveWindow ?: return

        fun inspect(node: AccessibilityNodeInfo): Boolean {

            val desc = node.contentDescription?.toString().orEmpty()
            val text = node.text?.toString().orEmpty()

            val isSkipButton =
                desc.trim().equals("Skip ad", ignoreCase = true) ||
                        text.trim().equals("Skip ad", ignoreCase = true)

            if (isSkipButton && node.isVisibleToUser && node.isEnabled) {

                var target: AccessibilityNodeInfo? = node
                var level = 0

                while (target != null && level <= 4) {

                    if (target.isClickable && target.isEnabled) {

                        val now = SystemClock.elapsedRealtime()

                        if (now - lastClickTime < 2000) {
                            return true
                        }

                        lastClickTime = now

                        val result = target.performAction(
                            AccessibilityNodeInfo.ACTION_CLICK
                        )

                        Log.d(
                            "YT_SKIP_V2",
                            "CLICK ATTEMPT: result=$result, level=$level"
                        )

                        return true
                    }

                    target = target.parent
                    level++
                }

                Log.d("YT_SKIP_V2", "No clickable parent found")
            }

            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue

                if (inspect(child)) return true
            }

            return false
        }

        inspect(root)
    }

    override fun onInterrupt() {
        Log.d("YT_SKIP_V2", "SERVICE INTERRUPTED")
    }
}
