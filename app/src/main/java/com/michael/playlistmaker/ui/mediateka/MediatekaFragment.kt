package com.michael.playlistmaker.ui.mediateka

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import com.michael.playlistmaker.R
import com.michael.playlistmaker.domain.audioplayer.models.Playlist
import com.michael.playlistmaker.domain.search.models.Track
import com.michael.playlistmaker.presentation.mediateka.FragmentFavoriteTracksViewModel
import com.michael.playlistmaker.presentation.mediateka.FragmentPlaylistViewModel
import com.michael.playlistmaker.ui.audioplayer.AudioplayerActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel


private const val CLICK_DEBOUNCE_DELAY = 1000L
val INTENT_EXTRA_KEY = "key_for_extra"

class MediatekaFragment : Fragment() {

    private val favoriteViewModel by viewModel<FragmentFavoriteTracksViewModel>()
    private val playlistViewModel by viewModel<FragmentPlaylistViewModel>()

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
            favoriteViewModel.showFavoriteTracks()

            val favoriteTracks = remember { mutableStateOf<List<Track>>(emptyList()) }
            val playlists = remember { mutableStateOf<List<Playlist>>(emptyList()) }

            favoriteViewModel.observeState().observe(viewLifecycleOwner) { tracks ->
                favoriteTracks.value = tracks
            }
            playlistViewModel.observePlaylist().observe(viewLifecycleOwner) { list ->
                playlists.value = list
            }

            MediatekaScreen(
                favoriteTracks = favoriteTracks.value,
                playlists = playlists.value,
                onTrackClick = { track ->
                    if (clickDebounce()) {
                        val intent = Intent(requireContext(), AudioplayerActivity::class.java)
                        intent.putExtra(
                            INTENT_EXTRA_KEY,
                            track
                        )
                        startActivity(intent)
                    }
                },
                onPlaylistClick = { playlistId ->
                    findNavController().navigate(
                        R.id.action_mediatekaFragment_to_fragmentPlaylistInside,
                        bundleOf("playlist" to playlistId)
                    )
                },
                onNewPlaylistClick = {
                    findNavController().navigate(R.id.action_mediatekaFragment_to_fragmentMakeNewPlaylist)
                }
            )
        }
    }
}


