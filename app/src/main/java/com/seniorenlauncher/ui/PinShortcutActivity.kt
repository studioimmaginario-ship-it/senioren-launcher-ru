package com.seniorenlauncher.ui

import android.app.Activity
import android.content.pm.LauncherApps
import android.os.Bundle
import android.widget.Toast
import com.seniorenlauncher.LauncherApp
import com.seniorenlauncher.R
import com.seniorenlauncher.ui.screens.home.ShortcutTiles
import com.seniorenlauncher.util.i18n
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Android sends "pin this shortcut" here (Chrome: menu > Add to Home screen) because we are the home
 * screen. The person already confirmed in the other app, so we accept and add a tile at the end of Home.
 * Invisible: no screen of its own, just a short message.
 */
class PinShortcutActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val request = try { getSystemService(LauncherApps::class.java)?.getPinItemRequest(intent) } catch (e: Exception) { null }
        val info = request?.shortcutInfo
        if (request == null || info == null || !request.isValid ||
            request.requestType != LauncherApps.PinItemRequest.REQUEST_TYPE_SHORTCUT || !request.accept()
        ) {
            finish()
            return
        }
        val label = (info.shortLabel ?: info.longLabel ?: info.`package`).toString()
        val id = ShortcutTiles.newId()
        val value = ShortcutTiles.encode(ShortcutTiles.Entry(label, info.`package`, info.id))
        val repo = LauncherApp.instance.settingsRepository
        CoroutineScope(Dispatchers.IO).launch {
            val s = repo.settingsFlow.first()
            repo.setAppMappings(s.appMappings + (id to value))
            repo.setVisibleApps(s.visibleApps + id)
        }
        Toast.makeText(this, i18n(R.string.shortcut_added, label), Toast.LENGTH_LONG).show()
        finish()
    }
}
