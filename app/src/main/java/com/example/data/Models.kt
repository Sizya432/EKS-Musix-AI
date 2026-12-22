package com.example.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAPPED_ADMIN_EMAIL = "kelvin062007@gmail.com"
const val DEFAULT_PRICE_TZS = 25000L
const val DEFAULT_TELEBIRR_PRICE_BIRR = 2200L
const val DEFAULT_AIRTEL_NUMBER = "+255666583748"
const val DEFAULT_TELEBIRR_NUMBER = "+251906566137"
const val DEFAULT_TRIAL_DAYS = 7L
const val TRIAL_DURATION_MS = DEFAULT_TRIAL_DAYS * 86_400_000L
const val DEFAULT_EXPIRED_PREVIEW_SECONDS = 10L
const val DEFAULT_SHARE_MESSAGE = "Check out EKS Music — AI full-length music transcription, 88-key piano roll with 44.1 kHz playback & WAV export, engraved sheet music, and an interactive music academy!"

fun getAppFirstInstallTimeMs(context: Context): Long {
    val now = System.currentTimeMillis()
    return try {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, 0)
        }
        val firstInstall = info.firstInstallTime
        if (firstInstall in 1L..now) firstInstall else now
    } catch (_: Exception) {
        now
    }
}

@Keep
@IgnoreExtraProperties
data class PaymentMethodConfig(
    val id: String = "",
    val name: String = "",
    val number: String = "",
    val price: Long = DEFAULT_PRICE_TZS,
    val currency: String = "TZS",
    val country: String = "",
    val enabled: Boolean = true
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id.ifBlank { slugify(name) },
        "name" to name.trim().take(48),
        "number" to number.trim().take(40),
        "price" to price.coerceAtLeast(0L),
        "currency" to currency.trim().ifBlank { "TZS" }.take(16),
        "country" to country.trim().take(40),
        "enabled" to enabled
    )

    companion object {
        fun slugify(raw: String): String =
            raw.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "method" }.take(32)

        fun fromMap(map: Map<*, *>): PaymentMethodConfig = PaymentMethodConfig(
            id = (map["id"] as? String).orEmpty().ifBlank { slugify((map["name"] as? String).orEmpty()) },
            name = (map["name"] as? String).orEmpty().trim(),
            number = (map["number"] as? String).orEmpty().trim(),
            price = ((map["price"] as? Number)?.toLong() ?: 0L).coerceAtLeast(0L),
            currency = (map["currency"] as? String).orEmpty().trim().ifBlank { "TZS" },
            country = (map["country"] as? String).orEmpty().trim(),
            enabled = (map["enabled"] as? Boolean) ?: true
        )
    }
}

