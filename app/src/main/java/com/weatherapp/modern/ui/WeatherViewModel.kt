package com.weatherapp.modern.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.weatherapp.modern.data.Forecast
import com.weatherapp.modern.data.Place
import com.weatherapp.modern.data.WeatherApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WeatherUiState(
    val place: Place? = null,
    val forecast: Forecast? = null,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: String? = null,
    val updatedAt: String = "",
    val searchOpen: Boolean = false,
    val query: String = "",
    val searchLoading: Boolean = false,
    val results: List<Place> = emptyList()
)

class WeatherViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("weather_prefs", 0)
    private var searchJob: Job? = null

    var state by mutableStateOf(WeatherUiState())
        private set

    private val defaultPlace = Place("Minsk", "Bielorrusia", "", 53.9006, 27.5590)

    init {
        load(readSavedPlace() ?: defaultPlace)
    }

    fun refresh() {
        val place = state.place ?: return
        state = state.copy(refreshing = true, error = null)
        load(place)
    }

    private fun load(place: Place) {
        state = state.copy(place = place, loading = state.forecast == null, error = null)
        viewModelScope.launch {
            try {
                val forecast = withContext(Dispatchers.IO) {
                    WeatherApi.forecast(place.lat, place.lon)
                }
                state = state.copy(
                    forecast = forecast,
                    loading = false,
                    refreshing = false,
                    updatedAt = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                    error = null
                )
            } catch (e: Exception) {
                state = state.copy(
                    loading = false,
                    refreshing = false,
                    error = "No se pudo cargar el clima. Revisa tu conexión."
                )
            }
        }
    }

    fun openSearch() {
        state = state.copy(searchOpen = true, error = null)
    }

    fun closeSearch() {
        searchJob?.cancel()
        state = state.copy(searchOpen = false, query = "", results = emptyList(), searchLoading = false)
    }

    fun onQueryChange(query: String) {
        state = state.copy(query = query)
        searchJob?.cancel()
        if (query.trim().length < 2) {
            state = state.copy(results = emptyList(), searchLoading = false)
            return
        }
        searchJob = viewModelScope.launch {
            delay(350)
            state = state.copy(searchLoading = true)
            try {
                val results = withContext(Dispatchers.IO) { WeatherApi.searchPlaces(query.trim()) }
                state = state.copy(results = results, searchLoading = false)
            } catch (e: Exception) {
                state = state.copy(results = emptyList(), searchLoading = false)
            }
        }
    }

    fun selectPlace(place: Place) {
        savePlace(place)
        state = state.copy(searchOpen = false, query = "", results = emptyList())
        load(place)
    }

    private fun readSavedPlace(): Place? {
        val name = prefs.getString("name", null) ?: return null
        return Place(
            name = name,
            country = prefs.getString("country", "") ?: "",
            admin = prefs.getString("admin", "") ?: "",
            lat = prefs.getString("lat", "0")?.toDoubleOrNull() ?: return null,
            lon = prefs.getString("lon", "0")?.toDoubleOrNull() ?: return null
        )
    }

    private fun savePlace(place: Place) {
        prefs.edit()
            .putString("name", place.name)
            .putString("country", place.country)
            .putString("admin", place.admin)
            .putString("lat", place.lat.toString())
            .putString("lon", place.lon.toString())
            .apply()
    }
}
