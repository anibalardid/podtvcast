package com.podtvcast.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import com.podtvcast.app.R
import com.podtvcast.app.data.db.DownloadEntity
import com.podtvcast.app.data.db.DownloadStatus

@Composable
fun DownloadActionButton(
    download: DownloadEntity?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvIconButton(
        onClick = onClick,
        enabled = download?.status != DownloadStatus.DOWNLOADING,
        modifier = modifier
    ) {
        when (download?.status) {
            DownloadStatus.DOWNLOADED -> Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = stringResource(R.string.download_delete),
                modifier = Modifier.size(22.dp)
            )
            DownloadStatus.FAILED -> Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = stringResource(R.string.download_retry),
                modifier = Modifier.size(22.dp)
            )
            DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> CircularSpinner(size = 20.dp)
            else -> Icon(
                imageVector = Icons.Outlined.FileDownload,
                contentDescription = stringResource(R.string.action_download),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
