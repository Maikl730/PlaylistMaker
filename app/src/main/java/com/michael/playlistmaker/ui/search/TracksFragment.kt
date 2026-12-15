package com.michael.playlistmaker.ui.search


import android.content.Intent
import android.os.Bundle

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope

import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.michael.playlistmaker.R
import com.michael.playlistmaker.domain.search.api.TrackHistoryInteractor
import com.michael.playlistmaker.domain.search.models.Track
import com.michael.playlistmaker.presentation.search.TracksViewModel
import com.michael.playlistmaker.ui.audioplayer.AudioplayerActivity
import com.michael.playlistmaker.ui.search.models.TracksState
import com.michael.playlistmaker.util.YsDisplayMedium
import com.michael.playlistmaker.util.YsDisplayRegular
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.java.KoinJavaComponent.getKoin
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign


private const val CLICK_DEBOUNCE_DELAY = 1000L

class TracksFragment: Fragment() {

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


    @Composable
    fun SearchScreen(
        state: SearchUiState,
        searchText: String,
        onSearchTextChanged: (String) -> Unit,
        onSearchConfirm: () -> Unit,
        onRefreshClick: () -> Unit,
        onClearHistory: () -> Unit,
        onTrackClick: (Track) -> Unit,
        modifier: Modifier = Modifier
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(colorResource(R.color.all_back))
        ) {
            Text(
                text = stringResource(R.string.search),
                fontSize = 22.sp,
                fontFamily = YsDisplayMedium,
                color = colorResource(R.color.all_text),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, start = 16.dp, bottom = 16.dp)
            )

            SearchField(
                text = searchText,
                onTextChange = onSearchTextChanged,
                onSearch = onSearchConfirm,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            when (state) {
                is SearchUiState.Content, is SearchUiState.History -> {
                    val tracks = (state as? SearchUiState.Content)?.tracks
                        ?: (state as SearchUiState.History).tracks

                    Column(modifier = Modifier.weight(1f)) {
                        if (state is SearchUiState.History && tracks.isNotEmpty()) {
                            Text(
                                text = stringResource(R.string.search_history),
                                fontSize = 19.sp,
                                fontFamily = YsDisplayMedium,
                                color = colorResource(R.color.all_text),
                                modifier = Modifier
                                    .padding(top = 42.dp)
                                    .align(Alignment.CenterHorizontally)
                            )
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp)
                                .padding(top = 20.dp)
                        ) {
                            items(tracks, key = { it.trackId }) { track ->
                                TrackCard(
                                    track = track,
                                    onTrackClick = { onTrackClick(track) }
                                )
                            }
                        }
                        if (state is SearchUiState.History && tracks.isNotEmpty()) {
                            Button(
                                onClick = onClearHistory,
                                shape = RoundedCornerShape(54.dp),
                                colors = ButtonDefaults.buttonColors(
                                    backgroundColor = colorResource(R.color.btn_back)
                                ),
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(top = 20.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.delete_history),
                                    color = colorResource(R.color.btn_text),
                                    fontSize = 14.sp,
                                    fontFamily = YsDisplayMedium
                                )
                            }
                        }
                    }
                }

