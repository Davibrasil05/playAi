package io.github.davibrasil05.playai.ui.gamedetail

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.github.davibrasil05.playai.R
import io.github.davibrasil05.playai.model.GameDetails
import io.github.davibrasil05.playai.model.GameStatus
import io.github.davibrasil05.playai.model.LibraryEntry
import io.github.davibrasil05.playai.ui.theme.PlayAiTheme

@Composable
fun GameDetailScreen(
    gameId: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GameDetailViewModel = hiltViewModel<GameDetailViewModel, GameDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(gameId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    GameDetailContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::loadGame,
        onStatusSelected = viewModel::onStatusSelected,
        onRatingSelected = viewModel::onRatingSelected,
        modifier = modifier,
    )
}

@Composable
private fun GameDetailContent(
    uiState: GameDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onStatusSelected: (GameStatus) -> Unit,
    onRatingSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        IconButton(onClick = onBack, modifier = Modifier.padding(4.dp)) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.action_back),
            )
        }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when (uiState) {
                GameDetailUiState.Loading -> CircularProgressIndicator()
                GameDetailUiState.Error -> GameDetailError(onRetry = onRetry)
                is GameDetailUiState.Success -> GameDetailBody(
                    game = uiState.game,
                    libraryEntry = uiState.libraryEntry,
                    onStatusSelected = onStatusSelected,
                    onRatingSelected = onRatingSelected,
                )
            }
        }
    }
}

@Composable
private fun GameDetailError(onRetry: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.detail_error_message),
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.action_retry))
        }
    }
}

@Composable
private fun GameDetailBody(
    game: GameDetails,
    libraryEntry: LibraryEntry?,
    onStatusSelected: (GameStatus) -> Unit,
    onRatingSelected: (Int) -> Unit,
) {
    val placeholder = ColorPainter(MaterialTheme.colorScheme.outlineVariant)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            AsyncImage(
                model = game.coverImageUrl,
                contentDescription = null,
                placeholder = placeholder,
                error = placeholder,
                fallback = placeholder,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            )
        }
        item { GameHeader(game = game, modifier = Modifier.padding(horizontal = 20.dp)) }
        item {
            DetailSection(title = stringResource(R.string.detail_your_status)) {
                StatusSelector(selected = libraryEntry?.status, onStatusSelected = onStatusSelected)
            }
        }
        item {
            DetailSection(title = stringResource(R.string.detail_your_rating)) {
                RatingSelector(
                    rating = libraryEntry?.userRating,
                    enabled = libraryEntry?.status == GameStatus.COMPLETED,
                    onRatingSelected = onRatingSelected,
                )
            }
        }
        if (game.description.isNotBlank()) {
            item {
                DetailSection(title = stringResource(R.string.detail_about)) {
                    ExpandableText(text = game.description)
                }
            }
        }
        if (game.genres.isNotEmpty()) {
            item {
                DetailSection(title = stringResource(R.string.detail_genres)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        game.genres.forEach { genre -> GenrePill(name = genre) }
                    }
                }
            }
        }
        if (game.platforms.isNotEmpty()) {
            item {
                DetailSection(title = stringResource(R.string.detail_platforms)) {
                    Text(
                        text = game.platforms.joinToString(" · "),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
        if (game.screenshotUrls.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle(
                        text = stringResource(R.string.detail_screenshots),
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(game.screenshotUrls) { url ->
                            AsyncImage(
                                model = url,
                                contentDescription = null,
                                placeholder = placeholder,
                                error = placeholder,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(260.dp)
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                        }
                    }
                }
            }
        }
        item { RawgAttribution(modifier = Modifier.padding(horizontal = 20.dp)) }
    }
}

@Composable
private fun GameHeader(game: GameDetails, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = game.name, style = MaterialTheme.typography.headlineMedium)

        val subtitle = listOfNotNull(game.releaseYear?.toString(), game.developers.firstOrNull())
        if (subtitle.isNotEmpty()) {
            Text(
                text = subtitle.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (game.rating != null) {
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(R.string.game_rating, game.rating),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (game.rating != null && game.playtimeHours > 0) {
                Text(text = "·", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (game.playtimeHours > 0) {
                Text(
                    text = stringResource(R.string.detail_playtime, game.playtimeHours),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StatusSelector(
    selected: GameStatus?,
    onStatusSelected: (GameStatus) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GameStatus.entries.forEach { status ->
            val isSelected = status == selected
            Surface(
                selected = isSelected,
                onClick = { onStatusSelected(status) },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground,
            ) {
                Text(
                    text = stringResource(status.labelRes),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun RatingSelector(
    rating: Int?,
    enabled: Boolean,
    onRatingSelected: (Int) -> Unit,
) {
    val labels = stringArrayResource(R.array.rating_labels)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row {
            (1..5).forEach { star ->
                val filled = rating != null && star <= rating
                IconButton(
                    onClick = { onRatingSelected(star) },
                    enabled = enabled,
                ) {
                    Icon(
                        painter = painterResource(if (filled) R.drawable.ic_star else R.drawable.ic_star_outline),
                        contentDescription = pluralStringResource(R.plurals.rating_stars, star, star),
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }
        Text(
            text = when {
                !enabled -> stringResource(R.string.detail_rating_hint)
                rating != null -> labels[rating - 1]
                else -> ""
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@get:StringRes
private val GameStatus.labelRes: Int
    get() = when (this) {
        GameStatus.WANT_TO_PLAY -> R.string.status_want_to_play
        GameStatus.PLAYING -> R.string.status_playing
        GameStatus.COMPLETED -> R.string.status_completed
    }

@Composable
private fun DetailSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionTitle(text = title)
        content()
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Composable
private fun ExpandableText(text: String) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = if (expanded) Int.MAX_VALUE else 6,
            overflow = TextOverflow.Ellipsis,
        )
        TextButton(
            onClick = { expanded = !expanded },
            contentPadding = PaddingValues(0.dp),
        ) {
            Text(stringResource(if (expanded) R.string.detail_show_less else R.string.detail_read_more))
        }
    }
}

@Composable
private fun GenrePill(name: String) {
    Surface(
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.background,
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

// RAWG's terms ask apps to credit them with a link wherever their data is shown
@Composable
private fun RawgAttribution(modifier: Modifier = Modifier) {
    val label = stringResource(R.string.detail_data_source)
    val text = buildAnnotatedString {
        withLink(
            LinkAnnotation.Url(
                url = "https://rawg.io",
                styles = TextLinkStyles(style = SpanStyle(textDecoration = TextDecoration.Underline)),
            ),
        ) {
            append(label)
        }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Preview(heightDp = 1200)
@Composable
private fun GameDetailBodyPreview() {
    PlayAiTheme {
        Surface {
            GameDetailBody(
                game = GameDetails(
                    id = 3328,
                    name = "The Witcher 3: Wild Hunt",
                    description = "The Witcher: Wild Hunt is a story-driven open world RPG set in a visually stunning fantasy universe full of meaningful choices and impactful consequences.",
                    coverImageUrl = null,
                    rating = 4.64,
                    releaseYear = 2015,
                    playtimeHours = 43,
                    developers = listOf("CD PROJEKT RED"),
                    genres = listOf("Action", "RPG"),
                    platforms = listOf("PC", "PlayStation 5", "Nintendo Switch"),
                    screenshotUrls = emptyList(),
                ),
                libraryEntry = null,
                onStatusSelected = {},
                onRatingSelected = {},
            )
        }
    }
}
