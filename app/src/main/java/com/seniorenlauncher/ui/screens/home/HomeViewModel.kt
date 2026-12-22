package com.seniorenlauncher.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seniorenlauncher.LauncherApp
import com.seniorenlauncher.data.model.AppSettings
import com.seniorenlauncher.data.model.WeatherData
import com.seniorenlauncher.data.model.ALL_APPS
import com.seniorenlauncher.util.AppLauncher
import kotlinx.coroutines.flow.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.ui.graphics.Color

data class HomeState(
    val settings: AppSettings = AppSettings(),
    val allVisibleApps: List<HomeApp> = emptyList(),
    val weatherData: WeatherData? = null,
    val pendingMedsCount: Int = 0
)

class HomeViewModel : ViewModel() {
    private val repository = LauncherApp.instance.settingsRepository
    private val medicationDao = LauncherApp.instance.database.medicationDao()

    private val _weatherData = MutableStateFlow<WeatherData?>(null)
    
    val state: StateFlow<HomeState> = combine(
        repository.settingsFlow,
        _weatherData,
        medicationDao.getPending()
    ) { settings, weather, pendingMeds ->
        HomeState(
            settings = settings,
            weatherData = weather,
            pendingMedsCount = pendingMeds.size,
            allVisibleApps = calculateVisibleApps(settings, weather)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeState())

    private fun calculateVisibleApps(settings: AppSettings, weatherData: WeatherData?): List<HomeApp> {
        val context = LauncherApp.instance.applicationContext
        
        val mappedApps = settings.appMappings.keys
            .filter { it.startsWith("mapped_") && it in settings.visibleApps }
            .map { id ->
                val pkg = settings.appMappings[id] ?: ""
                val info = AppLauncher.getAppInfo(context, pkg)
                HomeApp(
                    id = id,
                    name = info?.name ?: "App",
                    emoji = null,
                    icon = info?.icon,
                    vectorIcon = null,
                    color = Color(0xFF718096)
                )
            }

        // Only Settings is always there (no toggle for it); Wi-Fi and Bluetooth follow their toggle.
        val visibleStandardApps = ALL_APPS.filter { it.id in settings.visibleApps || it.id == "settings" }.map { 
            HomeApp(
                id = it.id,
                name = it.name,
                emoji = if (it.id == "weather" && weatherData != null) getHomeWeatherEmoji(weatherData.iconUrl) else it.emoji,
                icon = null,
                vectorIcon = null,
                iconRes = if (it.id == "weather" && weatherData != null) TileIcons.forWeather(weatherData.iconUrl) else TileIcons.forTile(it.id),
                color = Color(it.color),
                weatherOverlay = if (it.id == "weather" && weatherData != null) "${weatherData.temp.toInt()}°" else null
            )
        }
        val contactTiles = settings.appMappings.keys
            .filter { ContactTiles.isContactTile(it) && it in settings.visibleApps }
            .mapNotNull { id ->
                val entry = ContactTiles.decode(settings.appMappings[id]) ?: return@mapNotNull null
                val photo = ContactTiles.loadPhoto(context, entry.photoUri)
                HomeApp(
                    id = id,
                    name = entry.name,
                    emoji = if (photo == null) "👤" else null,
                    icon = photo,
                    iconRes = if (photo == null) com.seniorenlauncher.R.drawable.ic_tile_contact else null,
                    vectorIcon = null,
                    color = Color(0xFF38A169)
                )
            }

        val shortcutTiles = settings.appMappings.keys
            .filter { ShortcutTiles.isShortcutTile(it) && it in settings.visibleApps }
            .mapNotNull { id ->
                val entry = ShortcutTiles.decode(settings.appMappings[id]) ?: return@mapNotNull null
                val icon = ShortcutTiles.loadIcon(context, entry)
                HomeApp(
                    id = id,
                    name = entry.label,
                    emoji = if (icon == null) "🌐" else null,
                    icon = icon,
                    iconRes = if (icon == null) com.seniorenlauncher.R.drawable.ic_tile_all_apps else null,
                    vectorIcon = null,
                    color = Color(0xFF2563EB)
                )
            }

        val order = settings.appOrder
        return (visibleStandardApps + mappedApps + contactTiles + shortcutTiles).distinctBy { it.id }
            .sortedBy { app -> order.indexOf(app.id).let { if (it < 0) Int.MAX_VALUE else it } }
    }

    fun setWeatherData(data: WeatherData?) {
        _weatherData.value = data
    }

    private fun getHomeWeatherEmoji(iconUrl: String): String {
        return when {
            iconUrl.contains("01d") -> "☀️"
            iconUrl.contains("01n") -> "🌙"
            iconUrl.contains("02d") || iconUrl.contains("02n") -> "⛅"
            iconUrl.contains("03") || iconUrl.contains("04") -> "☁️"
            iconUrl.contains("09") || iconUrl.contains("10") -> "🌧️"
            iconUrl.contains("11") -> "⛈️"
            iconUrl.contains("13") -> "❄️"
            iconUrl.contains("50") -> "🌫️"
            else -> "☁️"
        }
    }
}
