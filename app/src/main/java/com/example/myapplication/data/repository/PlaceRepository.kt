package ru.chsu.studentmap.data.repository

import ru.chsu.studentmap.PlaceCategory
import ru.chsu.studentmap.data.local.LocalCacheStore
import ru.chsu.studentmap.data.remote.StudMapApi
import ru.chsu.studentmap.data.remote.dto.OsmPlaceDto
import ru.chsu.studentmap.sampleMapPoints

/**
 * Репозиторий корпусов и объектов кампуса ЧГУ.
 * Получает актуальный список с эндпоинта /buildings/buildings/,
 * сохраняет в локальный кеш и поддерживает офлайн-режим при отсутствии интернета.
 */
class PlaceRepository(
    private val api: StudMapApi,
    private val cacheStore: LocalCacheStore? = null
) {

    companion object {
        const val CAMPUS_LAT = 59.1245
        const val CAMPUS_LON = 37.9275
        const val DEFAULT_RADIUS_M = 4000
    }

    suspend fun getCampusPlaces(category: String, radius: Int = DEFAULT_RADIUS_M): List<OsmPlaceDto> {
        val allBuildings = try {
            val remote = api.getBuildings()
            if (remote.isNotEmpty()) {
                cacheStore?.saveBuildings(remote)
            }
            remote
        } catch (e: Exception) {
            val cached = cacheStore?.getCachedBuildings()
            if (!cached.isNullOrEmpty()) {
                cached
            } else {
                emptyList()
            }
        }

        // Преобразуем здания с бэкенда в модели кампуса с учётом категории
        val mappedPlaces = allBuildings.map { b ->
            val isSports = b.name.contains("Спортивный", ignoreCase = true) ||
                b.name.contains("ФОК", ignoreCase = true)
            val isDorm = b.name.contains("Общежитие", ignoreCase = true)
            val placeCategory = when {
                isSports -> "sports"
                isDorm -> "dormitories"
                else -> "buildings"
            }
            // Корпус 2 на Победы, 12: координаты (59.133371, 37.902455)
            val (lat, lon) = if (b.name.contains("корпус № 2", ignoreCase = true) || b.address?.contains("Победы", ignoreCase = true) == true) {
                59.133371 to 37.902455
            } else {
                (b.latitude ?: CAMPUS_LAT) to (b.longitude ?: CAMPUS_LON)
            }
            OsmPlaceDto(
                name = b.name,
                address = b.address,
                latitude = lat,
                longitude = lon,
                category = placeCategory,
                description = b.description,
                osmType = "building",
                osmId = b.id.toLong()
            )
        }

        // Если запрошены общежития, а в бэкенде их пока нет — дополняем локальными данными общежитий
        return if (category == "dormitories") {
            val dormsFromBackend = mappedPlaces.filter { it.category == "dormitories" }
            if (dormsFromBackend.isNotEmpty()) {
                dormsFromBackend
            } else {
                sampleMapPoints.filter { it.category == PlaceCategory.DORMITORIES }.map {
                    val desc = if (it.address?.contains("Горького") == true) {
                        "Студенческое общежитие № 1 ЧГУ (секционного типа)"
                    } else {
                        "Студенческое общежитие № 2 ЧГУ (коридорного типа)"
                    }
                    OsmPlaceDto(
                        name = it.title,
                        address = it.address,
                        latitude = it.latitude,
                        longitude = it.longitude,
                        category = "dormitories",
                        description = desc,
                        osmType = "dormitory",
                        osmId = it.id.toLongOrNull() ?: 100L
                    )
                }
            }
        } else {
            val filtered = mappedPlaces.filter { it.category.equals(category, ignoreCase = true) }
            if (filtered.isNotEmpty()) {
                filtered
            } else {
                // Если с бэкенда пока ничего не пришло и в кеше пусто, используем офлайн-точки
                val targetCategory = if (category == "sports") PlaceCategory.BUILDINGS else PlaceCategory.BUILDINGS
                sampleMapPoints.filter { it.category == targetCategory }.map {
                    OsmPlaceDto(
                        name = it.title,
                        address = it.address,
                        latitude = it.latitude,
                        longitude = it.longitude,
                        category = category,
                        description = "Корпус ЧГУ",
                        osmType = "campus",
                        osmId = it.id.toLongOrNull() ?: 200L
                    )
                }
            }
        }
    }
}
