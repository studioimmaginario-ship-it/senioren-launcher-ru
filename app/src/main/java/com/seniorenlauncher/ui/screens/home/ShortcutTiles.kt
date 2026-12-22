package com.seniorenlauncher.ui.screens.home

import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.graphics.drawable.Drawable
import android.os.Process

/**
 * Home tiles for shortcuts that other apps pin to the home screen: above all PWAs that Chrome adds with
 * "Add to Home screen" (when it does not make a real app of them), but also e.g. one WhatsApp chat.
 * Stored like the contact tiles: the id ("shortcut_…") sits in visibleApps / appOrder and
 * appMappings[id] holds label, package and shortcut id. Only the default launcher may read and open
 * pinned shortcuts, which is fine: we are the home screen.
 */
object ShortcutTiles {
    const val PREFIX = "shortcut_"
    private const val SEP = "\u001F"

    data class Entry(val label: String, val pkg: String, val shortcutId: String)

    fun encode(e: Entry): String = listOf(e.label, e.pkg, e.shortcutId).joinToString(SEP)

    fun decode(value: String?): Entry? {
        val p = value?.split(SEP) ?: return null
        if (p.size < 3 || p[1].isBlank() || p[2].isBlank()) return null
        return Entry(p[0], p[1], p[2])
    }

    fun isShortcutTile(id: String) = id.startsWith(PREFIX)

    fun newId() = "$PREFIX${System.currentTimeMillis()}"

    private fun launcherApps(context: Context) = context.getSystemService(LauncherApps::class.java)

    private fun find(context: Context, e: Entry): ShortcutInfo? = try {
        val q = LauncherApps.ShortcutQuery()
            .setPackage(e.pkg)
            .setShortcutIds(listOf(e.shortcutId))
            .setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST
            )
        launcherApps(context)?.getShortcuts(q, Process.myUserHandle())?.firstOrNull()
    } catch (ex: Exception) { null } // SecurityException while we are not the default home screen

    fun loadIcon(context: Context, e: Entry): Drawable? = try {
        find(context, e)?.let { launcherApps(context)?.getShortcutIconDrawable(it, context.resources.displayMetrics.densityDpi) }
    } catch (ex: Exception) { null }

    /** Opens the shortcut; false if that is not possible (app removed, shortcut gone, not the home screen). */
    fun launch(context: Context, e: Entry): Boolean = try {
        launcherApps(context)?.startShortcut(e.pkg, e.shortcutId, null, null, Process.myUserHandle())
        true
    } catch (ex: Exception) { false }
}
