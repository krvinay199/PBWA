package com.pbwa.app.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

actual object PlatformBridge {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    actual val platformName: String = "Android"
    actual val isIos: Boolean = false

    actual fun shareText(title: String, text: String) {
        val ctx = appContext ?: return
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(chooser)
    }

    actual fun openUrl(url: String) {
        val ctx = appContext ?: return
        val uri = Uri.parse(url)
        val scheme = uri.scheme?.lowercase()
        // Only regular web links may leave the app (blocks file://, content://, javascript:, intent:, etc.).
        if (scheme != "https" && scheme != "http") return
        if (uri.host.isNullOrBlank()) return
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }
    }

    actual fun openWhatsApp(phoneE164Digits: String, message: String) {
        val digits = phoneE164Digits.filter { it.isDigit() }
        val encoded = Uri.encode(message)
        val url = if (digits.isNotBlank()) {
            "https://wa.me/$digits?text=$encoded"
        } else {
            "https://wa.me/?text=$encoded"
        }
        val ctx = appContext ?: return
        val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            ctx.startActivity(waIntent)
        } catch (_: ActivityNotFoundException) {
            openUrl(url)
        }
    }

    actual fun dialPhone(phone: String) {
        val ctx = appContext ?: return
        val sanitized = phone.filter { it.isDigit() || it == '+' }
        if (sanitized.isBlank()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }
    }

    actual fun sendEmail(email: String, subject: String, body: String) {
        val ctx = appContext ?: return
        val emailClean = email.trim()
        if (!EMAIL_REGEX.matches(emailClean)) return
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$emailClean?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }
    }
}

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
