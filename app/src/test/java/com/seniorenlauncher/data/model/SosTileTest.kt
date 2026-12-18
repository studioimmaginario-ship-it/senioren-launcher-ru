package com.seniorenlauncher.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SosTileTest {

    @Test fun withTheBarShownTheTilesAreKeptAsChosen() {
        assertEquals(setOf("phone"), visibleAppsWithSos(setOf("phone"), sosBarVisible = true))
    }

    @Test fun withTheBarHiddenTheSosTileIsPutBack() {
        assertTrue(SOS_TILE_ID in visibleAppsWithSos(setOf("phone"), sosBarVisible = false))
        assertEquals(setOf("phone", SOS_TILE_ID), visibleAppsWithSos(setOf("phone", SOS_TILE_ID), sosBarVisible = false))
    }
}
