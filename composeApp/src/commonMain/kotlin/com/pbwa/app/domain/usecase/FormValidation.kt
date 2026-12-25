package com.pbwa.app.domain.usecase

import com.pbwa.app.domain.model.DynamicForm
import com.pbwa.app.domain.model.FormFieldDef
import com.pbwa.app.domain.model.FormFieldType
import com.pbwa.app.localization.NoticesStrings
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

/**
 * Shared client-side & DB-safety validation limits for PBWA forms, CMS, and payments.
 * Note: Mirror these rules server-side (Supabase/Postgres CHECK + RLS or Firestore rules)
 * once your live backend is attached.
 */
object PbwaFormLimits {
    const val MAX_NAME_LENGTH = 60
    const val EMAIL_MAX = 100
    const val SHORT_TEXT_MAX = 120
    const val PARAGRAPH_MAX = 500
    const val PHONE_DIGITS = 10
    const val MIN_NAME_LENGTH = 2
    const val MIN_PARAGRAPH_LENGTH = 5
    const val MIN_TITLE_LENGTH = 3
    const val MIN_NOTICE_BODY_LENGTH = 10
    const val MIN_EVENT_VENUE_LENGTH = 3
    const val MAX_FEE_INR = 500_000
    const val MAX_PAYMENT_REF_LENGTH = 24

    // Admin CMS limits to keep Firestore/Postgres documents bounded
    const val FORM_TITLE_MAX = 100
    const val FORM_DESC_MAX = 400
    const val QUESTION_LABEL_MAX = 150
    const val OPTION_MAX = 80
    const val FEE_DIGITS_MAX = 6
    const val NOTICE_TITLE_MAX = 100
    const val NOTICE_BODY_MAX = 1000
    const val EVENT_TITLE_MAX = 100
    const val EVENT_SUBTITLE_MAX = 80
    const val EVENT_VENUE_MAX = 140
    const val EVENT_DESC_MAX = 600
    const val CUSTOM_EVENT_TYPE_MAX = 40
    const val HERO_TITLE_MAX = 90
    const val HERO_SUBTITLE_MAX = 140
    const val BANNER_URL_MAX = 300
    const val BANNER_CAPTION_MAX = 60
}

object FormValidation {
    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val multiSpaceRegex = Regex("\\s+")
    private val httpsUrlRegex = Regex("^https://[A-Za-z0-9.-]+\\.[A-Za-z]{2,}(/[^\\s]*)?$")
    private val paymentRefRegex = Regex("^[A-Za-z0-9\\-/]{0,24}$")

    /**
     * Collapses repeated whitespace and trims leading/trailing spaces so search and CSV exports stay clean.
     */
    fun collapseSpaces(raw: String): String = multiSpaceRegex.replace(raw.trim(), " ")

    fun todayIst(): LocalDate = Clock.System.todayIn(TimeZone.of("Asia/Kolkata"))

    fun isValidIsoDate(iso: String): Boolean =
        iso.length == 10 && runCatching { LocalDate.parse(iso.trim()) }.getOrNull() != null

    fun isTodayOrFuture(iso: String): Boolean {
        val parsed = runCatching { LocalDate.parse(iso.trim()) }.getOrNull() ?: return false
        return parsed >= todayIst()
    }

    fun isTodayOrPast(iso: String): Boolean {
        val parsed = runCatching { LocalDate.parse(iso.trim()) }.getOrNull() ?: return false
        return parsed <= todayIst()
    }

    fun isValidHttpsUrl(raw: String): Boolean {
        val url = raw.trim()
        return url.isNotEmpty() &&
            url.length <= PbwaFormLimits.BANNER_URL_MAX &&
            httpsUrlRegex.matches(url)
    }

    /**
     * Strict allowlist for human names (English letters, Bengali script block, spaces, '.', '\'', '-').
     * Blocks digits, commas, URLs, symbols, and emojis.
     */
    fun isValidPersonName(raw: String): Boolean {
        val value = collapseSpaces(raw)
        if (value.length < PbwaFormLimits.MIN_NAME_LENGTH || value.length > PbwaFormLimits.MAX_NAME_LENGTH) {
            return false
        }
        return value.all { ch ->
            ch.isLetter() || ch.code in 0x0980..0x09FF || ch == ' ' || ch == '.' || ch == '\'' || ch == '-'
        } && value.any { it.isLetter() || it.code in 0x0980..0x09E5 }
    }

