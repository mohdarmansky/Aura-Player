package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuraThemeOption
import com.example.data.model.UserSettings

@Composable
fun SettingsDrawerContent(
    activeTab: String,
    userSettings: UserSettings,
    onSelectTab: (String) -> Unit,
    onSelectTheme: (AuraThemeOption) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier
            .width(310.dp)
            .fillMaxHeight()
            .testTag("settings_drawer_sheet"),
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 16.dp)
        ) {
            // Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Aura Player",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "High Resolution Audio",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation Drawer Items
            DrawerMenuItem(
                icon = Icons.Default.Home,
                label = "Home",
                isSelected = activeTab == "for_you",
                onClick = {
                    onSelectTab("for_you")
                    onCloseDrawer()
                },
                testTag = "drawer_item_home"
            )

            DrawerMenuItem(
                icon = Icons.Default.MusicNote,
                label = "All Songs",
                isSelected = activeTab == "songs",
                onClick = {
                    onSelectTab("songs")
                    onCloseDrawer()
                },
                testTag = "drawer_item_songs"
            )

            DrawerMenuItem(
                icon = Icons.Default.Album,
                label = "Albums & Artists",
                isSelected = activeTab == "albums",
                onClick = {
                    onSelectTab("albums")
                    onCloseDrawer()
                },
                testTag = "drawer_item_albums"
            )

            DrawerMenuItem(
                icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                label = "Playlists & Liked",
                isSelected = activeTab == "playlists",
                onClick = {
                    onSelectTab("playlists")
                    onCloseDrawer()
                },
                testTag = "drawer_item_playlists"
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 24.dp))

            // Audio Tools Shortcuts
            Text(
                text = "AUDIO TOOLS",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            DrawerMenuItem(
                icon = Icons.Default.GraphicEq,
                label = "Equalizer & FX",
                isSelected = false,
                onClick = {
                    onOpenEqualizer()
                    onCloseDrawer()
                },
                testTag = "drawer_item_equalizer"
            )

            DrawerMenuItem(
                icon = Icons.Default.Timer,
                label = "Sleep Timer",
                isSelected = false,
                onClick = {
                    onOpenSleepTimer()
                    onCloseDrawer()
                },
                testTag = "drawer_item_sleep_timer"
            )

            DrawerMenuItem(
                icon = Icons.Default.Settings,
                label = "App Settings",
                isSelected = activeTab == "settings",
                onClick = {
                    onSelectTab("settings")
                    onCloseDrawer()
                },
                testTag = "drawer_item_settings"
            )

            Spacer(modifier = Modifier.weight(1f))

            // Quick Theme Picker Bar in Drawer
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = "THEME PALETTE",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AuraThemeOption.values().forEach { option ->
                        val isSel = userSettings.themeOption == option
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    when (option) {
                                        AuraThemeOption.DARK_AURA -> Color(0xFF7C4DFF)
                                        AuraThemeOption.NEON_CYBER -> Color(0xFFFF007A)
                                        AuraThemeOption.MIDNIGHT_OLED -> Color(0xFF00E676)
                                        AuraThemeOption.SUNSET_GLOW -> Color(0xFFFF6E40)
                                    }
                                )
                                .clickable { onSelectTheme(option) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSel) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    NavigationDrawerItem(
        icon = { Icon(imageVector = icon, contentDescription = null) },
        label = { Text(text = label, style = MaterialTheme.typography.bodyLarge) },
        selected = isSelected,
        onClick = onClick,
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .testTag(testTag),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary
        )
    )
}
