package com.simats.smartcart.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Local persistence for user shopping preferences (budget, categories, and alert/history toggles).
 * Stores only non-sensitive UI preference selections in Android SharedPreferences.
 */
data class UserPreferencesData(
    val hasSavedPreferences: Boolean = false,
    val selectedCategories: Set<String> = emptySet(),
    val maxBudget: Int? = null,
    val priceDropAlerts: Boolean = true,
    val newRecommendations: Boolean = false,
    val useShoppingHistory: Boolean = true
)

object UserPreferencesRepository {
    const val PREFS_NAME = "smartcart_user_preferences"
    const val KEY_HAS_SAVED = "pref_has_saved"
    const val KEY_CATEGORIES = "pref_selected_categories"
    const val KEY_MAX_BUDGET = "pref_max_budget"
    const val KEY_PRICE_DROP_ALERTS = "pref_price_drop_alerts"
    const val KEY_NEW_RECOMMENDATIONS = "pref_new_recommendations"
    const val KEY_USE_SHOPPING_HISTORY = "pref_use_shopping_history"

    val ALLOWED_CATEGORIES = setOf("Audio", "Mobiles", "Laptops", "Fashion", "Home Appliances")

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    internal fun initWithSharedPreferences(sharedPreferences: SharedPreferences) {
        prefs = sharedPreferences
    }

    fun getPreferences(): UserPreferencesData {
        val sp = prefs ?: return UserPreferencesData()
        return try {
            val hasSaved = sp.getBoolean(KEY_HAS_SAVED, false)
            if (!hasSaved) {
                return UserPreferencesData(hasSavedPreferences = false)
            }

            val rawCats = sp.getString(KEY_CATEGORIES, "") ?: ""
            val cats = rawCats.split(",")
                .map { it.trim() }
                .filter { it in ALLOWED_CATEGORIES }
                .toSet()

            val rawBudget = sp.getInt(KEY_MAX_BUDGET, -1)
            val budget = if (rawBudget > 0) rawBudget else null

            UserPreferencesData(
                hasSavedPreferences = true,
                selectedCategories = cats,
                maxBudget = budget,
                priceDropAlerts = sp.getBoolean(KEY_PRICE_DROP_ALERTS, true),
                newRecommendations = sp.getBoolean(KEY_NEW_RECOMMENDATIONS, false),
                useShoppingHistory = sp.getBoolean(KEY_USE_SHOPPING_HISTORY, true)
            )
        } catch (_: Exception) {
            UserPreferencesData()
        }
    }

    fun getSavedBudgetOrNull(): Int? = getPreferences().maxBudget

    fun getSavedPreferencesSummaryOrNull(): String? {
        val data = getPreferences()
        if (!data.hasSavedPreferences || data.selectedCategories.isEmpty()) {
            return null
        }
        return data.selectedCategories.sorted().joinToString(", ")
    }

    fun savePreferences(
        selectedCategories: Set<String>,
        maxBudget: Int?,
        priceDropAlerts: Boolean = true,
        newRecommendations: Boolean = false,
        useShoppingHistory: Boolean = true
    ): Boolean {
        val sp = prefs ?: return false
        val validCats = selectedCategories.map { it.trim() }.filter { it in ALLOWED_CATEGORIES }.toSet()
        val validBudget = if (maxBudget != null && maxBudget > 0) maxBudget else -1

        return try {
            sp.edit()
                .putBoolean(KEY_HAS_SAVED, true)
                .putString(KEY_CATEGORIES, validCats.sorted().joinToString(","))
                .putInt(KEY_MAX_BUDGET, validBudget)
                .putBoolean(KEY_PRICE_DROP_ALERTS, priceDropAlerts)
                .putBoolean(KEY_NEW_RECOMMENDATIONS, newRecommendations)
                .putBoolean(KEY_USE_SHOPPING_HISTORY, useShoppingHistory)
                .commit()
        } catch (_: Exception) {
            false
        }
    }

    fun clearPreferences(): Boolean {
        val sp = prefs ?: return false
        return try {
            sp.edit().clear().commit()
        } catch (_: Exception) {
            false
        }
    }
}
