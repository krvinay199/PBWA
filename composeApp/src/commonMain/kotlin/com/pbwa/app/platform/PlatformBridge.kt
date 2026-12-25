package com.pbwa.app.platform

/**
 * Thin multiplatform bridge for native OS actions (share sheet, WhatsApp handoff, external URLs).
 * Firebase Auth / Firestore / FCM native SDK bindings follow this exact same expect/actual pattern
 * once google-services.json and GoogleService-Info.plist are attached.
 */
expect object PlatformBridge {
    val platformName: String
    val isIos: Boolean

    fun shareText(title: String, text: String)
    fun openUrl(url: String)
    fun openWhatsApp(phoneE164Digits: String, message: String)
    fun dialPhone(phone: String)
    fun sendEmail(email: String, subject: String, body: String)
}
