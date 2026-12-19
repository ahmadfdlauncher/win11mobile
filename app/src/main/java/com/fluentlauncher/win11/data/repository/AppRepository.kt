package com.fluentlauncher.win11.data.repository

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import com.fluentlauncher.win11.data.model.AppInfo
import com.fluentlauncher.win11.data.model.PinnedShortcutType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    suspend fun loadInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val ownPackage = context.packageName
        val seenKeys = HashSet<String>(resolveInfos.size)

        resolveInfos.mapNotNull { resolveInfo ->
            val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
            val pkg = activityInfo.packageName
            if (pkg == ownPackage) return@mapNotNull null

            val key = "$pkg/${activityInfo.name}"
            if (!seenKeys.add(key)) return@mapNotNull null

            val appInfo = activityInfo.applicationInfo
            val label = resolveInfo.loadLabel(pm)?.toString()?.trim().orEmpty()
                .ifEmpty { pkg.substringAfterLast('.') }
            val icon = runCatching { resolveInfo.loadIcon(pm) }
                .getOrElse { pm.defaultActivityIcon }

            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            val isChat = isChatApp(pkg, label)
            val isSocial = !isChat && isSocialApp(pkg, appInfo)
            val isCoreUtility = isCoreUtilityApp(pkg, label, isSystem)

            AppInfo(
                label = label,
                packageName = pkg,
                activityName = activityInfo.name,
                icon = icon,
                isSystemApp = isSystem,
                isCoreUtility = isCoreUtility,
                isSocialApp = isSocial,
                isChatApp = isChat
            )
        }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
    }

    fun launchApp(app: AppInfo): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            launchPackage(app.packageName)
        }
    }

    fun launchPackage(packageName: String): Boolean {
        return try {
            val launchIntent = pm.getLaunchIntentForPackage(packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            } ?: return false
            context.startActivity(launchIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun launchPinnedShortcut(type: PinnedShortcutType, allApps: List<AppInfo>) {
        val intent = when (type) {
            PinnedShortcutType.PHONE -> Intent(Intent.ACTION_DIAL)
            PinnedShortcutType.BROWSER -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            PinnedShortcutType.CAMERA -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val resolved = runCatching { pm.resolveActivity(intent, 0) }.getOrNull()
        val isChooser = resolved?.activityInfo?.packageName == "android"

        if (resolved != null && !isChooser) {
            val started = runCatching { context.startActivity(intent) }.isSuccess
            if (started) return
        }

        val fallback = when (type) {
            PinnedShortcutType.PHONE -> allApps.firstOrNull {
                it.packageName.contains("dialer") || it.packageName.contains("incallui") ||
                    it.label.equals("Phone", true) || it.label.equals("Telepon", true)
            }
            PinnedShortcutType.BROWSER -> allApps.firstOrNull {
                it.packageName.contains("chrome") || it.packageName.contains("firefox") ||
                    it.packageName.contains("browser") || it.packageName.contains("brave") ||
                    it.packageName.contains("edge")
            }
            PinnedShortcutType.CAMERA -> allApps.firstOrNull {
                it.packageName.contains("camera") || it.label.equals("Camera", true) ||
                    it.label.equals("Kamera", true)
            }
        }

        if (fallback != null) {
            launchApp(fallback)
        } else {
            runCatching { context.startActivity(intent) }
        }
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun uninstallApp(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openAndroidSettings() {
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun isChatApp(pkg: String, label: String): Boolean {
        val p = pkg.lowercase()
        val l = label.lowercase()
        if (p in KNOWN_CHAT_PACKAGES) return true
        return p.contains("messaging") ||
            p.contains("whatsapp") ||
            p.contains("telegram") ||
            p.contains(".mms") ||
            p.contains(".sms") ||
            p.contains("signal") ||
            l == "messages" ||
            l == "pesan"
    }

    private fun isSocialApp(pkg: String, appInfo: ApplicationInfo): Boolean {
        val p = pkg.lowercase()
        if (p in KNOWN_SOCIAL_PACKAGES) return true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            appInfo.category == ApplicationInfo.CATEGORY_SOCIAL
        ) {
            return true
        }
        return p.contains("instagram") ||
            p.contains("tiktok") ||
            p.contains("musically") ||
            p.contains("facebook") ||
            p.contains("twitter") ||
            p.contains("threads") ||
            p.contains("reddit") ||
            p.contains("pinterest") ||
            p.contains("linkedin")
    }

    private fun isCoreUtilityApp(pkg: String, label: String, isSystem: Boolean): Boolean {
        val p = pkg.lowercase()
        val l = label.lowercase()
        val matchesUtilityKeyword = UTILITY_KEYWORDS.any { keyword ->
            p.contains(keyword) || l.contains(keyword)
        }
        return matchesUtilityKeyword && (isSystem ||
            p.startsWith("com.google.android.") ||
            p.startsWith("com.android.") ||
            p.startsWith("com.miui.") ||
            p.startsWith("com.samsung."))
    }

    companion object {
        private val KNOWN_CHAT_PACKAGES = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "org.telegram.messenger",
            "org.telegram.plus",
            "org.thoughtcrime.securesms",
            "com.google.android.apps.messaging",
            "com.android.mms",
            "com.samsung.android.messaging",
            "com.facebook.orca",
            "com.facebook.mlite",
            "com.discord",
            "jp.naver.line.android",
            "com.viber.voip",
            "com.tencent.mm",
            "com.kakao.talk",
            "com.skype.raider",
            "us.zoom.videomeetings"
        )

        private val KNOWN_SOCIAL_PACKAGES = setOf(
            "com.instagram.android",
            "com.instagram.barcelona",
            "com.zhiliaoapp.musically",
            "com.ss.android.ugc.trill",
            "com.facebook.katana",
            "com.facebook.lite",
            "com.twitter.android",
            "com.reddit.frontpage",
            "com.snapchat.android",
            "com.pinterest",
            "com.linkedin.android",
            "com.tumblr",
            "xyz.blueskyweb.app",
            "com.google.android.youtube"
        )

        private val UTILITY_KEYWORDS = listOf(
            "dialer", "phone", "telepon",
            "camera", "kamera",
            "documentsui", "filemanager", "files", "myfiles", "berkas",
            "contacts", "kontak",
            "calculator", "kalkulator",
            "deskclock", "clock", "jam",
            "settings", "pengaturan",
            "gallery", "galeri", "photos",
            "calendar", "kalender",
            "soundrecorder", "recorder", "rekam"
        )
    }
}
