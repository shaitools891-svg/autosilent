package com.matherror.autosilent.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import com.google.gson.reflect.TypeToken
import com.matherror.autosilent.model.PrayerPeriod
import java.lang.reflect.Type
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class PrayerPeriodRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("prayer_periods", Context.MODE_PRIVATE)
    private val gson = GsonBuilder()
        .registerTypeAdapter(LocalTime::class.java, LocalTimeAdapter())
        .create()

    class LocalTimeAdapter : JsonSerializer<LocalTime>, JsonDeserializer<LocalTime> {
        private val formatter = DateTimeFormatter.ofPattern("HH:mm")

        override fun serialize(src: LocalTime, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
            return JsonPrimitive(src.format(formatter))
        }

        override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): LocalTime {
            return LocalTime.parse(json.asString, formatter)
        }
    }

    fun savePrayerPeriods(periods: List<PrayerPeriod>) {
        val json = gson.toJson(periods)
        val success = prefs.edit().putString("periods", json).commit() // Use commit() for synchronous save
        android.util.Log.d("PrayerPeriodRepository", "Saved ${periods.size} prayer periods, success: $success")
        android.util.Log.d("PrayerPeriodRepository", "JSON: $json")
    }

    fun loadPrayerPeriods(): List<PrayerPeriod> {
        val json = prefs.getString("periods", null)
        android.util.Log.d("PrayerPeriodRepository", "Loading prayer periods, JSON exists: ${json != null}")
        if (json != null) {
            android.util.Log.d("PrayerPeriodRepository", "JSON: $json")
        }

        return if (json != null) {
            try {
                val type = object : TypeToken<List<PrayerPeriod>>() {}.type
                val loadedPeriods = gson.fromJson<List<PrayerPeriod>>(json, type)
                android.util.Log.d("PrayerPeriodRepository", "Loaded ${loadedPeriods.size} prayer periods")
                loadedPeriods
            } catch (e: Exception) {
                android.util.Log.e("PrayerPeriodRepository", "Error loading prayer periods", e)
                getDefaultPrayerPeriods()
            }
        } else {
            android.util.Log.d("PrayerPeriodRepository", "Using default prayer periods")
            getDefaultPrayerPeriods()
        }
    }

    private fun getDefaultPrayerPeriods(): List<PrayerPeriod> {
        return listOf(
            PrayerPeriod(1, "Fajr", LocalTime.of(5, 0), LocalTime.of(6, 0), true),
            PrayerPeriod(2, "Dhuhr", LocalTime.of(12, 0), LocalTime.of(15, 0), true),
            PrayerPeriod(3, "Asr", LocalTime.of(15, 0), LocalTime.of(18, 0), true),
            PrayerPeriod(4, "Maghrib", LocalTime.of(18, 0), LocalTime.of(19, 30), true),
            PrayerPeriod(5, "Isha", LocalTime.of(20, 0), LocalTime.of(21, 30), true)
        )
    }
}