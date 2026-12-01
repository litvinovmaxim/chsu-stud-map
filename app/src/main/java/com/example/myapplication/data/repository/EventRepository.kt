package ru.chsu.studentmap.data.repository

import ru.chsu.studentmap.data.local.LocalCacheStore
import ru.chsu.studentmap.data.remote.StudMapApi
import ru.chsu.studentmap.data.remote.dto.EventDto

class EventRepository(
    private val api: StudMapApi,
    private val cacheStore: LocalCacheStore? = null
) {

    /*
     * Получение мероприятий с бэкенда (GET /events/).
     * При успешном ответе сохраняет в локальный кеш.
     * При отсутствии интернета отдаёт кешированные данные.
     */
    suspend fun getEvents(): List<EventDto> {
        return try {
            val remote = api.getEvents()
            if (remote.isNotEmpty()) {
                cacheStore?.saveEvents(remote)
            }
            remote
        } catch (e: Exception) {
            val cached = cacheStore?.getCachedEvents()
            if (!cached.isNullOrEmpty()) {
                cached
            } else {
                throw e
            }
        }
    }

    suspend fun searchEvents(search: String? = null, status: String? = null): List<EventDto> {
        return try {
            val remote = api.searchEvents(search, status)
            if (remote.isNotEmpty() && search.isNullOrBlank() && status.isNullOrBlank()) {
                cacheStore?.saveEvents(remote)
            }
            remote
        } catch (e: Exception) {
            val cached = cacheStore?.getCachedEvents() ?: throw e
            cached.filter { event ->
                val matchesSearch = search.isNullOrBlank() ||
                    event.title.contains(search, ignoreCase = true) ||
                    event.description.orEmpty().contains(search, ignoreCase = true)
                val matchesStatus = status.isNullOrBlank() ||
                    event.status.equals(status, ignoreCase = true)
                matchesSearch && matchesStatus
            }
        }
    }

    suspend fun getEventById(eventId: Int): EventDto {
        return try {
            api.getEventById(eventId)
        } catch (e: Exception) {
            val cached = cacheStore?.getCachedEvents()?.find { it.id == eventId }
            cached ?: throw e
        }
    }
}