    fun isValidCustomEventType(raw: String): Boolean {
        val value = collapseSpaces(raw)
        if (value.length < 2 || value.length > PbwaFormLimits.CUSTOM_EVENT_TYPE_MAX) return false
        return value.all { ch ->
            ch.isLetterOrDigit() || ch.code in 0x0980..0x09FF || ch == ' ' || ch == '-' || ch == '&' || ch == '/'
        }
    }

    fun isNameField(field: FormFieldDef): Boolean =
        field.type == FormFieldType.TEXT && field.label.lowercase().contains("name")

    fun isEmailField(field: FormFieldDef): Boolean {
        if (field.type != FormFieldType.TEXT) return false
        val l = field.label.lowercase()
        return l.contains("email") || l.contains("e-mail")
    }

    fun numericRangeFor(field: FormFieldDef): IntRange? {
        if (field.type != FormFieldType.TEXT) return null
        val l = field.label.lowercase()
        return when {
            l.contains("age") -> 1..120
            l.contains("attendee") || l.contains("household") || l.contains("quantity") || l.contains("number of") -> 1..50
            else -> null
        }
    }

    fun maxLengthFor(field: FormFieldDef): Int = when (field.type) {
        FormFieldType.PHONE -> PbwaFormLimits.PHONE_DIGITS
        FormFieldType.PARAGRAPH -> PbwaFormLimits.PARAGRAPH_MAX
        FormFieldType.DATE -> 10
        FormFieldType.TEXT -> when {
            numericRangeFor(field) != null -> 3
            isEmailField(field) -> PbwaFormLimits.EMAIL_MAX
            isNameField(field) -> PbwaFormLimits.MAX_NAME_LENGTH
            else -> PbwaFormLimits.SHORT_TEXT_MAX
        }
        else -> 200
    }

    /**
     * Normalizes pasted/typed phone strings into at most 10 digits.
     * Supports pasting `+91 98201 44102` or `09820144102` cleanly.
     */
    fun sanitizePhoneInput(raw: String): String {
        val digitsOnly = raw.filter(Char::isDigit)
        val stripped = when {
            digitsOnly.length == 12 && digitsOnly.startsWith("91") -> digitsOnly.drop(2)
            digitsOnly.length == 11 && digitsOnly.startsWith("0") -> digitsOnly.drop(1)
            else -> digitsOnly
        }
        return stripped.take(PbwaFormLimits.PHONE_DIGITS)
    }

    fun sanitizeInput(field: FormFieldDef, raw: String): String = when {
        field.type == FormFieldType.PHONE -> sanitizePhoneInput(raw)
        numericRangeFor(field) != null -> raw.filter(Char::isDigit).take(maxLengthFor(field))
        field.type == FormFieldType.TEXT -> raw.replace('\n', ' ').take(maxLengthFor(field))
        field.type == FormFieldType.PARAGRAPH -> raw.take(maxLengthFor(field))
        else -> raw
    }

    /**
     * Lookup helper keyed primarily by [FormFieldDef.id] with graceful fallback to [FormFieldDef.label].
     */
    fun answerFor(answers: Map<String, String>, field: FormFieldDef): String =
        answers[field.id] ?: answers[field.label] ?: ""

    /**
     * Prevents accidental duplicate submissions from the same member phone or name on a form.
     */
    fun hasAlreadySubmitted(form: DynamicForm, memberPhone: String, memberName: String): Boolean {
        val normalizedPhone = sanitizePhoneInput(memberPhone)
        val normalizedName = collapseSpaces(memberName).lowercase()
        return form.submissions.any { sub ->
            val subPhone = sanitizePhoneInput(sub.memberPhone)
            val subName = collapseSpaces(sub.memberName).lowercase()
            (normalizedPhone.length == 10 && subPhone == normalizedPhone) ||
                (normalizedName.isNotEmpty() && subName == normalizedName)
        }
    }

