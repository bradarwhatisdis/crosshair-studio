package com.example.data.database

import androidx.room.TypeConverter
import com.example.data.model.CrosshairConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    private val adapter = moshi.adapter(CrosshairConfig::class.java)

    @TypeConverter
    fun fromJson(json: String): CrosshairConfig? {
        return try {
            adapter.fromJson(json)
        } catch (e: Exception) {
            null
        }
    }

    @TypeConverter
    fun toJson(config: CrosshairConfig): String {
        return adapter.toJson(config)
    }
}
