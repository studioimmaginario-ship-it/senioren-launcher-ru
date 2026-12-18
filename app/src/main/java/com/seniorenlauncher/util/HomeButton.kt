package com.seniorenlauncher.util

import android.content.Intent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * The Home button while the launcher is the Home app: Android sends MainActivity the HOME intent again. Like
 * other launchers, that goes back to the home screen and its first page (not away from SOS or a ringing call,
 * see [Tidy.KEEP_ROUTES]).
 */
object HomeButton {
    private val _navigate = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    /** For AppNavigation: back to the home route. */
    val navigate: SharedFlow<Unit> = _navigate

    private val _firstPage = MutableStateFlow(false)
    /** For the home grid: show page 1. Stays set until the home screen did it (it may not be composed yet). */
    val firstPage: StateFlow<Boolean> = _firstPage

    fun pressed() {
        _firstPage.value = true
        _navigate.tryEmit(Unit)
    }

    fun firstPageShown() { _firstPage.value = false }

    /** The intent of a Home button press, not one of the app's own navigation intents (those carry NAVIGATE_TO). */
    fun isHomePress(intent: Intent): Boolean =
        intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME) &&
            intent.getStringExtra("NAVIGATE_TO") == null
}
