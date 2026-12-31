package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.ui.strings.AppStrings
import com.example.ui.viewmodel.AppUpdateUiState
import com.example.update.DownloadState
import java.util.Locale

@Composable
fun UpdateAvailableDialog(
    updateState: AppUpdateUiState,
    lang: AppLanguage,
    onStartDownloadOrInstall: () -> Unit,
    onOpenSettingsForPermission: () -> Unit,
    onOpenInBrowser: () -> Unit,
    onDismiss: () -> Unit
) {
    val info = updateState.availableRelease ?: return
    val downloadState = updateState.downloadState
    val isDownloading = downloadState is DownloadState.Downloading
    val isReady = downloadState is DownloadState.ReadyToInstall
    val isError = downloadState is DownloadState.Error
    val hasApk = !info.apkDownloadUrl.isNullOrBlank()

    AlertDialog(
        onDismissRequest = {
            if (!isDownloading) onDismiss()
        },
        icon = {
            Icon(
                painter = painterResource(id = R.drawable.ic_system_update),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = AppStrings.updateAvailableTitle(lang),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    val sizeText = if (info.apkSizeBytes > 0L) {
                        val mb = info.apkSizeBytes / (1024.0 * 1024.0)
                        " • ${String.format(Locale.US, "%.1f MB", mb)}"
                    } else {
                        ""
                    }
                    Text(
                        text = AppStrings.versionChangeLabel(
                            current = BuildConfig.VERSION_NAME,
                            target = info.versionName,
                            lang = lang
                        ) + sizeText,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                if (info.releaseNotes.isNotBlank()) {
                    Text(
                        text = AppStrings.releaseNotesTitle(lang),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = info.releaseNotes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else if (!hasApk) {
                    Text(
                        text = AppStrings.noApkAssetNote(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (downloadState is DownloadState.Downloading) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = AppStrings.downloadingUpdate(downloadState.progressPercent, lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    if (downloadState.progressPercent in 0..100) {
                        LinearProgressIndicator(
                            progress = { downloadState.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                } else if (updateState.needsInstallPermission) {
                    Text(
                        text = AppStrings.installPermissionPrompt(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                } else if (isReady) {
                    Text(
                        text = AppStrings.readyToInstallLabel(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else if (isError) {
                    Text(
                        text = AppStrings.updateDownloadErrorStatus(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            when {
                isDownloading -> Unit
                updateState.needsInstallPermission -> {
                    Button(
                        onClick = onOpenSettingsForPermission,
                        modifier = Modifier.testTag("update_open_settings_button")
                    ) {
                        Text(AppStrings.openSettingsButton(lang))
                    }
                }
                !hasApk -> {
                    Button(
                        onClick = onOpenInBrowser,
                        modifier = Modifier.testTag("update_browser_button")
                    ) {
                        Text(AppStrings.openInBrowserButton(lang))
                    }
                }
                isReady -> {
                    Button(
                        onClick = onStartDownloadOrInstall,
                        modifier = Modifier.testTag("update_install_button")
                    ) {
                        Text(AppStrings.installUpdateButton(lang))
                    }
                }
                else -> {
                    Button(
                        onClick = onStartDownloadOrInstall,
                        modifier = Modifier.testTag("update_now_button")
                    ) {
                        Text(AppStrings.updateNowButton(lang))
                    }
                }
            }
        },
        dismissButton = {
            if (!isDownloading) {
                if (isError && hasApk) {
                    TextButton(
                        onClick = onOpenInBrowser,
                        modifier = Modifier.testTag("update_browser_fallback_button")
                    ) {
                        Text(AppStrings.openInBrowserButton(lang))
                    }
                } else {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("update_later_button")
                    ) {
                        Text(AppStrings.laterButton(lang))
                    }
                }
            }
        }
    )
}
