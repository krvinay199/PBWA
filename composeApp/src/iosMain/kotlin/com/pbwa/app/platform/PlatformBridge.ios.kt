package com.pbwa.app.platform

import kotlinx.cinterop.BetaInteropApi
import platform.Foundation.NSCharacterSet
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.URLQueryAllowedCharacterSet
import platform.Foundation.create
import platform.Foundation.stringByAddingPercentEncodingWithAllowedCharacters
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

@OptIn(BetaInteropApi::class)
actual object PlatformBridge {
    actual val platformName: String = "iOS"
    actual val isIos: Boolean = true

    private fun activeRootController() =
        UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .flatMap { it.windows.filterIsInstance<UIWindow>() }
            .firstOrNull { it.isKeyWindow() }
            ?.rootViewController
            ?: UIApplication.sharedApplication.keyWindow?.rootViewController

    actual fun shareText(title: String, text: String) {
        val rootController = activeRootController() ?: return
        val activityVC = UIActivityViewController(
            activityItems = listOf(text),
            applicationActivities = null
        )
        rootController.presentViewController(activityVC, animated = true, completion = null)
    }

    actual fun openUrl(url: String) {
        val nsUrl = NSURL.URLWithString(url.trim()) ?: return
        // Modern iOS 10+ API — deprecated openURL(url) silently fails on recent iOS simulators
        UIApplication.sharedApplication.openURL(
            nsUrl,
            options = emptyMap<Any?, Any?>(),
            completionHandler = null
        )
    }

    actual fun openWhatsApp(phoneE164Digits: String, message: String) {
        val digits = phoneE164Digits.filter { it.isDigit() }
        val encoded = NSString.create(string = message)
            .stringByAddingPercentEncodingWithAllowedCharacters(NSCharacterSet.URLQueryAllowedCharacterSet)
            ?: ""
        val url = if (digits.isNotBlank()) {
            "https://wa.me/$digits?text=$encoded"
        } else {
            "https://wa.me/?text=$encoded"
        }
        openUrl(url)
    }

    actual fun dialPhone(phone: String) {
        openUrl("tel:${phone.filter { it.isDigit() || it == '+' }}")
    }

    actual fun sendEmail(email: String, subject: String, body: String) {
        val encSubject = NSString.create(string = subject)
            .stringByAddingPercentEncodingWithAllowedCharacters(NSCharacterSet.URLQueryAllowedCharacterSet)
            ?: ""
        val encBody = NSString.create(string = body)
            .stringByAddingPercentEncodingWithAllowedCharacters(NSCharacterSet.URLQueryAllowedCharacterSet)
            ?: ""
        openUrl("mailto:$email?subject=$encSubject&body=$encBody")
    }
}
