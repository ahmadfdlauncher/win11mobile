package com.fluentlauncher.win11.data.model

import android.graphics.drawable.Drawable
import androidx.compose.runtime.Immutable

@Immutable
data class AppInfo(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: Drawable,
    val isSystemApp: Boolean,
    val isCoreUtility: Boolean,
    val isSocialApp: Boolean,
    val isChatApp: Boolean
) {
    val componentKey: String get() = "$packageName/$activityName"

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AppInfo) return false
        return packageName == other.packageName &&
            activityName == other.activityName &&
            label == other.label
    }

    override fun hashCode(): Int {
        var result = packageName.hashCode()
        result = 31 * result + activityName.hashCode()
        result = 31 * result + label.hashCode()
        return result
    }
}

enum class PinnedShortcutType {
    PHONE,
    BROWSER,
    CAMERA
}
