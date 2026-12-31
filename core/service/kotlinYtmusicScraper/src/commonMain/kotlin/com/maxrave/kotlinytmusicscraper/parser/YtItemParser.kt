package com.maxrave.kotlinytmusicscraper.parser

import com.maxrave.kotlinytmusicscraper.models.Badges
import com.maxrave.kotlinytmusicscraper.models.SongItem

fun List<Badges>.toSongBadges(): List<SongItem.SongBadges> =
    this.mapNotNull {
        when (it.musicInlineBadgeRenderer?.icon?.iconType) {
            "MUSIC_EXPLICIT_BADGE" -> SongItem.SongBadges.Explicit
            else -> null
        }
    }

fun String?.toDurationSeconds(): Int {
    val parts =
        this
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let {
                when {
                    it.contains(":") -> it.split(":")
                    it.contains(".") -> it.split(".")
                    else -> listOf(it)
                }
            }
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?: return 0

    return when (parts.size) {
        3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
        2 -> parts[0] * 60 + parts[1]
        1 -> parts[0]
        else -> 0
    }
}
