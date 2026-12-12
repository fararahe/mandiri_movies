package com.fara.movies.presentation.detail.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fara.movies.common.ui.theme.MoviesTheme

@Composable
fun MovieDetailTopBar(
    title: String?,
    isScrolled: Boolean,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        targetValue = if (isScrolled) colors.surface else Color.Transparent,
        label = "detailTopBarColor"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = onBackClick,
                shape = CircleShape,
                color = if (isScrolled) colors.surfaceContainerHigh else colors.surface.copy(alpha = 0.85f),
                contentColor = colors.onSurface,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (isScrolled && !title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (isScrolled) {
            HorizontalDivider(
                thickness = 1.dp,
                color = colors.outlineVariant.copy(alpha = 0.4f)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A1A, name = "Top Bar - Transparent")
@Composable
private fun MovieDetailTopBarTransparentPreview() {
    MoviesTheme {
        MovieDetailTopBar(
            title = "Dune: Part Two",
            isScrolled = false,
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Top Bar - Scrolled")
@Composable
private fun MovieDetailTopBarScrolledPreview() {
    MoviesTheme {
        MovieDetailTopBar(
            title = "Dune: Part Two",
            isScrolled = true,
            onBackClick = {}
        )
    }
}