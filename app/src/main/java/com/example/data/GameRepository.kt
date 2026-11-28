package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(
    private val dao: GameArenaDao,
    private val preferencesRepository: PreferencesRepository
) {
    val allMatches: Flow<List<MatchRecord>> = dao.getAllMatches()

    val favoriteGameIds: Flow<Set<GameId>> = dao.getAllFavorites().map { list ->
        list.map { GameId.fromKey(it.gameId) }.toSet()
    }

    val userPreferences: Flow<UserPreferences> = preferencesRepository.preferences

    suspend fun recordMatch(
        gameId: GameId,
        score: Int,
        eliminations: Int,
        won: Boolean,
        durationSeconds: Int
    ) {
        dao.insertMatch(
            MatchRecord(
                gameId = gameId.routeKey,
                score = score,
                eliminations = eliminations,
                won = won,
                durationSeconds = durationSeconds
            )
        )
    }

    suspend fun toggleFavorite(gameId: GameId, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.removeFavorite(gameId.routeKey)
        } else {
            dao.addFavorite(FavoriteGame(gameId.routeKey))
        }
    }

    suspend fun clearHistory() {
        dao.clearAllMatches()
    }

    suspend fun setLanguage(isBengali: Boolean) {
        preferencesRepository.setLanguage(isBengali)
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        preferencesRepository.setHapticsEnabled(enabled)
    }

    suspend fun setCallsign(callsign: String) {
        preferencesRepository.setCallsign(callsign)
    }
}