                SearchUiState.Loading -> CircularProgressIndicator(
                    color = colorResource(R.color.blue),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 248.dp)
                        .size(44.dp)
                )

                SearchUiState.NothingFound -> ErrorPlaceholder(
                    imageRes = R.drawable.nothingfound,
                    firstText = stringResource(R.string.no_find_search),
                    secondText = null,
                    onRefreshClick = null
                )

                is SearchUiState.Error -> ErrorPlaceholder(
                    imageRes = R.drawable.noconnection,
                    firstText = stringResource(R.string.no_connection_search),
                    secondText = stringResource(R.string.no_connection_search2),
                    onRefreshClick = onRefreshClick
                )

                SearchUiState.Idle -> Unit
            }
        }
    }

    @Composable
    private fun ErrorPlaceholder(
        imageRes: Int,
        firstText: String,
        secondText: String?,
        onRefreshClick: (() -> Unit)?
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 105.dp)
        ) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = null,
                modifier = Modifier.size(120.dp)
            )
            Text(
                text = firstText,
                fontSize = 19.sp,
                fontFamily = YsDisplayMedium,
                color = colorResource(R.color.all_text),
                modifier = Modifier.padding(horizontal = 24.dp)
                    .padding(top = 16.dp)
            )
            secondText?.let {
                Text(
                    text = it,
                    fontSize = 19.sp,
                    fontFamily = YsDisplayMedium,
                    color = colorResource(R.color.all_text),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                        .padding(top = 16.dp)
                )
            }
            onRefreshClick?.let { refresh ->
                Button(
                    onClick = refresh,
                    shape = RoundedCornerShape(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = colorResource(R.color.btn_back)
                    ),
                    modifier = Modifier.padding(top = 24.dp)
                ) {
                    Text(
                        text = stringResource(R.string.refresh),
                        color = colorResource(R.color.btn_text),
                        fontSize = 14.sp,
                        fontFamily = YsDisplayMedium
                    )
                }
            }
        }
    }


    @Composable
    fun TrackCard(
        track: Track,
        modifier: Modifier = Modifier,
        onTrackClick: () -> Unit
    ) {
        val time = remember(track.trackTimeMillis) {
            if (track.trackTimeMillis.isNullOrEmpty()) 201_900L
            else track.trackTimeMillis.toLong()
        }
        val formattedTime = remember(time) {
            SimpleDateFormat("mm:ss", Locale.getDefault()).format(time)
        }

        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(61.dp)
                .clickable(onClick = onTrackClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(track.artworkUrl100)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                placeholder = painterResource(R.drawable.placeholder),
                error = painterResource(R.drawable.placeholder),
                modifier = Modifier
                    .size(45.dp)
                    .clip(RoundedCornerShape(2.dp))
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            ) {
                Text(
                    text = track.trackName,
                    fontSize = 16.sp,
                    fontFamily = YsDisplayRegular,
                    color = colorResource(R.color.all_text),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = track.artistName,
                        fontSize = 13.sp,
                        fontFamily = YsDisplayRegular,
                        color = colorResource(R.color.all_text),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Image(
                        painter = painterResource(R.drawable.point),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(8.dp)
                    )
                    Text(
                        text = formattedTime,
                        fontSize = 13.sp,
                        fontFamily = YsDisplayRegular,
                        color = colorResource(R.color.all_text)
                    )
                }
            }

            Image(
                painter = painterResource(R.drawable.arrow_forward),
                contentDescription = null,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(18.dp)
            )
        }
    }

    @Composable
    private fun SearchField(
        text: String,
        onTextChange: (String) -> Unit,
        onSearch: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        BasicTextField(
            value = text,
            onValueChange = { if (it.length <= 20) onTextChange(it) },
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(
                fontFamily = YsDisplayRegular,
                fontSize = 16.sp,
                color = colorResource(R.color.search_text)
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSearch() }),
            decorationBox = { inner ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(
                            color = colorResource(R.color.text_field),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.search),
                        contentDescription = null,
                        tint = colorResource(R.color.icon_back),
                        modifier = Modifier.padding(end = 10.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (text.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search),
                                fontSize = 16.sp,
                                fontFamily = YsDisplayRegular,
                                color = colorResource(R.color.icon_back)
                            )
                        }
                        inner()
                    }
                    if (text.isNotEmpty()) {
                        Icon(
                            painter = painterResource(R.drawable.cancel),
                            tint = colorResource(R.color.icon_back),
                            contentDescription = null,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { onTextChange("") }
                        )
                    }
                }
            },
            modifier = modifier
        )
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
    data class Error(val message: String) : SearchUiState             // нет сети + кнопка «Обновить»
}
