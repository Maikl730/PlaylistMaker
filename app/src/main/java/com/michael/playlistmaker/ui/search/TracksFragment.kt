package com.michael.playlistmaker.ui.search


import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.michael.playlistmaker.domain.search.api.TrackHistoryInteractor
import com.michael.playlistmaker.domain.search.models.Track
import com.michael.playlistmaker.presentation.search.TracksViewModel
import com.michael.playlistmaker.ui.audioplayer.AudioplayerActivity
import com.michael.playlistmaker.ui.search.models.TracksState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.java.KoinJavaComponent.getKoin


private const val CLICK_DEBOUNCE_DELAY = 1000L

class TracksFragment : Fragment() {

    private val viewModel by viewModel<TracksViewModel>()
    private val trackHistoryInteractor: TrackHistoryInteractor by lazy { getKoin().get() }

    var isClickAllowed = true

    private fun clickDebounce(): Boolean {
        val current = isClickAllowed
        if (isClickAllowed) {
            isClickAllowed = false
            viewLifecycleOwner.lifecycleScope.launch {
                delay(CLICK_DEBOUNCE_DELAY)
                isClickAllowed = true
            }
        }
        return current
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        setContent {

            val state = remember { mutableStateOf<SearchUiState>(SearchUiState.Idle) }

            viewModel.observeState().observe(viewLifecycleOwner) { tracksState ->
                state.value = toUiState(tracksState)
            }

            var searchText by rememberSaveable { mutableStateOf("") }

            SearchScreen(
                state = state.value,
                searchText = searchText,
                onSearchTextChanged = { newText ->
                    searchText = newText
                    viewModel.onSearchTextChanged(newText)
                },
                onSearchConfirm = { viewModel.searchMusic(searchText) },
                onRefreshClick = { viewModel.searchMusic(viewModel.lastSearch) },
                onClearHistory = {
                    trackHistoryInteractor.clearHistory()
                    viewModel.showHistory()
                }, onFieldFocus = {
                    if (searchText.isEmpty()) viewModel.showHistory()
                },
                onTrackClick = { track ->
                    if (clickDebounce()) {
                        trackHistoryInteractor.addToHistory(track)
                        val intent = Intent(requireContext(), AudioplayerActivity::class.java)
                        intent.putExtra(INTENT_EXTRA_KEY, track)
                        startActivity(intent)
                    }
                }
            )
        }
    }


    fun toUiState(state: TracksState): SearchUiState = when {
        state.isHistory == true -> SearchUiState.History(state.tracks ?: emptyList())
        state.isLoading == true -> SearchUiState.Loading
        state.errorMessage != null -> SearchUiState.Error(state.errorMessage)
        !state.tracks.isNullOrEmpty() -> SearchUiState.Content(state.tracks)
        else -> SearchUiState.NothingFound
    }
}

sealed interface SearchUiState {
    data object Idle : SearchUiState                                  // пустой ввод
    data class History(val tracks: List<Track>) : SearchUiState       // история поиска
    data object Loading : SearchUiState
    data class Content(val tracks: List<Track>) : SearchUiState
    data object NothingFound : SearchUiState                          // «ничего не найдено»
    data class Error(val message: String) :
        SearchUiState             // нет сети + кнопка «Обновить»
}
