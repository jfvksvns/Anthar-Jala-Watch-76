package com.antharjala.watch.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.antharjala.watch.data.model.User
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesManager @Inject constructor(@ApplicationContext context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("anthar_jala_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveUser(user: User) {
        prefs.edit().putString("user", gson.toJson(user)).apply()
    }

    fun getUser(): User? {
        val userJson = prefs.getString("user", null) ?: return null
        return try {
            gson.fromJson(userJson, User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun clearUser() {
        prefs.edit().remove("user").apply()
    }

    fun isUserLoggedIn(): Boolean = getUser() != null

    fun setLastLocation(lat: Double, lng: Double) {
        prefs.edit()
            .putFloat("last_lat", lat.toFloat())
            .putFloat("last_lng", lng.toFloat())
            .apply()
    }

    fun getLastLocation(): Pair<Double, Double>? {
        val lat = prefs.getFloat("last_lat", Float.NaN)
        val lng = prefs.getFloat("last_lng", Float.NaN)
        return if (lat.isNaN() || lng.isNaN()) null else Pair(lat.toDouble(), lng.toDouble())
    }
}
