package com.systemset.applocker

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class AppLockService : AccessibilityService() {

    private lateinit var pinManager: PinManager
    private var lastPackageName: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        pinManager = PinManager(applicationContext)
        Log.d("AppLockService", "Service connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (!pinManager.isLockEnabled()) return

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            
            // Avoid re-locking the screen or the lock app itself
            if (packageName == applicationContext.packageName) return
            
            if (pinManager.isAppLocked(packageName)) {
                if (packageName != lastPackageName) {
                    showLockOverlay(packageName)
                }
            }
            lastPackageName = packageName
        }
    }

    private fun showLockOverlay(packageName: String) {
        val intent = Intent(this, LockActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
            putExtra("TARGET_PACKAGE", packageName)
        }
        startActivity(intent)
    }

    override fun onInterrupt() {
        Log.d("AppLockService", "Service interrupted")
    }
}
