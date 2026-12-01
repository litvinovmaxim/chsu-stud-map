package ru.chsu.studentmap.ui.buildings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.chsu.studentmap.StudentMapApplication
import ru.chsu.studentmap.data.remote.dto.OsmPlaceDto
import ru.chsu.studentmap.data.remote.dto.PlaceResponseDto
import ru.chsu.studentmap.data.remote.toUserMessage

// Категории объектов кампуса (кафе убрали, так как это не учебные корпуса)
enum class CampusCategory(val title: String, val apiValue: String) {
    BUILDINGS("Корпуса", "buildings"),
    DORMS("Общежития", "dormitories"),
    SPORTS("ФОК", "sports")
}

data class BuildingsUiState(
    val category: CampusCategory = CampusCategory.BUILDINGS,
    val query: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val places: List<OsmPlaceDto> = emptyList(),
    val selected: OsmPlaceDto? = null,
    val favoritePlaces: List<PlaceResponseDto> = emptyList()
) {
    val filtered: List<OsmPlaceDto>
        get() {
            if (isLoading) return emptyList()
            val categoryFiltered = places.filter { it.category.equals(category.apiValue, ignoreCase = true) }
            val q = query.trim()
            if (q.isEmpty()) return categoryFiltered
            return categoryFiltered.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.address.orEmpty().contains(q, ignoreCase = true)
            }
        }

    fun isFavorite(place: OsmPlaceDto): Boolean {
        return favoritePlaces.any { fav -> isPlaceMatching(place, fav) }
    }
}

fun isPlaceMatching(place: OsmPlaceDto, fav: PlaceResponseDto): Boolean {
    if (place.osmId != null && place.osmType != null && fav.osmId != null && fav.osmType != null) {
        return place.osmId == fav.osmId && place.osmType.equals(fav.osmType, ignoreCase = true)
    }
    return place.name.equals(fav.name, ignoreCase = true) &&
        Math.abs(place.latitude - fav.latitude) < 0.0001 &&
        Math.abs(place.longitude - fav.longitude) < 0.0001
}

class BuildingsViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as StudentMapApplication).container

    private val _ui = MutableStateFlow(BuildingsUiState())
    val ui: StateFlow<BuildingsUiState> = _ui.asStateFlow()

    init {
        // Список корпусов — с бэка (OSM), не путать с точками на карте
        load()
        viewModelScope.launch {
            container.sessionStore.session.collect { session ->
                if (session.isLoggedIn) {
                    refreshFavorites()
                } else {
                    _ui.update { it.copy(favoritePlaces = emptyList()) }
                }
            }
        }
    }

    fun onQueryChange(value: String) {
        _ui.update { it.copy(query = value) }
    }

    fun onCategorySelected(category: CampusCategory) {
        if (category == _ui.value.category) return
        _ui.update { it.copy(category = category, selected = null, places = emptyList(), isLoading = true, error = null) }
        load()
    }

    fun select(place: OsmPlaceDto?) {
        _ui.update { it.copy(selected = place) }
    }

    fun load() {
        val targetCategory = _ui.value.category
        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true, error = null) }
            try {
                val places = container.placeRepository.getCampusPlaces(targetCategory.apiValue)
                _ui.update { current ->
                    if (current.category == targetCategory) {
                        current.copy(isLoading = false, places = places)
                    } else {
                        current
                    }
                }
            } catch (e: Exception) {
                _ui.update { current ->
                    if (current.category == targetCategory) {
                        current.copy(isLoading = false, error = e.toUserMessage(), places = emptyList())
                    } else {
                        current
                    }
                }
            }
        }
    }

    fun refreshFavorites() {
        viewModelScope.launch {
            try {
                val session = container.sessionStore.session.first()
                if (session.isLoggedIn) {
                    val favs = container.favoriteRepository.getPlaces()
                    _ui.update { it.copy(favoritePlaces = favs) }
                }
            } catch (_: Exception) {
                // Игнорируем сетевые сбои фонового обновления
            }
        }
    }

    fun toggleFavorite(place: OsmPlaceDto, onDone: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val session = container.sessionStore.session.first()
                if (!session.isLoggedIn) {
                    onDone("Войдите в аккаунт")
                    return@launch
                }

                val existingFav = _ui.value.favoritePlaces.firstOrNull { fav ->
                    isPlaceMatching(place, fav)
                }

                if (existingFav != null) {
                    container.favoriteRepository.removePlace(existingFav.id)
                    _ui.update { state ->
                        state.copy(favoritePlaces = state.favoritePlaces.filter { it.id != existingFav.id })
                    }
                    onDone("Удалено из избранного")
                } else {
                    val added = container.favoriteRepository.addPlace(place)
                    _ui.update { state ->
                        state.copy(favoritePlaces = state.favoritePlaces + added)
                    }
                    onDone("Добавлено в избранное")
                }
            } catch (e: Exception) {
                onDone(e.toUserMessage())
            }
        }
    }

    fun addToFavorites(place: OsmPlaceDto, onDone: (String) -> Unit) {
        toggleFavorite(place, onDone)
    }
}
