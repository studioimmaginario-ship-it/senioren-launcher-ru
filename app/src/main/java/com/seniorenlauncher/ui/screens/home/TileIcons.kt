package com.seniorenlauncher.ui.screens.home

import com.seniorenlauncher.R

/**
 * Home tile icons: Material Symbols Rounded (filled, weight 500, Apache License 2.0), as vector drawables
 * in res/drawable/ic_tile_*.xml. They look the same on every phone, unlike emoji. The emoji in ALL_APPS
 * stays as a fallback for a tile without an icon here.
 */
object TileIcons {
    fun forTile(id: String): Int? = when (id) {
        "phone" -> R.drawable.ic_tile_phone
        "sms" -> R.drawable.ic_tile_sms
        "camera" -> R.drawable.ic_tile_camera
        "photos" -> R.drawable.ic_tile_photos
        "alarm" -> R.drawable.ic_tile_alarm
        "calendar" -> R.drawable.ic_tile_calendar
        "meds" -> R.drawable.ic_tile_meds
        "weather" -> R.drawable.ic_tile_weather
        "flashlight" -> R.drawable.ic_tile_flashlight
        "magnifier" -> R.drawable.ic_tile_magnifier
        "notes" -> R.drawable.ic_tile_notes
        "radio" -> R.drawable.ic_tile_radio
        "wifi" -> R.drawable.ic_tile_wifi
        "bluetooth" -> R.drawable.ic_tile_bluetooth
        "steps" -> R.drawable.ic_tile_steps
        "emergency" -> R.drawable.ic_tile_emergency
        "sos" -> R.drawable.ic_tile_sos
        "remote_support" -> R.drawable.ic_tile_remote_support
        "all_apps" -> R.drawable.ic_tile_all_apps
        "settings" -> R.drawable.ic_tile_settings
        else -> null
    }

    /** Weather tile icon from the OpenWeather icon code in the URL (01d, 02n, 10d…), like getHomeWeatherEmoji. */
    fun forWeather(iconUrl: String): Int = when {
        iconUrl.contains("01d") -> R.drawable.ic_tile_weather_sunny
        iconUrl.contains("01n") -> R.drawable.ic_tile_weather_night
        iconUrl.contains("02d") -> R.drawable.ic_tile_weather
        iconUrl.contains("02n") -> R.drawable.ic_tile_weather_night_cloud
        iconUrl.contains("03") || iconUrl.contains("04") -> R.drawable.ic_tile_weather_cloud
        iconUrl.contains("09") || iconUrl.contains("10") -> R.drawable.ic_tile_weather_rain
        iconUrl.contains("11") -> R.drawable.ic_tile_weather_storm
        iconUrl.contains("13") -> R.drawable.ic_tile_weather_snow
        iconUrl.contains("50") -> R.drawable.ic_tile_weather_fog
        else -> R.drawable.ic_tile_weather_cloud
    }
}
