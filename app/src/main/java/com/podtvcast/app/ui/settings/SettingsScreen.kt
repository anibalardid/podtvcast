package com.podtvcast.app.ui.settings

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.podtvcast.app.MainActivity
import com.podtvcast.app.R
import com.podtvcast.app.data.AppCaches
import com.podtvcast.app.data.DownloadPreferences
import com.podtvcast.app.data.EpisodeDownloadManager
import com.podtvcast.app.data.OnboardingPreferences
import com.podtvcast.app.data.SeekPreferences
import com.podtvcast.app.data.ThemeMode
import com.podtvcast.app.data.ThemePreferences
import com.podtvcast.app.data.db.AppDatabase
import com.podtvcast.app.ui.components.SurfacePanel
import com.podtvcast.app.ui.components.TvCard
import com.podtvcast.app.ui.components.TvIconButton
import com.podtvcast.app.ui.components.TvSecondaryButton
import com.podtvcast.app.ui.components.TvTab
import com.podtvcast.app.ui.theme.LocalPodTvColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val seekPrefs = remember { SeekPreferences.getInstance(context) }
    val themePrefs = remember { ThemePreferences.getInstance(context) }
    val downloadPrefs = remember { DownloadPreferences.getInstance(context) }
    val backSec by seekPrefs.backwardSec.collectAsState(initial = 5)
    val fwdSec by seekPrefs.forwardSec.collectAsState(initial = 10)
    val themeMode by themePrefs.themeMode.collectAsState(initial = ThemeMode.DARK)
    val autoDownloadOnPlay by downloadPrefs.autoDownloadOnPlay.collectAsState(initial = true)
    val deleteDownloadsAfterFinish by downloadPrefs.deleteAfterFinish.collectAsState(initial = true)
    var selectedSection by remember { mutableStateOf(0) }
    val firstSectionFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        firstSectionFocus.requestFocus()
    }

    val sections = listOf(
        SettingSection(R.string.settings_general, R.string.settings_general_desc),
        SettingSection(R.string.settings_playback, R.string.settings_seek_desc),
        SettingSection(R.string.settings_data, R.string.settings_data_desc),
        SettingSection(R.string.settings_about, R.string.settings_about_desc)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 36.dp, end = 24.dp, top = 26.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_settings),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.fillMaxSize()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(0.38f)
            ) {
                sections.forEachIndexed { index, section ->
                    SettingSectionCard(
                        title = stringResource(section.titleRes),
                        description = stringResource(section.descriptionRes),
                        selected = selectedSection == index,
                        onClick = { selectedSection = index },
                        modifier = if (index == 0) Modifier.focusRequester(firstSectionFocus) else Modifier
                    )
                }
            }

            SurfacePanel(modifier = Modifier.weight(0.62f).fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    when (selectedSection) {
                        0 -> GeneralSettings(
                            themeMode = themeMode,
                            onTheme = { mode -> scope.launch { themePrefs.setThemeMode(mode) } }
                        )
                        1 -> PlaybackSettings(
                            backSec = backSec,
                            fwdSec = fwdSec,
                            onBackDown = { scope.launch { seekPrefs.setBackward(com.podtvcast.app.data.nextSeekValue(backSec, -1)) } },
                            onBackUp = { scope.launch { seekPrefs.setBackward(com.podtvcast.app.data.nextSeekValue(backSec, +1)) } },
                            onFwdDown = { scope.launch { seekPrefs.setForward(com.podtvcast.app.data.nextSeekValue(fwdSec, -1)) } },
                            onFwdUp = { scope.launch { seekPrefs.setForward(com.podtvcast.app.data.nextSeekValue(fwdSec, +1)) } }
                        )
                        2 -> DataSettings(
                            autoDownloadOnPlay = autoDownloadOnPlay,
                            deleteDownloadsAfterFinish = deleteDownloadsAfterFinish,
                            onAutoDownloadOnPlay = { enabled -> scope.launch { downloadPrefs.setAutoDownloadOnPlay(enabled) } },
                            onDeleteDownloadsAfterFinish = { enabled -> scope.launch { downloadPrefs.setDeleteAfterFinish(enabled) } },
                            onClearCache = {
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        AppCaches.clearAll()
                                    }
                                }
                            },
                            onClearDownloads = {
                                scope.launch { EpisodeDownloadManager.clearAll(context) }
                            },
                            onReset = {
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        AppDatabase.getInstance(context).clearAllTables()
                                        EpisodeDownloadManager.clearAll(context)
                                    }
                                    ThemePreferences.getInstance(context).clear()
                                    OnboardingPreferences.getInstance(context).clear()
                                    DownloadPreferences.getInstance(context).clear()
                                    val intent = Intent(context, MainActivity::class.java).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                    }
                                    context.startActivity(intent)
                                }
                            }
                        )
                        else -> AboutSettings(versionName = runCatching {
                            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
                        }.getOrDefault("1.0"))
                    }
                }
            }
        }
    }
}

