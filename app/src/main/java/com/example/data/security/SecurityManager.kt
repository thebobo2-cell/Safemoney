package com.example.data.security

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest

class SecurityManager(private val context: Context) {

    private var sharedPrefs: SharedPreferences

    init {
        sharedPrefs = try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                "secure_finance_prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            Log.e("SecurityManager", "Failed to create EncryptedSharedPreferences, falling back to standard prefs", e)
            context.getSharedPreferences("secure_finance_prefs_fallback", Context.MODE_PRIVATE)
        }
    }

    // Hash the PIN using MessageDigest SHA-256
    fun hashPin(pin: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(pin.toByteArray(Charsets.UTF_8))
            hash.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            pin // Fallback to plain text on rare errors
        }
    }

    // Set and verify PIN details
    fun setPin(pin: String) {
        val hashedPin = hashPin(pin)
        sharedPrefs.edit().putString(KEY_PIN_HASH, hashedPin).apply()
    }

    fun verifyPin(pin: String): Boolean {
        val storedHash = sharedPrefs.getString(KEY_PIN_HASH, null) ?: return false
        return hashPin(pin) == storedHash
    }

    fun hasPin(): Boolean {
        return sharedPrefs.contains(KEY_PIN_HASH)
    }

    // Onboarding Setup
    var isSetupCompleted: Boolean
        get() = sharedPrefs.getBoolean(KEY_SETUP_COMPLETE, false)
        set(value) = sharedPrefs.edit().putBoolean(KEY_SETUP_COMPLETE, value).apply()

    var activeBudgetId: Long
        get() = sharedPrefs.getLong(KEY_ACTIVE_BUDGET, 1L)
        set(value) = sharedPrefs.edit().putLong(KEY_ACTIVE_BUDGET, value).apply()

    var currencySymbol: String
        get() = sharedPrefs.getString(KEY_CURRENCY, "€") ?: "€"
        set(value) = sharedPrefs.edit().putString(KEY_CURRENCY, value).apply()

    var initialBalance: Double
        get() = sharedPrefs.getFloat(KEY_INITIAL_BALANCE, 0f).toDouble()
        set(value) = sharedPrefs.edit().putFloat(KEY_INITIAL_BALANCE, value.toFloat()).apply()

    var useBiometrics: Boolean
        get() = sharedPrefs.getBoolean(KEY_USE_BIOMETRICS, false)
        set(value) = sharedPrefs.edit().putBoolean(KEY_USE_BIOMETRICS, value).apply()

    var isDarkModeEnabled: Boolean
        get() = sharedPrefs.getBoolean(KEY_DARK_MODE, true) // Default is true for "Sophisticated Dark"
        set(value) = sharedPrefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    // Background Autolock Logic
    private var lastBackgroundedTime: Long
        get() = sharedPrefs.getLong(KEY_LAST_BG_TIME, 0L)
        set(value) = sharedPrefs.edit().putLong(KEY_LAST_BG_TIME, value).apply()

    fun onAppBackgrounded() {
        lastBackgroundedTime = System.currentTimeMillis()
    }

    fun shouldLockOnForeground(): Boolean {
        if (!hasPin()) return false // No code PIN, no lock page
        val lastBg = lastBackgroundedTime
        if (lastBg == 0L) return false
        
        // 2 minutes in millis = 120_000
        val backgroundDuration = System.currentTimeMillis() - lastBg
        return backgroundDuration > 120_000
    }

    fun clearBackgroundTime() {
        lastBackgroundedTime = 0L
    }

    // Biometric capability checker
    fun isBiometricHardwareAvailable(): Boolean {
        val biometricManager = BiometricManager.from(context)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        return biometricManager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
    }

    companion object {
        private const val KEY_PIN_HASH = "hashed_pin"
        private const val KEY_SETUP_COMPLETE = "setup_complete"
        private const val KEY_ACTIVE_BUDGET = "active_budget_id"
        private const val KEY_CURRENCY = "currency_symbol"
        private const val KEY_INITIAL_BALANCE = "initial_balance"
        private const val KEY_USE_BIOMETRICS = "use_biometrics"
        private const val KEY_DARK_MODE = "dark_mode_enabled"
        private const val KEY_LAST_BG_TIME = "last_backgrounded_time"
    }
}
