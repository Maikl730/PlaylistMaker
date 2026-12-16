package com.michael.playlistmaker.ui.search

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.michael.playlistmaker.R
import com.michael.playlistmaker.composable.TrackCard
import com.michael.playlistmaker.domain.search.models.Track
import com.michael.playlistmaker.util.YsDisplayMedium
import com.michael.playlistmaker.util.YsDisplayRegular


@Composable
fun SearchScreen(
    state: SearchUiState,
    searchText: String,
    onFieldFocus: () -> Unit,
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
            onFieldFocus = onFieldFocus,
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
private fun SearchField(
    text: String,
    onFieldFocus: () -> Unit,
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
            .onFocusChanged { focusState ->
            if (focusState.isFocused) onFieldFocus()
        }
    )
}