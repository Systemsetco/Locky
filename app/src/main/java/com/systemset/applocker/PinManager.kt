package com.systemset.applocker

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

class PinManager(context: Context) {
    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
    private val prefs = EncryptedSharedPreferences.create(
        "app_locker_prefs",
        masterKeyAlias,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun setPin(pin: String) {
        prefs.edit().putString("app_pin", pin).apply()
    }

    fun getPin(): String? {
        return prefs.getString("app_pin", null)
    }

    fun isPinSet(): Boolean {
        return getPin() != null
    }

    fun verifyPin(input: String): Boolean {
        return getPin() == input
    }

    fun saveSecurityQuestions(q1: String, a1: String, q2: String, a2: String) {
        prefs.edit()
            .putString("QUESTION_1", q1)
            .putString("ANSWER_1", a1.lowercase().trim())
            .putString("QUESTION_2", q2)
            .putString("ANSWER_2", a2.lowercase().trim())
            .apply()
    }

    fun getSecurityQuestion1(): String? = prefs.getString("QUESTION_1", null)
    fun getSecurityQuestion2(): String? = prefs.getString("QUESTION_2", null)

    fun verifySecurityAnswers(ans1: String, ans2: String): Boolean {
        val stored1 = prefs.getString("ANSWER_1", "")
        val stored2 = prefs.getString("ANSWER_2", "")
        return ans1.lowercase().trim() == stored1 && ans2.lowercase().trim() == stored2
    }

    fun setLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("lock_enabled", enabled).apply()
    }

    fun isLockEnabled(): Boolean {
        return prefs.getBoolean("lock_enabled", false)
    }

    fun setLockedApps(packages: Set<String>) {
        // We must pass a new Set instance to SharedPreferences to ensure it detects changes
        prefs.edit().putStringSet("locked_apps", HashSet(packages)).apply()
    }

    fun getLockedApps(): Set<String> {
        return prefs.getStringSet("locked_apps", emptySet()) ?: emptySet()
    }

    fun isAppLocked(packageName: String): Boolean {
        return getLockedApps().contains(packageName)
    }
}