    /**
     * Validates a single [field] value. Returns a localized error string, or null when valid.
     */
    fun validateField(
        field: FormFieldDef,
        rawValue: String,
        strings: NoticesStrings
    ): String? {
        val value = collapseSpaces(rawValue)

        if (value.isEmpty()) {
            return if (field.required) "${strings.pleaseAnswerPrefix} ${field.label}" else null
        }

        val numRange = numericRangeFor(field)
        if (numRange != null) {
            val parsed = value.toIntOrNull()
            return if (parsed == null || parsed !in numRange) {
                "Enter a valid number between ${numRange.first} and ${numRange.last}."
            } else null
        }

        return when (field.type) {
            FormFieldType.PHONE -> {
                val digits = sanitizePhoneInput(value)
                if (digits.length != PbwaFormLimits.PHONE_DIGITS || digits.first() !in listOf('6', '7', '8', '9')) {
                    strings.errInvalidPhone
                } else null
            }

            FormFieldType.TEXT -> when {
                isEmailField(field) -> {
                    when {
                        value.length > PbwaFormLimits.EMAIL_MAX -> "${strings.errMaxLengthPrefix} ${PbwaFormLimits.EMAIL_MAX}"
                        !emailRegex.matches(value) -> strings.errInvalidEmail
                        else -> null
                    }
                }
                isNameField(field) -> {
                    when {
                        value.length > PbwaFormLimits.MAX_NAME_LENGTH -> "${strings.errMaxLengthPrefix} ${PbwaFormLimits.MAX_NAME_LENGTH}"
                        !isValidPersonName(value) -> strings.errInvalidName
                        else -> null
                    }
                }
                value.length > PbwaFormLimits.SHORT_TEXT_MAX -> "${strings.errMaxLengthPrefix} ${PbwaFormLimits.SHORT_TEXT_MAX}"
                else -> null
            }

            FormFieldType.PARAGRAPH -> when {
                field.required && value.length < PbwaFormLimits.MIN_PARAGRAPH_LENGTH -> strings.errParagraphTooShort
                value.length > PbwaFormLimits.PARAGRAPH_MAX -> "${strings.errMaxLengthPrefix} ${PbwaFormLimits.PARAGRAPH_MAX}"
                else -> null
            }

            FormFieldType.RADIO, FormFieldType.DROPDOWN -> {
                if (field.options.isNotEmpty() && value !in field.options) strings.errInvalidSelection
                else null
            }

            FormFieldType.YES_NO -> {
                if (value != "Yes" && value != "No") strings.errInvalidSelection
                else null
            }

            FormFieldType.CHECKBOX -> {
                val picked = value.split(",").map { it.trim() }.filter { it.isNotBlank() }
                when {
                    picked.isEmpty() && field.required -> "${strings.pleaseAnswerPrefix} ${field.label}"
                    field.options.isNotEmpty() && picked.any { it !in field.options } -> strings.errInvalidSelection
                    else -> null
                }
            }

            FormFieldType.DATE -> {
                if (!isValidIsoDate(value)) strings.errInvalidDate else null
            }
        }
    }

    /**
     * Validates every field on [form] and returns a map keyed by `field.id -> error message`.
     * Empty map means the entire form is valid and safe to submit.
     */
    fun validateForm(
        form: DynamicForm,
        answers: Map<String, String>,
        strings: NoticesStrings
    ): Map<String, String> {
        val errors = linkedMapOf<String, String>()
        form.fields.forEach { field ->
            val err = validateField(field, answerFor(answers, field), strings)
            if (err != null) errors[field.id] = err
        }
        return errors
    }

    /**
     * Keys answers strictly by `field.id`, collapses whitespace, and formats phone numbers consistently (`+91 XXXXXXXXXX`).
     */
    fun normalizeAnswers(form: DynamicForm, answers: Map<String, String>): Map<String, String> =
        buildMap {
            form.fields.forEach { field ->
                val raw = collapseSpaces(answerFor(answers, field))
                if (raw.isEmpty()) return@forEach
                val normalized = when (field.type) {
                    FormFieldType.PHONE -> "+91 ${sanitizePhoneInput(raw)}"
                    FormFieldType.CHECKBOX -> raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.joinToString(", ")
                    else -> raw.take(maxLengthFor(field))
                }
                put(field.id, normalized)
            }
        }

    fun validatePaymentRef(raw: String): String? {
        val value = raw.trim()
        if (value.isEmpty()) return null
        if (value.length > PbwaFormLimits.MAX_PAYMENT_REF_LENGTH || !paymentRefRegex.matches(value)) {
            return "Use only letters, digits, '-' or '/' (max ${PbwaFormLimits.MAX_PAYMENT_REF_LENGTH} chars)."
        }
        return null
    }
}
