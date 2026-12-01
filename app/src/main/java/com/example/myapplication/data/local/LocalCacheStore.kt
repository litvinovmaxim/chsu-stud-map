package ru.chsu.studentmap.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ru.chsu.studentmap.data.remote.dto.BuildingResponseDto
import ru.chsu.studentmap.data.remote.dto.EventDto
import ru.chsu.studentmap.data.remote.dto.PlaceResponseDto
import java.io.File

/**
 * Локальное файловое хранилище для кеширования данных бэкенда (события, корпуса, избранное).
 * Позволяет приложению полноценно работать в офлайн-режиме без подключения к Интернету.
 */
class LocalCacheStore(private val context: Context) {

    private val gson = Gson()

    private fun getFile(filename: String): File = File(context.filesDir, filename)

    // ==========================================
    // Кеширование мероприятий
    // ==========================================

    fun saveEvents(events: List<EventDto>) {
        runCatching {
            getFile("cached_events.json").writeText(gson.toJson(events))
        }
    }

    fun getCachedEvents(): List<EventDto>? {
        return runCatching {
            val file = getFile("cached_events.json")
            if (!file.exists()) return null
            val type = object : TypeToken<List<EventDto>>() {}.type
            gson.fromJson<List<EventDto>>(file.readText(), type)
        }.getOrNull()
    }

    // ==========================================
    // Кеширование корпусов ЧГУ
    // ==========================================

    fun saveBuildings(buildings: List<BuildingResponseDto>) {
        runCatching {
            getFile("cached_buildings.json").writeText(gson.toJson(buildings))
        }
    }

    fun getCachedBuildings(): List<BuildingResponseDto>? {
        return runCatching {
            val file = getFile("cached_buildings.json")
            if (!file.exists()) return null
            val type = object : TypeToken<List<BuildingResponseDto>>() {}.type
            gson.fromJson<List<BuildingResponseDto>>(file.readText(), type)
        }.getOrNull()
    }

    // ==========================================
    // Кеширование избранных мест
    // ==========================================

    fun saveFavoritePlaces(places: List<PlaceResponseDto>) {
        runCatching {
            getFile("cached_fav_places.json").writeText(gson.toJson(places))
        }
    }

    fun getCachedFavoritePlaces(): List<PlaceResponseDto>? {
        return runCatching {
            val file = getFile("cached_fav_places.json")
            if (!file.exists()) return null
            val type = object : TypeToken<List<PlaceResponseDto>>() {}.type
            gson.fromJson<List<PlaceResponseDto>>(file.readText(), type)
        }.getOrNull()
    }

    // ==========================================
    // Кеширование избранных мероприятий
    // ==========================================

    fun saveFavoriteEvents(events: List<EventDto>) {
        runCatching {
            getFile("cached_fav_events.json").writeText(gson.toJson(events))
        }
    }

    fun getCachedFavoriteEvents(): List<EventDto>? {
        return runCatching {
            val file = getFile("cached_fav_events.json")
            if (!file.exists()) return null
            val type = object : TypeToken<List<EventDto>>() {}.type
            gson.fromJson<List<EventDto>>(file.readText(), type)
        }.getOrNull()
    }
}
