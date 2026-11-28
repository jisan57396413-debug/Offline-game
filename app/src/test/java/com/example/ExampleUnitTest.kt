package com.example

import com.example.data.GameCatalog
import com.example.data.GameId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun gameCatalog_containsAllSevenOfflineGames() {
        assertEquals(7, GameCatalog.games.size)
        assertTrue(GameCatalog.games.any { it.id == GameId.DROP_ZONE_ROYALE })
        assertTrue(GameCatalog.games.any { it.id == GameId.SNIPER_STRIKE })
        assertTrue(GameCatalog.games.any { it.id == GameId.TURBO_DRIFT })
    }
}
