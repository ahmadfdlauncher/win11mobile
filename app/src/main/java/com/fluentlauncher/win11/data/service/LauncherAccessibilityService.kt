package com.fluentlauncher.win11.data.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import java.lang.ref.WeakReference

class LauncherAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instanceRef = WeakReference(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Only used to execute GLOBAL_ACTION_RECENTS when user taps Task View
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        instanceRef?.clear()
        instanceRef = null
        super.onDestroy()
    }

    companion object {
        private var instanceRef: WeakReference<LauncherAccessibilityService>? = null

        val isEnabled: Boolean
            get() = instanceRef?.get() != null

        fun openRecents(): Boolean {
            return instanceRef?.get()?.performGlobalAction(GLOBAL_ACTION_RECENTS) ?: false
        }
    }
}
