package com.codeera.perkpulse.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.ui.graphics.vector.ImageVector

data class AvatarOption(val key: String, val label: String, val icon: ImageVector)

object AvatarIcons {
    val options: List<AvatarOption> = listOf(
        AvatarOption("gamepad", "Gamer", Icons.Rounded.SportsEsports),
        AvatarOption("shield", "Shield", Icons.Rounded.Shield),
        AvatarOption("bolt", "Bolt", Icons.Rounded.Bolt),
        AvatarOption("rocket", "Rocket", Icons.Rounded.RocketLaunch),
        AvatarOption("star", "Star", Icons.Rounded.Star),
        AvatarOption("diamond", "Gem", Icons.Rounded.Diamond),
        AvatarOption("trophy", "Trophy", Icons.Rounded.EmojiEvents),
        AvatarOption("target", "Focus", Icons.Rounded.GpsFixed)
    )

    fun resolve(key: String): ImageVector =
        options.firstOrNull { it.key == key }?.icon ?: Icons.Rounded.SportsEsports
}
