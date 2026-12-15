package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "katihar_food_prefs")

data class SessionState(
    val selectedLocality: String = "All Katihar",
    val loggedInRestaurantId: Long? = null,
    val loggedInAdminEmail: String? = null,
    val lastCustomerName: String = "",
    val lastCustomerPhone: String = "",
    val lastCustomerAddress: String = "",
    val hostedApkUrl: String = ""
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val SELECTED_LOCALITY = stringPreferencesKey("selected_locality")
        val RESTAURANT_ID = longPreferencesKey("logged_in_restaurant_id")
        val ADMIN_EMAIL = stringPreferencesKey("logged_in_admin_email")
        val LAST_CUST_NAME = stringPreferencesKey("last_customer_name")
        val LAST_CUST_PHONE = stringPreferencesKey("last_customer_phone")
        val LAST_CUST_ADDRESS = stringPreferencesKey("last_customer_address")
        val HAS_ADMIN_LOGGED_IN = booleanPreferencesKey("has_admin_logged_in")
        val HOSTED_APK_URL = stringPreferencesKey("hosted_apk_url")
    }

    val sessionFlow: Flow<SessionState> = context.dataStore.data.map { prefs ->
        val restId = prefs[Keys.RESTAURANT_ID] ?: -1L
        val adminEmail = prefs[Keys.ADMIN_EMAIL]
        val adminLoggedIn = prefs[Keys.HAS_ADMIN_LOGGED_IN] ?: false
        SessionState(
            selectedLocality = prefs[Keys.SELECTED_LOCALITY] ?: "All Katihar",
            loggedInRestaurantId = if (restId > 0L) restId else null,
            loggedInAdminEmail = if (adminLoggedIn && !adminEmail.isNullOrBlank()) adminEmail else null,
            lastCustomerName = prefs[Keys.LAST_CUST_NAME] ?: "",
            lastCustomerPhone = prefs[Keys.LAST_CUST_PHONE] ?: "",
            lastCustomerAddress = prefs[Keys.LAST_CUST_ADDRESS] ?: "",
            hostedApkUrl = prefs[Keys.HOSTED_APK_URL] ?: ""
        )
    }

    suspend fun setHostedApkUrl(url: String) {
        context.dataStore.edit { it[Keys.HOSTED_APK_URL] = url.trim() }
    }

    suspend fun setSelectedLocality(locality: String) {
        context.dataStore.edit { it[Keys.SELECTED_LOCALITY] = locality }
    }

    suspend fun saveRestaurantSession(restaurantId: Long) {
        context.dataStore.edit { it[Keys.RESTAURANT_ID] = restaurantId }
    }

    suspend fun clearRestaurantSession() {
        context.dataStore.edit { it.remove(Keys.RESTAURANT_ID) }
    }

    suspend fun saveAdminSession(email: String) {
        context.dataStore.edit {
            it[Keys.ADMIN_EMAIL] = email
            it[Keys.HAS_ADMIN_LOGGED_IN] = true
        }
    }

    suspend fun clearAdminSession() {
        context.dataStore.edit {
            it.remove(Keys.ADMIN_EMAIL)
            it[Keys.HAS_ADMIN_LOGGED_IN] = false
        }
    }

    suspend fun saveLastCustomerDetails(name: String, phone: String, address: String, locality: String) {
        context.dataStore.edit {
            it[Keys.LAST_CUST_NAME] = name
            it[Keys.LAST_CUST_PHONE] = phone
            it[Keys.LAST_CUST_ADDRESS] = address
            if (locality.isNotBlank()) it[Keys.SELECTED_LOCALITY] = locality
        }
    }

    suspend fun clearLastCustomerDetails() {
        context.dataStore.edit {
            it.remove(Keys.LAST_CUST_NAME)
            it.remove(Keys.LAST_CUST_PHONE)
            it.remove(Keys.LAST_CUST_ADDRESS)
        }
    }

    suspend fun clearAllSessions() {
        context.dataStore.edit {
            it.remove(Keys.RESTAURANT_ID)
            it.remove(Keys.ADMIN_EMAIL)
            it[Keys.HAS_ADMIN_LOGGED_IN] = false
            it.remove(Keys.LAST_CUST_NAME)
            it.remove(Keys.LAST_CUST_PHONE)
            it.remove(Keys.LAST_CUST_ADDRESS)
        }
    }
}
