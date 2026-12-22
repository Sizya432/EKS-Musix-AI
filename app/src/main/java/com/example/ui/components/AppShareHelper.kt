package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import com.example.data.AppSettings
import com.example.data.DEFAULT_SHARE_MESSAGE
import com.example.data.parseSafeHttpUrl

enum class ShareTarget(val label: String, val packageName: String?) {
    ALL("More Apps", null),
    WHATSAPP("WhatsApp", "com.whatsapp"),
    TELEGRAM("Telegram", "org.telegram.messenger"),
    FACEBOOK("Facebook", "com.facebook.katana"),
    X("X", "com.twitter.android")
}

fun buildShareBody(settings: AppSettings): String {
    val safeUrl = parseSafeHttpUrl(settings.apkDownloadUrl)
    val baseMessage = settings.shareMessage.trim().ifBlank { DEFAULT_SHARE_MESSAGE }
    return if (safeUrl != null) {
        "$baseMessage\n\nDownload EKS Music APK:\n$safeUrl"
    } else {
        baseMessage
    }
}

fun launchAppShare(
    context: Context,
    settings: AppSettings,
    target: ShareTarget = ShareTarget.ALL,
    onFallbackNotice: ((String) -> Unit)? = null
) {
    val shareText = buildShareBody(settings)
    val baseIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Download EKS Music App")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }

    val targetPkg = target.packageName
    if (targetPkg != null) {
        val targeted = Intent(baseIntent).apply {
            setPackage(targetPkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(targeted)
            return
        } catch (_: ActivityNotFoundException) {
            onFallbackNotice?.invoke("${target.label} isn't installed — opening share menu instead.")
        } catch (_: Exception) {
            onFallbackNotice?.invoke("Opening share menu for ${target.label}…")
        }
    }

    val chooser = Intent.createChooser(baseIntent, "Share EKS Music APK Link").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(chooser)
    } catch (_: Exception) {
        onFallbackNotice?.invoke("No sharing app available on this device.")
    }
}
