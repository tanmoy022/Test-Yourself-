package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AppThemeId
import com.example.ui.i18n.Strings
import com.example.ui.state.AppRoute
import com.example.ui.theme.AppPalette
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.MonoNumericStyle
import java.util.Locale

@Composable
fun TestYourselfTopBar(
    language: AppLanguage,
    bookmarkCount: Int,
    onBookmarksClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    Surface(
        color = palette.surface,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Brand emblem + title
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(palette.primary, palette.soft)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "T",
                        color = palette.onAccent,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Strings.appTitle(language),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = Strings.appSubtitle(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Bookmarks button with badge
                IconButton(
                    onClick = onBookmarksClick,
                    modifier = Modifier.testTag("topbar_bookmarks_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (bookmarkCount > 0) {
                                Badge(
                                    containerColor = palette.primary,
                                    contentColor = palette.onAccent
                                ) {
                                    Text(
                                        text = if (bookmarkCount > 99) "99+" else bookmarkCount.toString(),
                                        style = MonoNumericStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (bookmarkCount > 0) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = Strings.bookmarks(language),
                            tint = if (bookmarkCount > 0) palette.primary else palette.text
                        )
                    }
                }

                // Theme / Settings button
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("topbar_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = Strings.settingsTitle(language),
                        tint = palette.text
                    )
                }

                // 1-tap BN / EN toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.elevated,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleLanguage)
                        .testTag("topbar_language_toggle")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (language == AppLanguage.BN) "বাংলা" else "EN",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.primary
                        )
                    }
                }
            }
            HorizontalDivider(color = palette.border, thickness = 1.dp)
        }
    }
}

private data class NavTab(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun TestYourselfBottomBar(
    currentRoute: AppRoute,
    language: AppLanguage,
    onSelectTab: (AppRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    val tabs = listOf(
        NavTab(AppRoute.Home, Strings.tabHome(language), Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
        NavTab(AppRoute.Scan, Strings.tabScan(language), Icons.Rounded.DocumentScanner, Icons.Outlined.DocumentScanner, "nav_scan"),
        NavTab(AppRoute.Bank(), Strings.tabBank(language), Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_bank"),
        NavTab(AppRoute.ExamHub, Strings.tabExam(language), Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_exam"),
        NavTab(AppRoute.Stats, Strings.tabStats(language), Icons.Rounded.Analytics, Icons.Outlined.Analytics, "nav_stats")
    )

    Surface(
        color = palette.surface,
        tonalElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = palette.border, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = when (tab.route) {
                        is AppRoute.Home -> currentRoute is AppRoute.Home
                        is AppRoute.Scan -> currentRoute is AppRoute.Scan
                        is AppRoute.Bank -> currentRoute is AppRoute.Bank
                        is AppRoute.ExamHub -> currentRoute is AppRoute.ExamHub ||
                            currentRoute is AppRoute.UniversityUnitDetail ||
                            currentRoute is AppRoute.ExamSetup
                        is AppRoute.Stats -> currentRoute is AppRoute.Stats ||
                            currentRoute is AppRoute.ResultDetail
                        else -> false
                    }
                    val pillColor by animateColorAsState(
                        targetValue = if (isSelected) palette.primary.copy(alpha = 0.16f) else Color.Transparent,
                        label = "nav_pill"
                    )
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) palette.primary else palette.textMuted,
                        label = "nav_tint"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTab(tab.route) }
                            .padding(vertical = 4.dp)
                            .testTag(tab.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(pillColor)
                                .padding(horizontal = 16.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAppearanceSheet(
    settings: AppSettings,
    onDismiss: () -> Unit,
    onSelectTheme: (AppThemeId) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectPenalty: (Double) -> Unit
) {
    val palette = LocalAppPalette.current
    val lang = settings.language
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.text
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = Strings.settingsTitle(lang),
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.text
                        )
                        Text(
                            text = Strings.t(lang, "৭টি থিম, ভাষা ও নেগেটিভ মার্কিং প্রিসেট", "7 live themes, language & negative marking"),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("settings_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = Strings.close(lang),
                            tint = palette.textMuted
                        )
                    }
                }
            }

            // Language toggle row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = Strings.t(lang, "ভাষা (Language)", "Language"),
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.text
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppLanguage.entries.forEach { option ->
                            val selected = settings.language == option
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) palette.primary else palette.elevated,
                                border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectLanguage(option) }
                                    .testTag("settings_lang_${option.code}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (option == AppLanguage.BN) "বাংলা (Default)" else "English (EN)",
                                        color = if (selected) palette.onAccent else palette.text,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Default negative marking presets
            item {
                val presets = listOf(0.0, 0.25, 0.50)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = Strings.t(lang, "ডিফল্ট নেগেটিভ মার্কিং (প্রতি ভুল উত্তরে)", "Default Negative Marking (per wrong answer)"),
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.text
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        presets.forEach { preset ->
                            val selected = settings.defaultWrongPenalty == preset
                            val label = if (preset == 0.0) "0" else "−${String.format(Locale.US, "%.2f", preset)}"
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) palette.primary else palette.elevated,
                                border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectPenalty(preset) }
                                    .testTag("settings_penalty_${preset.toString().replace('.', '_')}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MonoNumericStyle.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (selected) palette.onAccent else palette.text
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 7-Theme live preview grid
            item {
                Text(
                    text = Strings.t(lang, "অ্যাপের থিম নির্বাচন করুন (৭টি)", "Choose Theme (7 Palettes)"),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.text
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(AppPalette.allThemes, key = { it.id.key }) { theme ->
                        val isSelected = theme.id == settings.themeId
                        ThemePreviewCard(
                            theme = theme,
                            language = lang,
                            isSelected = isSelected,
                            onClick = { onSelectTheme(theme.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    theme: AppPalette,
    language: AppLanguage,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val activePalette = LocalAppPalette.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = theme.canvas,
        border = BorderStroke(
            width = if (isSelected) 2.5.dp else 1.dp,
            color = if (isSelected) activePalette.primary else theme.border
        ),
        modifier = Modifier
            .width(142.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("theme_card_${theme.id.key}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(theme.primary))
                    Box(Modifier.size(10.dp).clip(CircleShape).background(theme.soft))
                    Box(Modifier.size(10.dp).clip(CircleShape).background(theme.elevated).border(0.5.dp, theme.border, CircleShape))
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = theme.textMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.surface)
                    .border(0.5.dp, theme.border, RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(theme.primary)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (language == AppLanguage.BN) theme.nameBn else theme.nameEn,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = theme.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (theme.isDark) Strings.t(language, "ডার্ক মোড", "Dark") else Strings.t(language, "লাইট মোড", "Light"),
                style = MaterialTheme.typography.labelSmall,
                color = theme.textMuted
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val palette = LocalAppPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.text
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAction)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.primary
                    )
                }
            }
        }
    }
}

@Composable
fun StatMiniPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.elevated,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MonoNumericStyle.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
