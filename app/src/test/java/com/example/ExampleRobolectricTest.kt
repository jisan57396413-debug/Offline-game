package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameCatalog
import com.example.data.GameId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Offline Arena", appName)
    }

    @Test
    fun `game catalog includes all seven offline games`() {
        assertEquals(7, GameCatalog.games.size)
        assertTrue(GameCatalog.games.any { it.id == GameId.DROP_ZONE_ROYALE })
        assertTrue(GameCatalog.games.any { it.id == GameId.SNIPER_STRIKE })
        assertTrue(GameCatalog.games.any { it.id == GameId.TURBO_DRIFT })
    }
}
