package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.repository.YouTubeSong
import com.example.ui.MainViewModel
import java.io.File
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelCheckIcon
import com.example.ui.components.PixelDownloadIcon
import com.example.ui.components.PixelIconButton
import com.example.ui.components.PixelPlayIcon
import com.example.ui.components.PixelSearchIcon
import com.example.ui.components.PixelYouTubeIcon
import com.example.ui.components.pureMonochromeColorFilter
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

@Composable
fun YouTubeSearchScreen(
    mainViewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<YouTubeSong>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var loadingSongUrl by remember { mutableStateOf<String?>(null) }
    var hasSearched by remember { mutableStateOf(false) }

    // Selection & Auto-download state
    var autoDownloadOnPlay by remember { mutableStateOf(true) }
    var isSelectionMode by remember { mutableStateOf(false) }
    val selectedSongUrls = remember { mutableStateMapOf<String, Boolean>() }
    val downloadingUrls = remember { mutableStateMapOf<String, Boolean>() }

    // Batch download progress state
    var isBatchDownloading by remember { mutableStateOf(false) }
    var batchProgress by remember { mutableStateOf(0 to 0) }

    // Offline downloaded tracks keyed by deterministic track id from database
    val offlineTracksById = remember(uiState.allTracks) {
        uiState.allTracks
            .filter {
                it.isOfflineAvailable &&
                    !it.offlineFilePath.isNullOrBlank() &&
                    File(it.offlineFilePath).exists()
            }
            .associateBy { it.id }
    }

    fun isSongDownloaded(song: YouTubeSong): Boolean {
        return mainViewModel.ytTrackId(song.url) in offlineTracksById
    }

    fun performSearch() {
        if (searchQuery.isBlank()) return
        keyboardController?.hide()
        isLoading = true
        hasSearched = true
        selectedSongUrls.clear()
        scope.launch {
            val results = mainViewModel.searchYouTubeSongs(searchQuery)
            searchResults = results
            isLoading = false
        }
    }

    fun downloadSingle(song: YouTubeSong) {
        downloadingUrls[song.url] = true
        mainViewModel.downloadYouTubeSong(song) {
            downloadingUrls.remove(song.url)
        }
    }

    fun startBatchDownload() {
        val selectedSongs = searchResults.filter { selectedSongUrls[it.url] == true }
        if (selectedSongs.isEmpty()) return

        isBatchDownloading = true
        batchProgress = 0 to selectedSongs.size
        selectedSongs.forEach { downloadingUrls[it.url] = true }

        mainViewModel.downloadMultipleYouTubeSongs(
            songs = selectedSongs,
            onProgress = { current, total ->
                batchProgress = current to total
            },
            onFinished = {
                isBatchDownloading = false
                selectedSongs.forEach { downloadingUrls.remove(it.url) }
                selectedSongUrls.clear()
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        // Search Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                placeholder = {
                    Text(
                        text = "بحث عن فيديوهات أو أغانٍ...",
                        color = colors.mutedText,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (colors.isPureDark) colors.onAccent else colors.cyan,
                    unfocusedBorderColor = colors.border,
                    focusedContainerColor = if (colors.isPureDark) PureBlack else colors.surfaceCard,
                    unfocusedContainerColor = if (colors.isPureDark) PureBlack else colors.surfaceCard,
                    focusedTextColor = colors.ink,
                    unfocusedTextColor = colors.ink
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { performSearch() })
            )

            PixelIconButton(
                contentDescription = "Search",
                onClick = { performSearch() },
                size = 52.dp,
                containerColor = colors.cyanLight,
                iconTint = colors.ink,
                iconContent = { tint ->
                    PixelSearchIcon(tint = tint, modifier = Modifier.size(24.dp))
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Options & Selection Controls Bar
        PixelCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = if (colors.isPureDark) PureBlack else colors.surfaceCard,
            borderColor = colors.border,
            borderWidth = 1.5.dp,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Switch(
                        checked = autoDownloadOnPlay,
                        onCheckedChange = { autoDownloadOnPlay = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = if (colors.isPureDark) PureBlack else colors.ink,
                            checkedTrackColor = if (colors.isPureDark) PureWhite else colors.cyan,
                            uncheckedThumbColor = colors.mutedText,
                            uncheckedTrackColor = colors.folderSurface
                        ),
                        modifier = Modifier.size(width = 44.dp, height = 28.dp)
                    )
                    Text(
                        text = stringResource(R.string.yt_auto_download_toggle),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink
                    )
                }

                if (searchResults.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelectionMode) colors.cyanLight else colors.folderSurface)
                                .border(1.5.dp, colors.border, RoundedCornerShape(8.dp))
                                .clickable {
                                    isSelectionMode = !isSelectionMode
                                    if (!isSelectionMode) selectedSongUrls.clear()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isSelectionMode) "إلغاء التحديد" else "اختيار وتنزيل",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.ink
                            )
                        }
                    }
                }
            }
        }

        // Selection Action Bar
        AnimatedVisibility(
            visible = isSelectionMode && searchResults.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                PixelCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = colors.cyanLight,
                    borderColor = colors.border,
                    borderWidth = 1.8.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    val selectedCount = selectedSongUrls.values.count { it }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val allSelected = searchResults.isNotEmpty() && searchResults.all { selectedSongUrls[it.url] == true }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.creamSurface)
                                    .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (allSelected) {
                                            selectedSongUrls.clear()
                                        } else {
                                            searchResults.forEach { selectedSongUrls[it.url] = true }
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (allSelected) stringResource(R.string.yt_deselect_all) else stringResource(R.string.yt_select_all),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.ink,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = "محدد: $selectedCount",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.ink
                            )
                        }

                        PixelButton(
                            text = "تحميل المحدد ($selectedCount)",
                            onClick = { startBatchDownload() },
                            enabled = selectedCount > 0 && !isBatchDownloading,
                            containerColor = if (colors.isPureDark) PureWhite else colors.cyan,
                            contentColor = if (colors.isPureDark) PureBlack else colors.onAccent
                        )
                    }
                }
            }
        }

        // Batch Download Active Progress Banner
        AnimatedVisibility(visible = isBatchDownloading) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                PixelCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (colors.isPureDark) PureBlack else colors.surfaceCard,
                    borderColor = colors.cyan,
                    borderWidth = 2.dp,
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.yt_downloading_progress, batchProgress.first, batchProgress.second),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.ink
                            )
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = colors.cyan,
                                strokeWidth = 2.dp
                            )
                        }
                        LinearProgressIndicator(
                            progress = {
                                if (batchProgress.second > 0) {
                                    batchProgress.first.toFloat() / batchProgress.second.toFloat()
                                } else 0f
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = colors.cyan,
                            trackColor = colors.border
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main Content Area
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        color = if (colors.isPureDark) colors.onAccent else colors.cyan,
                        strokeWidth = 3.dp
                    )
                    Text(
                        text = "جاري البحث في يوتيوب...",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.mutedText
                    )
                }
            }
        } else if (searchResults.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.cyanLight)
                            .border(2.dp, colors.border, RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelYouTubeIcon(
                            tint = if (colors.isPureDark) colors.onAccent else colors.ink,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Text(
                        text = if (hasSearched) "لم يتم العثور على نتائج" else "موسيقى وفيديوهات يوتيوب",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (hasSearched) {
                            "جرّب كلمات بحث أخرى للعثور على الفيديو أو الأغنية"
                        } else {
                            "ابحث عن أي فيديو أو أغنية للاستماع المباشر أو تحديدها وتحميلها تلقائياً للاستماع أوفلاين بدون إنترنت"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.mutedText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(searchResults, key = { it.url }) { song ->
                    val isSongPlaying = loadingSongUrl == song.url
                    val isSongDownloading = downloadingUrls[song.url] == true
                    val isDownloaded = isSongDownloaded(song)
                    val isChecked = selectedSongUrls[song.url] == true

                    PixelCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = if (colors.isPureDark) PureBlack else colors.surfaceCard,
                        borderColor = if (isChecked) colors.cyan else colors.border,
                        borderWidth = if (isChecked) 2.5.dp else 2.dp,
                        contentPadding = PaddingValues(10.dp),
                        onClick = {
                            if (isSelectionMode) {
                                selectedSongUrls[song.url] = !isChecked
                            } else if (!isSongPlaying) {
                                val existingOffline = offlineTracksById[mainViewModel.ytTrackId(song.url)]
                                if (existingOffline != null) {
                                    mainViewModel.playTrackFromList(existingOffline, uiState.allTracks)
                                } else {
                                    loadingSongUrl = song.url
                                    scope.launch {
                                        val streamUrl = mainViewModel.resolveYouTubeStreamUrl(song.url)
                                        loadingSongUrl = null
                                        if (streamUrl != null) {
                                            mainViewModel.playYouTubeSong(
                                                song = song,
                                                streamUrl = streamUrl,
                                                autoDownloadOffline = autoDownloadOnPlay
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Checkbox for Selection Mode
                            if (isSelectionMode) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { selectedSongUrls[song.url] = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = if (colors.isPureDark) PureWhite else colors.cyan,
                                        uncheckedColor = colors.border,
                                        checkmarkColor = if (colors.isPureDark) PureBlack else colors.onAccent
                                    ),
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }

                            // Thumbnail with Play / Spinner Overlay
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.5.dp, colors.border, RoundedCornerShape(8.dp))
                                    .background(colors.shadow),
                                contentAlignment = Alignment.Center
                            ) {
                                if (song.thumbnailUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = song.thumbnailUrl,
                                        contentDescription = song.title,
                                        contentScale = ContentScale.Crop,
                                        colorFilter = if (colors.isPureDark) pureMonochromeColorFilter() else null,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                if (isSongPlaying) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(colors.ink.copy(alpha = 0.5f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = colors.onAccent,
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(colors.ink.copy(alpha = 0.55f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        PixelPlayIcon(
                                            tint = colors.onAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Title & Artist
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = song.uploader,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (isDownloaded) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(colors.cyanLight)
                                                .border(1.dp, colors.cyan, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "محفوظ أوفلاين",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                fontWeight = FontWeight.Bold,
                                                color = colors.ink
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Direct Download Button / Downloaded Icon Status
                            Box(
                                modifier = Modifier.size(42.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isSongDownloading -> {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = colors.cyan,
                                            strokeWidth = 2.5.dp
                                        )
                                    }
                                    isDownloaded -> {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(colors.cyanLight)
                                                .border(1.5.dp, colors.border, RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            PixelCheckIcon(
                                                tint = colors.ink,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    else -> {
                                        PixelIconButton(
                                            contentDescription = "Download",
                                            onClick = { downloadSingle(song) },
                                            size = 38.dp,
                                            containerColor = colors.creamSurface,
                                            iconTint = colors.ink,
                                            iconContent = { tint ->
                                                PixelDownloadIcon(
                                                    tint = tint,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
