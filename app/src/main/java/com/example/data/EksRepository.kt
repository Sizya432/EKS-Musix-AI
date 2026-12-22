package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom

class EksRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val random = SecureRandom()

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google first.")
    }

    private fun requireAdmin(): String {
        val user = auth.currentUser ?: throw IllegalStateException("Please sign in with Google first.")
        if (!user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)) {
            throw SecurityException("Access denied: Administrator privileges required.")
        }
        return user.uid
    }

    private fun generateRandomCode(prefix: String, segments: Int = 2): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val cleanPrefix = prefix.uppercase().replace(Regex("[^A-Z0-9-]"), "").trimEnd('-')
        val parts = (1..segments).map {
            (1..4).map { alphabet[random.nextInt(alphabet.length)] }.joinToString("")
        }
        return if (cleanPrefix.isBlank()) parts.joinToString("-")
        else "$cleanPrefix-${parts.joinToString("-")}"
    }

    suspend fun ensureUserProfile(
        preferredLanguageCode: String = "en",
        installTimeMs: Long = System.currentTimeMillis()
    ): Result<UserProfile> {
        var path = "users"
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
            val uid = user.uid
            val ref = db.collection("users").document(uid)
            path = ref.path
            val snap = ref.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                return Result.success(existing ?: UserProfile(userId = uid))
            }
            val now = System.currentTimeMillis()
            val isAdmin = user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)
            val trialStart = if (installTimeMs in 1L..now) installTimeMs else now
            val trialEnd = trialStart + TRIAL_DURATION_MS
            val payload = mapOf(
                "userId" to uid,
                "displayName" to (user.displayName?.take(100).orEmpty().ifBlank { "Musician" }),
                "email" to (user.email?.take(180).orEmpty()),
                "preferredLanguageCode" to preferredLanguageCode.take(12).ifBlank { "en" },
                "subscriptionTier" to if (isAdmin) "lifetime" else "trial",
                "trialStartedAtMs" to trialStart,
                "trialEndsAtMs" to trialEnd,
                "subscriptionExpiresAtMs" to 0L,
                "lifetimePremium" to isAdmin,
                "completedLessonIds" to emptyList<String>(),
                "quizScoreTotal" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    displayName = payload["displayName"] as String,
                    email = payload["email"] as String,
                    preferredLanguageCode = payload["preferredLanguageCode"] as String,
                    subscriptionTier = payload["subscriptionTier"] as String,
                    trialStartedAtMs = trialStart,
                    trialEndsAtMs = trialEnd,
                    subscriptionExpiresAtMs = 0L,
                    lifetimePremium = isAdmin
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeAppSettings(): Flow<AppSettings> =
        db.collection("app_config").document("settings")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppSettings()
                } else {
                    AppSettings()
                }
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                if (auth.currentUser != null) {
                    handleFirestoreError(fsErr ?: error, OperationType.GET, "app_config/settings")
                }
                emit(AppSettings())
            }

    fun observeTranscriptions(userId: String): Flow<List<TranscriptionRecord>> =
        db.collection("users").document(userId).collection("transcriptions")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .snapshots()
            .map { it.toObjects(TranscriptionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, "users/$userId/transcriptions")
                }
                throw error
            }

    fun observeMyPayments(userId: String): Flow<List<PaymentSubmission>> =
        db.collection("payment_submissions")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(PaymentSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, "payment_submissions")
                }
                throw error
            }

    fun observeAllPaymentsForAdmin(): Flow<List<PaymentSubmission>> =
        db.collection("payment_submissions")
            .snapshots()
            .map { snap ->
                snap.toObjects(PaymentSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                handleFirestoreError(fsErr ?: error, OperationType.LIST, "payment_submissions")
                throw error
            }

    fun observeBonusCodesForAdmin(): Flow<List<BonusCode>> =
        db.collection("bonus_codes")
            .snapshots()
            .map { snap ->
                snap.toObjects(BonusCode::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                handleFirestoreError(fsErr ?: error, OperationType.LIST, "bonus_codes")
                throw error
            }

    suspend fun updatePreferredLanguage(languageCode: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            ref.update(
                mapOf(
                    "preferredLanguageCode" to languageCode.take(12),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordLessonAndQuizProgress(
        lessonId: String,
        addedScore: Long
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val snap = ref.get().await()
            val existing = snap.toObject(UserProfile::class.java)
            val updatedLessons = ((existing?.completedLessonIds ?: emptyList()) + lessonId)
                .distinct()
                .take(150)
            val newScore = ((existing?.quizScoreTotal ?: 0L) + addedScore).coerceIn(0L, 10_000_000L)
            ref.update(
                mapOf(
                    "completedLessonIds" to updatedLessons,
                    "quizScoreTotal" to newScore,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTranscription(record: TranscriptionRecord): Result<String> {
        var path = "users/transcriptions"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("transcriptions")
            val docRef = col.document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to record.title.take(150).ifBlank { "Untitled Score" },
                "sourceLabel" to record.sourceLabel.take(280),
                "sourceType" to (if (record.sourceType in listOf("local", "social", "demo")) record.sourceType else "demo"),
                "keySignature" to record.keySignature.take(30),
                "timeSignature" to record.timeSignature.take(12),
                "tempoBpm" to record.tempoBpm.coerceIn(30L, 300L),
                "genre" to record.genre.take(55),
                "durationSeconds" to record.durationSeconds.coerceIn(0.0, 14400.0),
                "previewOnly" to record.previewOnly,
                "instruments" to record.instruments.take(20),
                "chords" to record.chords.take(60),
                "practiceTips" to record.practiceTips.take(18),
                "notes" to record.notes.take(450),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTranscription(transcriptionId: String): Result<Unit> {
        var path = "users/transcriptions/$transcriptionId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("transcriptions").document(transcriptionId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun submitPayment(
        provider: String,
        payerPhone: String,
        referenceCode: String,
        amountTzs: Long,
        currency: String = "TZS"
    ): Result<Unit> {
        var path = "payment_submissions"
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("Please sign in first.")
            val uid = user.uid
            val cleanProvider = provider.trim().take(48).ifBlank { "Airtel Money" }
            val cleanPhone = payerPhone.trim()
            val cleanRef = referenceCode.trim()
            val cleanCurrency = currency.trim().take(16).ifBlank { "TZS" }
            require(cleanProvider.length in 2..48) { "Select a valid payment method." }
            require(cleanPhone.length in 5..32) { "Enter a valid phone number." }
            require(cleanRef.length in 3..80) { "Enter the transaction reference code." }
            val docRef = db.collection("payment_submissions").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "userEmail" to (user.email?.take(180).orEmpty()),
                "userName" to (user.displayName?.take(100).orEmpty().ifBlank { "Member" }),
                "provider" to cleanProvider,
                "payerPhone" to cleanPhone,
                "referenceCode" to cleanRef,
                "amountTzs" to amountTzs.coerceIn(0L, 100_000_000L),
                "currency" to cleanCurrency,
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun redeemBonusCode(rawCode: String): Result<String> {
        var path = "bonus_codes"
        return try {
            val uid = requireUserId()
            val code = rawCode.trim().uppercase().replace(Regex("[^A-Z0-9_-]"), "")
            require(code.length in 3..64) { "Invalid bonus code format." }
            path = "bonus_codes/$code"
            val codeSnap = db.collection("bonus_codes").document(code).get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalArgumentException("Bonus code not found."))
            }
            val bonus = codeSnap.toObject(BonusCode::class.java)
                ?: return Result.failure(IllegalStateException("Invalid code record."))
            if (!bonus.active) {
                return Result.failure(IllegalStateException("This bonus code is no longer active."))
            }
            val now = System.currentTimeMillis()
            if (bonus.expiresAtMs > 0L && bonus.expiresAtMs < now) {
                return Result.failure(IllegalStateException("This bonus code offer has expired."))
            }
            val redemptionId = "${uid}_$code"
            val redemptionRef = db.collection("bonus_redemptions").document(redemptionId)
            val already = redemptionRef.get().await()
            if (already.exists()) {
                return Result.failure(IllegalStateException("You have already redeemed this code."))
            }
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            val profile = userSnap.toObject(UserProfile::class.java) ?: UserProfile(userId = uid)

            val batch = db.batch()
            batch.set(
                redemptionRef,
                mapOf(
                    "userId" to uid,
                    "code" to code,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val isDiscount = bonus.benefitType == "discount"
            val pct = bonus.discountPercent.coerceIn(1L, 100L)
            if (isDiscount) {
                val days = bonus.grantDays.coerceIn(1L, 3650L)
                val expiry = now + (days * 86_400_000L)
                batch.update(
                    userRef,
                    mapOf(
                        "lastRedeemedCode" to code,
                        "activeDiscountPercent" to pct,
                        "activeDiscountCode" to code,
                        "activeDiscountExpiresAtMs" to expiry,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else if (bonus.grantLifetime) {
                batch.update(
                    userRef,
                    mapOf(
                        "lastRedeemedCode" to code,
                        "lifetimePremium" to true,
                        "subscriptionTier" to "lifetime",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                val baseMs = maxOf(now, profile.subscriptionExpiresAtMs)
                val newExpiry = baseMs + (bonus.grantDays.coerceAtLeast(1L) * 86_400_000L)
                batch.update(
                    userRef,
                    mapOf(
                        "lastRedeemedCode" to code,
                        "lifetimePremium" to profile.lifetimePremium,
                        "subscriptionTier" to if (profile.lifetimePremium) "lifetime" else "premium",
                        "subscriptionExpiresAtMs" to newExpiry,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            val message = when {
                isDiscount -> "Discount unlocked! ${pct}% OFF all payment methods for ${bonus.grantDays.coerceAtLeast(1L)} days!"
                bonus.grantLifetime -> "Lifetime Premium unlocked permanently!"
                else -> "Activated +${bonus.grantDays} days of Premium access!"
            }
            Result.success(message)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN ACTIONS ---
    suspend fun fetchAdminSecurityLock(): Result<AdminSecurityLock?> {
        val path = "admin_security/lock"
        return try {
            requireAdmin()
            val snap = db.document(path).get().await()
            if (!snap.exists()) return Result.success(null)
            val lock = snap.toObject(AdminSecurityLock::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(lock?.takeIf { it.passwordHash.isNotBlank() && it.salt.isNotBlank() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun saveAdminPassword(hashed: AdminPasswordHasher.HashedPassword): Result<AdminSecurityLock> {
        val path = "admin_security/lock"
        return try {
            requireAdmin()
            val payload = mapOf(
                "passwordHash" to hashed.passwordHash,
                "salt" to hashed.salt,
                "iterations" to hashed.iterations,
                "algorithm" to hashed.algorithm,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(path).set(payload).await()
            Result.success(
                AdminSecurityLock(
                    passwordHash = hashed.passwordHash,
                    salt = hashed.salt,
                    iterations = hashed.iterations,
                    algorithm = hashed.algorithm
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAppSettings(settings: AppSettings): Result<Unit> {
        val path = "app_config/settings"
        return try {
            requireAdmin()
            val methods = settings.resolvedPaymentMethods().take(15)
            val airtel = methods.firstOrNull { it.name.contains("airtel", ignoreCase = true) }
            val telebirr = methods.firstOrNull { it.name.contains("telebirr", ignoreCase = true) }
            val autoType = if (settings.autoBonusType == "discount") "discount" else "free"
            val payload = mapOf(
                "priceTzs" to (airtel?.price ?: settings.priceTzs).coerceIn(0L, 100_000_000L),
                "currency" to (airtel?.currency ?: settings.currency).trim().take(12).ifBlank { "TZS" },
                "planDurationDays" to settings.planDurationDays.coerceIn(1L, 3650L),
                "airtelNumber" to (airtel?.number ?: settings.airtelNumber).trim().take(30),
                "telebirrNumber" to (telebirr?.number ?: settings.telebirrNumber).trim().take(30),
                "telebirrPriceBirr" to (telebirr?.price ?: settings.telebirrPriceBirr).coerceIn(0L, 100_000_000L),
                "paymentMethods" to methods.map { it.toMap() },
                "paymentTerms" to settings.paymentTerms.trim().take(1900),
                "trialDays" to settings.trialDays.coerceIn(0L, 90L),
                "expiredPreviewSeconds" to settings.expiredPreviewSeconds.coerceIn(5L, 120L),
                "autoBonusEnabled" to settings.autoBonusEnabled,
                "autoBonusCode" to settings.autoBonusCode.trim().uppercase().take(60),
                "autoBonusType" to autoType,
                "autoBonusPercent" to settings.autoBonusPercent.coerceIn(1L, 100L),
                "autoBonusGrantDays" to settings.autoBonusGrantDays.coerceIn(0L, 3650L),
                "autoBonusOfferEndsAtMs" to settings.autoBonusOfferEndsAtMs.coerceAtLeast(0L),
                "autoBonusMessage" to settings.autoBonusMessage.trim().take(480),
                "apkDownloadUrl" to (parseSafeHttpUrl(settings.apkDownloadUrl)?.take(500).orEmpty()),
                "shareMessage" to settings.shareMessage.trim().ifBlank { DEFAULT_SHARE_MESSAGE }.take(600),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(path).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createBonusCode(
        prefix: String,
        benefitType: String = "free",
        discountPercent: Long = 100L,
        grantLifetime: Boolean = false,
        grantDays: Long = 7L,
        offerSpanHours: Long = 24L,
        maxUses: Long = 500L,
        label: String = "",
        autoGenerated: Boolean = false
    ): Result<String> {
        var path = "bonus_codes"
        return try {
            val uid = requireAdmin()
            val cleanType = if (benefitType == "discount") "discount" else "free"
            val cleanPct = if (cleanType == "discount") discountPercent.coerceIn(1L, 99L) else 100L
            val effectiveLifetime = cleanType == "free" && grantLifetime
            val codePrefix = when {
                effectiveLifetime -> "EKS-LIFE"
                cleanType == "discount" -> if (prefix.isBlank()) "EKS-OFF$cleanPct" else prefix
                else -> prefix.ifBlank { "EKS-FREE" }
            }
            val code = generateRandomCode(codePrefix)
            path = "bonus_codes/$code"
            val expiresAtMs = if (offerSpanHours <= 0L) 0L
            else System.currentTimeMillis() + (offerSpanHours * 3_600_000L)
            val payload = mapOf(
                "code" to code,
                "active" to true,
                "benefitType" to cleanType,
                "discountPercent" to cleanPct,
                "grantLifetime" to effectiveLifetime,
                "grantDays" to if (effectiveLifetime) 0L else grantDays.coerceIn(1L, 3650L),
                "maxUses" to maxUses.coerceIn(1L, 1_000_000L),
                "label" to label.trim().take(110),
                "expiresAtMs" to expiresAtMs,
                "autoGenerated" to autoGenerated,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("bonus_codes").document(code).set(payload).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleAutoBonusCampaign(
        currentSettings: AppSettings,
        enabled: Boolean,
        benefitType: String,
        discountPercent: Long,
        grantDays: Long,
        offerSpanHours: Long,
        message: String
    ): Result<String> {
        return try {
            requireAdmin()
            if (!enabled) {
                saveAppSettings(currentSettings.copy(autoBonusEnabled = false)).getOrThrow()
                return Result.success("Auto bonus campaign turned OFF.")
            }
            val cleanType = if (benefitType == "discount") "discount" else "free"
            val cleanPct = if (cleanType == "discount") discountPercent.coerceIn(1L, 99L) else 100L
            val spanHours = offerSpanHours.coerceIn(1L, 720L)
            val labelText = if (cleanType == "discount") {
                "Auto Discount (${cleanPct}% OFF for ${grantDays}d)"
            } else {
                "Auto Free Bonus (${grantDays}d)"
            }
            val code = createBonusCode(
                prefix = if (cleanType == "discount") "EKS-OFF" else "EKS-AUTO",
                benefitType = cleanType,
                discountPercent = cleanPct,
                grantLifetime = false,
                grantDays = grantDays,
                offerSpanHours = spanHours,
                maxUses = 100_000L,
                label = labelText,
                autoGenerated = true
            ).getOrThrow()
            val offerEndsAt = System.currentTimeMillis() + (spanHours * 3_600_000L)
            val defaultBanner = if (cleanType == "discount") {
                "Flash Discount! Redeem code $code within ${spanHours}h for ${cleanPct}% OFF Premium."
            } else {
                "Welcome bonus! Redeem code $code within ${spanHours}h for +$grantDays days FREE Premium."
            }
            saveAppSettings(
                currentSettings.copy(
                    autoBonusEnabled = true,
                    autoBonusCode = code,
                    autoBonusType = cleanType,
                    autoBonusPercent = cleanPct,
                    autoBonusGrantDays = grantDays,
                    autoBonusOfferEndsAtMs = offerEndsAt,
                    autoBonusMessage = message.ifBlank { defaultBanner }
                )
            ).getOrThrow()
            Result.success(
                if (cleanType == "discount") "Auto discount ON! ${cleanPct}% OFF code $code live for ${spanHours}h."
                else "Auto free bonus ON! Code $code (+${grantDays}d) live for ${spanHours}h."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("EksRepo", "Failed to toggle auto bonus campaign", e)
            Result.failure(e)
        }
    }

    suspend fun setBonusCodeActive(code: String, active: Boolean): Result<Unit> {
        val path = "bonus_codes/$code"
        return try {
            requireAdmin()
            db.document(path).update(
                mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewPaymentSubmission(
        submission: PaymentSubmission,
        approve: Boolean,
        planDurationDays: Long
    ): Result<Unit> {
        val path = "payment_submissions/${submission.id}"
        return try {
            requireAdmin()
            val batch = db.batch()
            val subRef = db.collection("payment_submissions").document(submission.id)
            batch.update(
                subRef,
                mapOf(
                    "status" to if (approve) "approved" else "rejected",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (approve) {
                val userRef = db.collection("users").document(submission.userId)
                val userSnap = userRef.get().await()
                val existing = userSnap.toObject(UserProfile::class.java)
                val isLifetimePayment = submission.provider.contains("lifetime", ignoreCase = true)
                val base = maxOf(System.currentTimeMillis(), existing?.subscriptionExpiresAtMs ?: 0L)
                val newExpiry = base + (planDurationDays.coerceAtLeast(1L) * 86_400_000L)
                val updates = if (isLifetimePayment || existing?.lifetimePremium == true) {
                    mapOf(
                        "lifetimePremium" to true,
                        "subscriptionTier" to "lifetime",
                        "subscriptionExpiresAtMs" to newExpiry,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                } else {
                    mapOf(
                        "subscriptionTier" to "premium",
                        "subscriptionExpiresAtMs" to newExpiry,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                }
                batch.update(userRef, updates)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
