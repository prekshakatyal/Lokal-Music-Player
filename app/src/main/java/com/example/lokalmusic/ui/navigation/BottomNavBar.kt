package com.example.lokalmusic.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
const val PLAYER = "player"


@Composable
fun BottomNavBar(currentTab: String, onTabSelected: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        NavButton("Home", currentTab == "home") { onTabSelected("home") }
        NavButton("Artists", currentTab == "artists") { onTabSelected("artists") }
        NavButton("Albums", currentTab == "albums") { onTabSelected("albums") }
        NavButton("Settings", currentTab == "settings") { onTabSelected("settings") }
    }
}

@Composable
fun NavButton(label: String, selected: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(
            text = label,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

