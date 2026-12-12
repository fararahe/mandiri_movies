package com.fara.movies.presentation.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.fara.movies.domain.model.Genre

fun Genre.toIcon(): ImageVector = when (id) {
    28 -> Icons.Rounded.LocalFireDepartment    // Action
    12 -> Icons.Rounded.Explore                // Adventure
    16 -> Icons.Rounded.AutoAwesome            // Animation
    35 -> Icons.Rounded.SentimentVerySatisfied // Comedy
    80 -> Icons.Rounded.Gavel                  // Crime
    99 -> Icons.Rounded.Videocam               // Documentary
    18 -> Icons.Rounded.TheaterComedy          // Drama
    10751 -> Icons.Rounded.ChildCare           // Family
    14 -> Icons.Rounded.AutoAwesome            // Fantasy
    36 -> Icons.Rounded.HistoryEdu             // History
    27 -> Icons.Rounded.Visibility             // Horror
    10402 -> Icons.Rounded.MusicNote           // Music
    9648 -> Icons.Rounded.Psychology           // Mystery
    10749 -> Icons.Rounded.Favorite            // Romance
    878 -> Icons.Rounded.RocketLaunch          // Science Fiction
    10770 -> Icons.Rounded.Tv                  // TV Movie
    53 -> Icons.Rounded.Bolt                   // Thriller
    10752 -> Icons.Rounded.Shield              // War
    37 -> Icons.Rounded.Public                 // Western
    else -> Icons.Rounded.Movie
}