private data class SettingSection(val titleRes: Int, val descriptionRes: Int)

@Composable
private fun SettingSectionCard(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = LocalPodTvColors.current.textSecondary)
        }
    }
}

@Composable
private fun GeneralSettings(themeMode: ThemeMode, onTheme: (ThemeMode) -> Unit) {
    Text(text = stringResource(R.string.settings_general), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
    Text(text = stringResource(R.string.settings_theme), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        TvTab(label = stringResource(R.string.theme_dark), selected = themeMode == ThemeMode.DARK, onClick = { onTheme(ThemeMode.DARK) })
        TvTab(label = stringResource(R.string.theme_light), selected = themeMode == ThemeMode.LIGHT, onClick = { onTheme(ThemeMode.LIGHT) })
        TvTab(label = stringResource(R.string.theme_system), selected = themeMode == ThemeMode.SYSTEM, onClick = { onTheme(ThemeMode.SYSTEM) })
    }
}

@Composable
private fun PlaybackSettings(
    backSec: Int,
    fwdSec: Int,
    onBackDown: () -> Unit,
    onBackUp: () -> Unit,
    onFwdDown: () -> Unit,
    onFwdUp: () -> Unit
) {
    Text(text = stringResource(R.string.settings_playback), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
        SeekStepControl(stringResource(R.string.settings_seek_back), backSec, onBackDown, onBackUp)
        SeekStepControl(stringResource(R.string.settings_seek_forward), fwdSec, onFwdDown, onFwdUp)
    }
}

@Composable
private fun DataSettings(
    autoDownloadOnPlay: Boolean,
    deleteDownloadsAfterFinish: Boolean,
    onAutoDownloadOnPlay: (Boolean) -> Unit,
    onDeleteDownloadsAfterFinish: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onClearDownloads: () -> Unit,
    onReset: () -> Unit
) {
    var cacheCleared by remember { mutableStateOf(false) }
    var downloadsCleared by remember { mutableStateOf(false) }
    val clearCacheFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        clearCacheFocus.requestFocus()
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = stringResource(R.string.settings_data), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        DownloadToggle(
            title = stringResource(R.string.settings_auto_download_play),
            description = stringResource(R.string.settings_auto_download_play_desc),
            enabled = autoDownloadOnPlay,
            onChange = onAutoDownloadOnPlay
        )
        DownloadToggle(
            title = stringResource(R.string.settings_delete_downloads_after_finish),
            description = stringResource(R.string.settings_delete_downloads_after_finish_desc),
            enabled = deleteDownloadsAfterFinish,
            onChange = onDeleteDownloadsAfterFinish
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TvSecondaryButton(
                onClick = {
                    onClearCache()
                    cacheCleared = true
                },
                modifier = Modifier.focusRequester(clearCacheFocus)
            ) {
                Text(text = stringResource(R.string.settings_clear_cache))
            }
            TvSecondaryButton(
                onClick = {
                    onClearDownloads()
                    downloadsCleared = true
                }
            ) {
                Text(text = stringResource(R.string.settings_clear_downloads))
            }
        }
        if (cacheCleared || downloadsCleared) {
            Text(
                text = when {
                    downloadsCleared -> stringResource(R.string.settings_downloads_cleared)
                    else -> stringResource(R.string.settings_cache_cleared)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = LocalPodTvColors.current.accentHover
            )
        }
        Text(
            text = stringResource(R.string.settings_reset_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = LocalPodTvColors.current.textSecondary
        )
        TvSecondaryButton(onClick = onReset) {
            Text(text = stringResource(R.string.settings_reset))
        }
    }
}

@Composable
private fun DownloadToggle(
    title: String,
    description: String,
    enabled: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = LocalPodTvColors.current.textSecondary, maxLines = 2)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TvTab(label = stringResource(R.string.settings_on), selected = enabled, onClick = { onChange(true) })
            TvTab(label = stringResource(R.string.settings_off), selected = !enabled, onClick = { onChange(false) })
        }
    }
}

@Composable
private fun AboutSettings(versionName: String) {
    Text(text = stringResource(R.string.settings_about), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
    Text(text = stringResource(R.string.settings_about_desc), style = MaterialTheme.typography.bodyLarge, color = LocalPodTvColors.current.textSecondary)
    Text(text = "${stringResource(R.string.settings_version)} $versionName", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
}

@Composable
private fun SeekStepControl(
    label: String,
    value: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Row(verticalAlignment = Alignment.CenterVertically) {
            TvIconButton(onClick = onDecrease) {
                Icon(
                    imageVector = Icons.Outlined.Remove,
                    contentDescription = label,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = "${value}s",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            TvIconButton(onClick = onIncrease) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = label,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
