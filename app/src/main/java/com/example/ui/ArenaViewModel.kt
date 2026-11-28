package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameCatalog
import com.example.data.GameCategory
import com.example.data.GameId
import com.example.data.GameRepository
import com.example.data.MatchRecord
import com.example.data.OfflineArenaDatabase
import com.example.data.OfflineGameInfo
import com.example.data.PreferencesRepository
import com.example.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ArenaUiState(
    val selectedCategory: GameCategory = GameCategory.ALL,
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false,
    val games: List<OfflineGameInfo> = GameCatalog.games,
    val filteredGames: List<OfflineGameInfo> = GameCatalog.games,
    val favoriteIds: Set<GameId> = emptySet(),
    val highScores: Map<GameId, Int> = emptyMap(),
    val winsByGame: Map<GameId, Int> = emptyMap(),
    val totalMatches: Int = 0,
    val totalWins: Int = 0,
    val totalEliminations: Int = 0,
    val recentMatches: List<MatchRecord> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val showOfflineInfoDialog: Boolean = false
)

class ArenaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GameRepository by lazy {
        val db = OfflineArenaDatabase.getInstance(application)
        GameRepository(db.gameArenaDao(), PreferencesRepository(application))
    }

    private val filterState = MutableStateFlow(FilterState())

    private data class FilterState(
        val category: GameCategory = GameCategory.ALL,
        val query: String = "",
        val onlyFavorites: Boolean = false,
        val showInfoDialog: Boolean = false
    )

    val uiState: StateFlow<ArenaUiState> = combine(
        filterState,
        repository.allMatches,
        repository.favoriteGameIds,
        repository.userPreferences
    ) { filter, matches, favorites, prefs ->
        val highScores = mutableMapOf<GameId, Int>()
        val winsMap = mutableMapOf<GameId, Int>()
        var totalWins = 0
        var totalElims = 0

        for (match in matches) {
            val id = GameId.fromKey(match.gameId)
            val currentHigh = highScores[id] ?: 0
            if (match.score > currentHigh) {
                highScores[id] = match.score
            }
            if (match.won) {
                winsMap[id] = (winsMap[id] ?: 0) + 1
                totalWins++
            }
            totalElims += match.eliminations
        }

        val queryLower = filter.query.trim().lowercase()
        val filtered = GameCatalog.games.filter { game ->
            val categoryMatch = filter.category == GameCategory.ALL || game.category == filter.category
            val favMatch = !filter.onlyFavorites || favorites.contains(game.id)
            val textMatch = queryLower.isEmpty() ||
                game.titleEn.lowercase().contains(queryLower) ||
                game.titleBn.contains(queryLower) ||
                game.styleBadgeEn.lowercase().contains(queryLower) ||
                game.styleBadgeBn.contains(queryLower)
            categoryMatch && favMatch && textMatch
        }

        ArenaUiState(
            selectedCategory = filter.category,
            searchQuery = filter.query,
            showOnlyFavorites = filter.onlyFavorites,
            games = GameCatalog.games,
            filteredGames = filtered,
            favoriteIds = favorites,
            highScores = highScores,
            winsByGame = winsMap,
            totalMatches = matches.size,
            totalWins = totalWins,
            totalEliminations = totalElims,
            recentMatches = matches.take(30),
            preferences = prefs,
            showOfflineInfoDialog = filter.showInfoDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ArenaUiState()
    )

    fun selectCategory(category: GameCategory) {
        filterState.update { it.copy(category = category) }
    }

    fun updateSearchQuery(query: String) {
        filterState.update { it.copy(query = query) }
    }

    fun toggleFavoritesFilter() {
        filterState.update { it.copy(onlyFavorites = !it.onlyFavorites) }
    }

    fun setShowOfflineInfoDialog(show: Boolean) {
        filterState.update { it.copy(showInfoDialog = show) }
    }

    fun toggleFavorite(gameId: GameId) {
        val isFav = uiState.value.favoriteIds.contains(gameId)
        viewModelScope.launch {
            repository.toggleFavorite(gameId, isFav)
        }
    }

    fun recordMatch(
        gameId: GameId,
        score: Int,
        eliminations: Int = 0,
        won: Boolean = false,
        durationSeconds: Int = 0
    ) {
        viewModelScope.launch {
            repository.recordMatch(gameId, score, eliminations, won, durationSeconds)
        }
    }

    fun toggleLanguage() {
        val currentBn = uiState.value.preferences.isBengali
        viewModelScope.launch {
            repository.setLanguage(!currentBn)
        }
    }

    fun setLanguage(isBengali: Boolean) {
        viewModelScope.launch {
            repository.setLanguage(isBengali)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHapticsEnabled(enabled)
        }
    }

    fun updateCallsign(callsign: String) {
        viewModelScope.launch {
            repository.setCallsign(callsign)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}
