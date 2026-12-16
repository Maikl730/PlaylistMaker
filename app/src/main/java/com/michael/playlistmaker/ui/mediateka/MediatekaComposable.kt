package com.michael.playlistmaker.ui.mediateka

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Tab
import androidx.compose.material.TabRow
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.michael.playlistmaker.R
import com.michael.playlistmaker.composable.TrackCard
import com.michael.playlistmaker.domain.audioplayer.models.Playlist
import com.michael.playlistmaker.domain.search.models.Track
import com.michael.playlistmaker.util.YsDisplayMedium
import com.michael.playlistmaker.util.YsDisplayRegular
import kotlinx.coroutines.launch


@Composable
fun MediatekaScreen(
    favoriteTracks: List<Track>,
    playlists: List<Playlist>,
    onTrackClick: (Track) -> Unit,
    onPlaylistClick: (Int) -> Unit,
    onNewPlaylistClick: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.all_back))
    ) {
        Text(
            text = stringResource(R.string.mediateka),
            fontSize = 22.sp,
            fontFamily = YsDisplayMedium,
            color = colorResource(R.color.all_text),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, start = 16.dp, bottom = 16.dp)
        )

        TabRow(
            selectedTabIndex = pagerState.currentPage,
            backgroundColor = colorResource(R.color.all_back),
            contentColor = colorResource(R.color.all_text)
        ) {
            Tab(
                selected = pagerState.currentPage == 0,
                onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                text = {
                    Text(
                        stringResource(R.string.favorite_tracks),
                        fontFamily = YsDisplayMedium,
                        fontSize = 14.sp
                    )
                }
            )
            Tab(
                selected = pagerState.currentPage == 1,
                onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                text = {
                    Text(
                        stringResource(R.string.playlists),
                        fontFamily = YsDisplayMedium,
                        fontSize = 14.sp
                    )
                }
            )
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            when (page) {
                0 -> FavoriteTracksContent(favoriteTracks, onTrackClick)
                else -> PlaylistsContent(playlists, onPlaylistClick, onNewPlaylistClick)
            }
        }
    }
}

@Composable
private fun FavoriteTracksContent(
    tracks: List<Track>,
    onTrackClick: (Track) -> Unit
) {
    if (tracks.isEmpty()) {
        Placeholder(text = stringResource(R.string.fragment_no_mediateka), null)
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(vertical = 8.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .padding(top = 20.dp)
    ) {
        items(tracks, key = { it.trackId }) { track ->
            TrackCard(track = track, onTrackClick = { onTrackClick(track) })
        }
    }
}

@Composable
private fun PlaylistsContent(
    playlists: List<Playlist>,
    onPlaylistClick: (Int) -> Unit,
    onNewPlaylistClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = onNewPlaylistClick,
            shape = RoundedCornerShape(54.dp),
            colors = ButtonDefaults.buttonColors(
                backgroundColor = colorResource(R.color.btn_back)
            ),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 26.dp)
        ) {
            Text(
                text = stringResource(R.string.new_playlist),
                color = colorResource(R.color.btn_text),
                fontSize = 14.sp,
                fontFamily = YsDisplayMedium
            )
        }

        if (playlists.isEmpty()) {
            Placeholder(
                text = stringResource(R.string.fragment_no_playlist),
                text2 = stringResource(R.string.fragment_no_playlist2)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp)
                    .padding(top = 16.dp)
            ) {
                items(playlists) { playlist ->
                    PlaylistCard(playlist = playlist, onClick = { onPlaylistClick(playlist.id) })
                }
            }
        }
    }
}

@Composable
private fun PlaylistCard(playlist: Playlist, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        if (playlist.urlImage.isNotEmpty()) {
            AsyncImage(
                model = playlist.urlImage,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
            )
        } else {
            Image(
                painter = painterResource(R.drawable.placeholder),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
        Text(
            text = playlist.name,
            fontSize = 12.sp,
            fontFamily = YsDisplayRegular,
            color = colorResource(R.color.all_text),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = playlist.countOfTracks.toString() + " " + pluralStringResource(
                id = R.plurals.CountOfTracks,
                count = playlist.countOfTracks,
                playlist.countOfTracks
            ),
            fontSize = 12.sp,
            fontFamily = YsDisplayRegular,
            color = colorResource(R.color.all_text)
        )
    }
}

@Composable
private fun Placeholder(text: String, text2: String?) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 106.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.nothingfound),
            contentDescription = null,
            modifier = Modifier.size(120.dp)
        )
        Text(
            text = text,
            fontSize = 19.sp,
            fontFamily = YsDisplayMedium,
            color = colorResource(R.color.all_text),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(top = 16.dp)
        )

        text2?.let {
            Text(
                text = text2,
                fontSize = 19.sp,
                fontFamily = YsDisplayMedium,
                color = colorResource(R.color.all_text),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
            )
        }
    }
}

