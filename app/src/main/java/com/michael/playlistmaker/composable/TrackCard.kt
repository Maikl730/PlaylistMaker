package com.michael.playlistmaker.composable

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.michael.playlistmaker.R
import com.michael.playlistmaker.domain.search.models.Track
import com.michael.playlistmaker.util.YsDisplayRegular
import java.text.SimpleDateFormat
import java.util.Locale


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