package com.simats.smartcart

import android.content.SharedPreferences
import com.simats.smartcart.data.UserPreferencesRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class UserPreferencesRepositoryTest {

    private class FakeSharedPreferences(
        private val store: MutableMap<String, Any?> = mutableMapOf()
    ) : SharedPreferences {
        override fun getAll(): MutableMap<String, *> = store
        override fun getString(key: String?, defValue: String?): String? =
            (store[key] as? String) ?: defValue
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
            @Suppress("UNCHECKED_CAST") ((store[key] as? MutableSet<String>) ?: defValues)
        override fun getInt(key: String?, defValue: Int): Int {
            val v = store[key] ?: return defValue
            return v as? Int ?: throw ClassCastException("Not an Int")
        }
        override fun getLong(key: String?, defValue: Long): Long = (store[key] as? Long) ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = (store[key] as? Float) ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = (store[key] as? Boolean) ?: defValue
        override fun contains(key: String?): Boolean = store.containsKey(key)
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val pending = mutableMapOf<String, Any?>()
            private var clearAll = false
            override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply { if (key != null) pending[key] = value }
            override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = apply { if (key != null) pending[key] = values }
            override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply { if (key != null) pending[key] = value }
            override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply { if (key != null) pending[key] = value }
            override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply { if (key != null) pending[key] = value }
            override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply { if (key != null) pending[key] = value }
            override fun remove(key: String?): SharedPreferences.Editor = apply { if (key != null) pending[key] = null }
            override fun clear(): SharedPreferences.Editor = apply { clearAll = true }
            override fun commit(): Boolean { apply(); return true }
            override fun apply() {
                if (clearAll) store.clear()
                pending.forEach { (k, v) -> if (v == null) store.remove(k) else store[k] = v }
            }
        }
    }

    private lateinit var fakePrefs: FakeSharedPreferences

    @Before
    fun setUp() {
        fakePrefs = FakeSharedPreferences()
        UserPreferencesRepository.initWithSharedPreferences(fakePrefs)
    }

    @Test
    fun noSavedPreferences_returnsSafeUnsetValues() {
        val data = UserPreferencesRepository.getPreferences()
        assertFalse(data.hasSavedPreferences)
        assertNull(data.maxBudget)
        assertTrue(data.selectedCategories.isEmpty())
        assertNull(UserPreferencesRepository.getSavedBudgetOrNull())
        assertNull(UserPreferencesRepository.getSavedPreferencesSummaryOrNull())
    }

    @Test
    fun budgetAndMultipleCategories_persistAndReadBack() {
        val ok = UserPreferencesRepository.savePreferences(
            selectedCategories = setOf("Audio", "Mobiles", "Laptops"),
            maxBudget = 2500,
            priceDropAlerts = false,
            newRecommendations = true,
            useShoppingHistory = false
        )
        assertTrue(ok)

        val read = UserPreferencesRepository.getPreferences()
        assertTrue(read.hasSavedPreferences)
        assertEquals(2500, read.maxBudget)
        assertEquals(setOf("Audio", "Mobiles", "Laptops"), read.selectedCategories)
        assertFalse(read.priceDropAlerts)
        assertTrue(read.newRecommendations)
        assertFalse(read.useShoppingHistory)
        assertEquals(2500, UserPreferencesRepository.getSavedBudgetOrNull())
        assertEquals("Audio, Laptops, Mobiles", UserPreferencesRepository.getSavedPreferencesSummaryOrNull())
    }

    @Test
    fun clearPreferences_resetsToUnsetSafely() {
        UserPreferencesRepository.savePreferences(setOf("Audio"), 3000)
        assertTrue(UserPreferencesRepository.clearPreferences())
        val after = UserPreferencesRepository.getPreferences()
        assertFalse(after.hasSavedPreferences)
        assertNull(after.maxBudget)
        assertTrue(after.selectedCategories.isEmpty())
    }

    @Test
    fun unselectedBudget_remainsNullRatherThanInvented() {
        UserPreferencesRepository.savePreferences(setOf("Mobiles"), null)
        assertNull(UserPreferencesRepository.getSavedBudgetOrNull())

        UserPreferencesRepository.savePreferences(setOf("Mobiles"), 0)
        assertNull(UserPreferencesRepository.getSavedBudgetOrNull())
    }

    @Test
    fun malformedSavedValues_doNotCrashAndFilterInvalidCategories() {
        fakePrefs.edit()
            .putBoolean(UserPreferencesRepository.KEY_HAS_SAVED, true)
            .putString(UserPreferencesRepository.KEY_CATEGORIES, "Audio, UnknownCat, , Mobiles")
            .putString(UserPreferencesRepository.KEY_MAX_BUDGET, "not_an_int")
            .commit()

        val data = UserPreferencesRepository.getPreferences()
        assertFalse(data.hasSavedPreferences)
        assertNull(data.maxBudget)

        // Valid int budget with invalid category string filters unknown categories safely
        fakePrefs.edit()
            .putBoolean(UserPreferencesRepository.KEY_HAS_SAVED, true)
            .putString(UserPreferencesRepository.KEY_CATEGORIES, "Audio, UnknownCat, Mobiles")
            .putInt(UserPreferencesRepository.KEY_MAX_BUDGET, -50)
            .commit()
        val partial = UserPreferencesRepository.getPreferences()
        assertEquals(setOf("Audio", "Mobiles"), partial.selectedCategories)
        assertNull(partial.maxBudget)
    }
}
