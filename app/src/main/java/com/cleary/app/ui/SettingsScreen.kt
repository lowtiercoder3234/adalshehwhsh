package com.cleary.app.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.settings.AppSettings
import com.cleary.app.settings.ThemeMode
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyRow
import com.cleary.app.ui.components.GroupCard
import com.cleary.app.ui.components.GroupDivider
import com.cleary.app.ui.components.SectionFooter
import com.cleary.app.ui.components.SectionHeader
import com.cleary.app.ui.components.SegmentedControl

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    val modes = ThemeMode.values()

    ClearyListScreen(title = "Settings", onBack = onBack) {
        item { SectionHeader("Appearance") }
        item {
            androidx.compose.foundation.layout.Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SegmentedControl(
                    options = listOf("System", "Light", "Dark"),
                    selectedIndex = settings.themeMode.ordinal,
                    onSelect = { settings.updateThemeMode(modes[it]) }
                )
            }
        }
        item { SectionFooter("System follows your phone's light or dark setting.") }

        item { Spacer(Modifier.height(24.dp)) }
        item { SectionHeader("Style") }
        item {
            GroupCard {
                ClearyRow(
                    title = "Frosted glass",
                    subtitle = "Translucent cards. Turn off for solid cards.",
                    trailing = {
                        Switch(
                            checked = settings.frostedGlass,
                            onCheckedChange = { settings.updateFrostedGlass(it) }
                        )
                    }
                )
                GroupDivider()
                ClearyRow(
                    title = "Animated background",
                    subtitle = "Soft drifting colors behind review and quiz sessions.",
                    trailing = {
                        Switch(
                            checked = settings.animatedBackground,
                            onCheckedChange = { settings.updateAnimatedBackground(it) }
                        )
                    }
                )
            }
        }
    }
}