fun defaultPaymentMethods(
    airtelNumber: String = DEFAULT_AIRTEL_NUMBER,
    priceTzs: Long = DEFAULT_PRICE_TZS,
    telebirrNumber: String = DEFAULT_TELEBIRR_NUMBER,
    telebirrPriceBirr: Long = DEFAULT_TELEBIRR_PRICE_BIRR
): List<PaymentMethodConfig> = listOf(
    PaymentMethodConfig(
        id = "airtel_money",
        name = "Airtel Money",
        number = airtelNumber,
        price = priceTzs,
        currency = "TZS",
        country = "Tanzania",
        enabled = true
    ),
    PaymentMethodConfig(
        id = "telebirr",
        name = "Telebirr",
        number = telebirrNumber,
        price = telebirrPriceBirr,
        currency = "Birr",
        country = "Ethiopia",
        enabled = true
    )
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val preferredLanguageCode: String = "en",
    val subscriptionTier: String = "trial",
    val trialStartedAtMs: Long = 0L,
    val trialEndsAtMs: Long = 0L,
    val subscriptionExpiresAtMs: Long = 0L,
    val lifetimePremium: Boolean = false,
    val lastRedeemedCode: String = "",
    val activeDiscountPercent: Long = 0L,
    val activeDiscountCode: String = "",
    val activeDiscountExpiresAtMs: Long = 0L,
    val completedLessonIds: List<String> = emptyList(),
    val quizScoreTotal: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun activeDiscountPercent(profile: UserProfile?, nowMs: Long = System.currentTimeMillis()): Int {
    if (profile == null) return 0
    if (profile.activeDiscountPercent <= 0L) return 0
    if (profile.activeDiscountExpiresAtMs in 1L..nowMs) return 0
    return profile.activeDiscountPercent.toInt().coerceIn(0, 100)
}

fun discountedPrice(basePrice: Long, profile: UserProfile?, nowMs: Long = System.currentTimeMillis()): Long {
    val pct = activeDiscountPercent(profile, nowMs)
    if (pct <= 0) return basePrice.coerceAtLeast(0L)
    if (pct >= 100) return 0L
    val remaining = (basePrice * (100L - pct)) / 100L
    return remaining.coerceAtLeast(0L)
}

@Keep
@IgnoreExtraProperties
data class AppSettings(
    val priceTzs: Long = DEFAULT_PRICE_TZS,
    val currency: String = "TZS",
    val planDurationDays: Long = 30L,
    val airtelNumber: String = DEFAULT_AIRTEL_NUMBER,
    val telebirrNumber: String = DEFAULT_TELEBIRR_NUMBER,
    val telebirrPriceBirr: Long = DEFAULT_TELEBIRR_PRICE_BIRR,
    val paymentMethods: List<Map<String, Any>> = emptyList(),
    val paymentTerms: String = "Pay $DEFAULT_PRICE_TZS TZS via Airtel Money ($DEFAULT_AIRTEL_NUMBER) or $DEFAULT_TELEBIRR_PRICE_BIRR Birr via Telebirr ($DEFAULT_TELEBIRR_NUMBER). Submit your transaction reference below for activation. New members enjoy a 7-day full Premium free trial.",
    val trialDays: Long = DEFAULT_TRIAL_DAYS,
    val expiredPreviewSeconds: Long = DEFAULT_EXPIRED_PREVIEW_SECONDS,
    val autoBonusEnabled: Boolean = false,
    val autoBonusCode: String = "",
    val autoBonusType: String = "free",
    val autoBonusPercent: Long = 100L,
    val autoBonusGrantDays: Long = 7L,
    val autoBonusOfferEndsAtMs: Long = 0L,
    val autoBonusMessage: String = "",
    val apkDownloadUrl: String = "",
    val shareMessage: String = DEFAULT_SHARE_MESSAGE,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedPaymentMethods(): List<PaymentMethodConfig> {
        val parsed = paymentMethods.mapNotNull { raw ->
            val config = PaymentMethodConfig.fromMap(raw)
            if (config.name.isBlank() || config.number.isBlank()) null else config
        }
        return if (parsed.isNotEmpty()) {
            parsed
        } else {
            defaultPaymentMethods(
                airtelNumber = airtelNumber.ifBlank { DEFAULT_AIRTEL_NUMBER },
                priceTzs = if (priceTzs > 0L) priceTzs else DEFAULT_PRICE_TZS,
                telebirrNumber = telebirrNumber.ifBlank { DEFAULT_TELEBIRR_NUMBER },
                telebirrPriceBirr = if (telebirrPriceBirr > 0L) telebirrPriceBirr else DEFAULT_TELEBIRR_PRICE_BIRR
            )
        }
    }

    fun enabledPaymentMethods(): List<PaymentMethodConfig> =
        resolvedPaymentMethods().filter { it.enabled }.ifEmpty { resolvedPaymentMethods() }
}

@Keep
@IgnoreExtraProperties
data class AdminSecurityLock(
    val passwordHash: String = "",
    val salt: String = "",
    val iterations: Long = 120_000L,
    val algorithm: String = "PBKDF2WithHmacSHA256",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BonusCode(
    @DocumentId val id: String = "",
    val code: String = "",
    val active: Boolean = true,
    val benefitType: String = "free",
    val discountPercent: Long = 100L,
    val grantLifetime: Boolean = false,
    val grantDays: Long = 7L,
    val maxUses: Long = 100L,
    val label: String = "",
    val expiresAtMs: Long = 0L,
    val autoGenerated: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentSubmission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val userName: String = "",
    val provider: String = "Airtel Money",
    val payerPhone: String = "",
    val referenceCode: String = "",
    val amountTzs: Long = DEFAULT_PRICE_TZS,
    val currency: String = "TZS",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NoteEvent(
    val pitchMidi: Int = 60,
    val startBeat: Double = 0.0,
    val durationBeats: Double = 1.0,
    val velocity: Int = 92,
    val hand: String = "RH"
) {
    fun toMap(): Map<String, Any> = mapOf(
        "pitchMidi" to pitchMidi.coerceIn(21, 108),
        "startBeat" to startBeat.coerceAtLeast(0.0),
        "durationBeats" to durationBeats.coerceAtLeast(0.125),
        "velocity" to velocity.coerceIn(1, 127),
        "hand" to (if (hand == "LH") "LH" else "RH")
    )

    companion object {
        fun fromMap(map: Map<*, *>): NoteEvent = NoteEvent(
            pitchMidi = ((map["pitchMidi"] as? Number)?.toInt() ?: 60).coerceIn(21, 108),
            startBeat = ((map["startBeat"] as? Number)?.toDouble() ?: 0.0).coerceAtLeast(0.0),
            durationBeats = ((map["durationBeats"] as? Number)?.toDouble() ?: 1.0).coerceAtLeast(0.125),
            velocity = ((map["velocity"] as? Number)?.toInt() ?: 92).coerceIn(1, 127),
            hand = if ((map["hand"] as? String) == "LH") "LH" else "RH"
        )
    }
}

@Keep
@IgnoreExtraProperties
data class TranscriptionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val sourceLabel: String = "",
    val sourceType: String = "demo",
    val keySignature: String = "C Major",
    val timeSignature: String = "4/4",
    val tempoBpm: Long = 116L,
    val genre: String = "Classical",
    val durationSeconds: Double = 16.0,
    val previewOnly: Boolean = false,
    val instruments: List<String> = emptyList(),
    val chords: List<String> = emptyList(),
    val practiceTips: List<String> = emptyList(),
    val notes: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun noteEvents(): List<NoteEvent> = notes.map { NoteEvent.fromMap(it) }
}

data class AccessStatus(
    val hasFullAccess: Boolean,
    val isAdmin: Boolean,
    val isLifetime: Boolean,
    val isPaidPremium: Boolean,
    val isTrialActive: Boolean,
    val trialDaysRemaining: Int,
    val trialHoursRemaining: Int,
    val trialMinutesRemaining: Int = 0,
    val trialSecondsRemaining: Int = 0,
    val trialStartedAtMs: Long = 0L,
    val trialEndsAtMs: Long = 0L,
    val previewLimitSeconds: Int,
    val badgeLabel: String
)

fun computeAccessStatus(
    profile: UserProfile?,
    settings: AppSettings,
    userEmail: String?,
    nowMs: Long = System.currentTimeMillis(),
    installTimeMs: Long = nowMs
): AccessStatus {
    val admin = userEmail.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)
    if (admin) {
        return AccessStatus(
            hasFullAccess = true,
            isAdmin = true,
            isLifetime = true,
            isPaidPremium = true,
            isTrialActive = false,
            trialDaysRemaining = 0,
            trialHoursRemaining = 0,
            previewLimitSeconds = Int.MAX_VALUE,
            badgeLabel = "ADMIN LIFETIME"
        )
    }
    if (profile != null && (profile.lifetimePremium || profile.subscriptionTier == "lifetime")) {
        return AccessStatus(
            hasFullAccess = true,
            isAdmin = false,
            isLifetime = true,
            isPaidPremium = true,
            isTrialActive = false,
            trialDaysRemaining = 0,
            trialHoursRemaining = 0,
            previewLimitSeconds = Int.MAX_VALUE,
            badgeLabel = "LIFETIME PREMIUM"
        )
    }
    if (profile != null && profile.subscriptionExpiresAtMs > nowMs) {
        val remDays = (((profile.subscriptionExpiresAtMs - nowMs) / 86_400_000L) + 1).toInt()
        return AccessStatus(
            hasFullAccess = true,
            isAdmin = false,
            isLifetime = false,
            isPaidPremium = true,
            isTrialActive = false,
            trialDaysRemaining = remDays,
            trialHoursRemaining = 0,
            previewLimitSeconds = Int.MAX_VALUE,
            badgeLabel = "PREMIUM (${remDays}d)"
        )
    }

    // Count 7-day free trial strictly from the day the app was first installed
    // (and respect any earlier cloud trial end date so reinstalling never resets an expired trial).
    val safeInstallMs = if (installTimeMs in 1L..nowMs) installTimeMs else nowMs
    val installTrialEndMs = safeInstallMs + TRIAL_DURATION_MS
    val effectiveTrialStartMs = when {
        profile != null && profile.trialStartedAtMs in 1L..safeInstallMs -> profile.trialStartedAtMs
        else -> safeInstallMs
    }
    val effectiveTrialEndMs = when {
        profile != null && profile.trialEndsAtMs > 0L -> minOf(profile.trialEndsAtMs, installTrialEndMs)
        else -> installTrialEndMs
    }

    if (effectiveTrialEndMs > nowMs) {
        val diff = effectiveTrialEndMs - nowMs
        val days = (diff / 86_400_000L).toInt()
        val hours = ((diff % 86_400_000L) / 3_600_000L).toInt()
        val minutes = ((diff % 3_600_000L) / 60_000L).toInt()
        val seconds = ((diff % 60_000L) / 1_000L).toInt()
        return AccessStatus(
            hasFullAccess = true,
            isAdmin = false,
            isLifetime = false,
            isPaidPremium = false,
            isTrialActive = true,
            trialDaysRemaining = days,
            trialHoursRemaining = hours,
            trialMinutesRemaining = minutes,
            trialSecondsRemaining = seconds,
            trialStartedAtMs = effectiveTrialStartMs,
            trialEndsAtMs = effectiveTrialEndMs,
            previewLimitSeconds = Int.MAX_VALUE,
            badgeLabel = "TRIAL ${days}d ${hours}h ${minutes}m"
        )
    }
    val previewSec = settings.expiredPreviewSeconds.toInt().coerceIn(5, 120)
    return AccessStatus(
        hasFullAccess = false,
        isAdmin = false,
        isLifetime = false,
        isPaidPremium = false,
        isTrialActive = false,
        trialDaysRemaining = 0,
        trialHoursRemaining = 0,
        trialMinutesRemaining = 0,
        trialSecondsRemaining = 0,
        trialStartedAtMs = effectiveTrialStartMs,
        trialEndsAtMs = effectiveTrialEndMs,
        previewLimitSeconds = previewSec,
        badgeLabel = "LOCKED • ${previewSec}s"
    )
}

enum class MusicTab {
    STUDIO,
    ACADEMY,
    PREMIUM,
    SETTINGS,
    ADMIN
}

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data class Loading(val statusMessage: String) : AiTaskState
    data class Success(val message: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}

fun midiToNoteName(midi: Int): String {
    val names = arrayOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
    val pitch = ((midi % 12) + 12) % 12
    val octave = (midi / 12) - 1
    return "${names[pitch]}$octave"
}

fun isBlackKey(midi: Int): Boolean {
    return when (((midi % 12) + 12) % 12) {
        1, 3, 6, 8, 10 -> true
        else -> false
    }
}

fun parseTimeSignature(timeSig: String): Pair<Int, Int> {
    val parts = timeSig.trim().split("/")
    val num = parts.getOrNull(0)?.trim()?.toIntOrNull()?.coerceIn(1, 16) ?: 4
    val den = parts.getOrNull(1)?.trim()?.toIntOrNull()?.let {
        when (it) {
            2, 4, 8, 16 -> it
            else -> 4
        }
    } ?: 4
    return num to den
}

fun parseSafeHttpUrl(raw: String): String? {
    val trimmed = raw.trim()
    return try {
        val uri = java.net.URI(trimmed)
        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase()
        if ((scheme == "https" || scheme == "http") && !host.isNullOrBlank()) trimmed else null
    } catch (_: Exception) {
        null
    }
}
