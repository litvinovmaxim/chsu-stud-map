package ru.chsu.studentmap.data.repository

import ru.chsu.studentmap.data.local.LocalCacheStore
import ru.chsu.studentmap.data.remote.StudMapApi
import ru.chsu.studentmap.data.remote.dto.EventDto
import ru.chsu.studentmap.data.remote.dto.OsmPlaceDto
import ru.chsu.studentmap.data.remote.dto.PlaceCreateDto
import ru.chsu.studentmap.data.remote.dto.PlaceResponseDto

class FavoriteRepository(
    private val api: StudMapApi,
    private val cacheStore: LocalCacheStore? = null
) {

    // Загружаем список избранных мест с сервера или из кеша
    suspend fun getPlaces(): List<PlaceResponseDto> {
        return try {
            val remote = api.getFavoritePlaces()
            cacheStore?.saveFavoritePlaces(remote)
            remote
        } catch (e: Exception) {
            val cached = cacheStore?.getCachedFavoritePlaces()
            if (!cached.isNullOrEmpty()) {
                cached
            } else {
                throw e
            }
        }
    }

    // Добавляем точку в избранные места
    suspend fun addPlace(place: PlaceCreateDto): PlaceResponseDto {
        val result = api.addFavoritePlace(place)
        runCatching {
            val current = cacheStore?.getCachedFavoritePlaces() ?: emptyList()
            cacheStore?.saveFavoritePlaces(current + result)
        }
        return result
    }

    // Добавляем объект кампуса ЧГУ в избранные места
    suspend fun addPlace(place: OsmPlaceDto): PlaceResponseDto {
        return addPlace(
            PlaceCreateDto(
                name = place.name,
                address = place.address,
                latitude = place.latitude,
                longitude = place.longitude,
                category = place.category,
                osmType = place.osmType,
                osmId = place.osmId
            )
        )
    }

    // Удаляем место из избранного по id
    suspend fun removePlace(placeId: Int) {
        api.removeFavoritePlace(placeId)
        runCatching {
            val current = cacheStore?.getCachedFavoritePlaces() ?: emptyList()
            cacheStore?.saveFavoritePlaces(current.filter { it.id != placeId })
        }
    }

    // Получаем все сохранённые мероприятия пользователя (с поддержкой офлайн-кеша)
    suspend fun getFavoriteEvents(): List<EventDto> {
        return try {
            val remote = api.getFavoriteEvents()
            cacheStore?.saveFavoriteEvents(remote)
            remote
        } catch (e: Exception) {
            val cached = cacheStore?.getCachedFavoriteEvents()
            if (!cached.isNullOrEmpty()) {
                cached
            } else {
                throw e
            }
        }
    }

    // Достаем только айдишники сохранённых мероприятий (чтобы подсветить звёздочки)
    suspend fun getEventIds(): Set<Int> {
        return runCatching {
            getFavoriteEvents().map { it.id }.toSet()
        }.getOrDefault(emptySet())
    }

    suspend fun getEventIds(userId: Int): Set<Int> = getEventIds()

    // Добавляем мероприятие в избранное
    suspend fun addEvent(eventId: Int) {
        api.addFavoriteEvent(eventId)
    }

    suspend fun addEvent(userId: Int, eventId: Int) = addEvent(eventId)

    // Удаляем мероприятие из избранного
    suspend fun removeEvent(eventId: Int) {
        api.removeFavoriteEvent(eventId)
        runCatching {
            val current = cacheStore?.getCachedFavoriteEvents() ?: emptyList()
            cacheStore?.saveFavoriteEvents(current.filter { it.id != eventId })
        }
    }

    suspend fun removeEvent(userId: Int, eventId: Int) = removeEvent(eventId)
}
