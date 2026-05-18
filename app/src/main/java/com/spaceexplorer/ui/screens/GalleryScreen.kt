package com.spaceexplorer.ui.screens

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import androidx.navigation.NavController
import com.spaceexplorer.ui.theme.*
import com.spaceexplorer.ui.viewmodel.GalleryViewModel
import com.spaceexplorer.ui.viewmodel.NasaImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    navController: NavController,
    viewModel: GalleryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // ExoPlayer — tworzony raz i zwalniany gdy ekran znika
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            // Publiczne wideo NASA (domena publiczna) strumieniowane przez internet
            // Aby użyć lokalnego pliku zamiast: umieść space_video.mp4 w res/raw/
            // i zmień URL na: "android.resource://${context.packageName}/${R.raw.space_video}"
            val videoUri = android.net.Uri.parse(
                "https://svs.gsfc.nasa.gov/vis/a000000/a004900/a004906/SDO_AIA_171_2012.mp4"
            )
            setMediaItem(MediaItem.fromUri(videoUri))
            prepare()
            playWhenReady = false
            repeatMode = ExoPlayer.REPEAT_MODE_ONE
        }
    }

    // zwolnij ExoPlayer gdy composable opuszcza kompozycję
    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Galeria Kosmosu", color = PrimaryText, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        bottomBar = { SpaceBottomNav(navController) },
        containerColor = DarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // ── SEKCJA VIDEO ──────────────────────────────────────────
            Text(
                text = "Film o Kosmosie",
                style = MaterialTheme.typography.titleMedium,
                color = CyanAccent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // AndroidView = most między Compose a starym systemem View
            // PlayerView to widok ExoPlayer, nie ma jeszcze natywnego Compose odpowiednika
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = true  // pokaż przyciski play/pause/seek
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── SEKCJA ZDJEC ──────────────────────────────────────────
            Text(
                text = "Zdjecia NASA (${uiState.images.size})",
                style = MaterialTheme.typography.titleMedium,
                color = CyanAccent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // LazyVerticalGrid = siatka z leniwym renderowaniem (jak LazyColumn ale 2D)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),  // 3 kolumny
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(uiState.images) { image ->
                    NasaThumbnail(
                        image = image,
                        onClick = { viewModel.onImageClick(image) }
                    )
                }
            }
        }
    }

    // ── DIALOG PELNOEKRANOWY ────────────────────────────────────────
    uiState.selectedImage?.let { image ->
        Dialog(
            onDismissRequest = { viewModel.onDismissImage() },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                // pelnoekranowy podglad zdjecia
                AsyncImage(
                    // ladujemy wersje z wyzszej rozdzielczosci (bez ~thumb)
                    model = image.url.replace("~thumb", "~orig"),
                    contentDescription = image.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center)
                )

                // przycisk zamkniecia
                IconButton(
                    onClick = { viewModel.onDismissImage() },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Zamknij",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // tytul zdjecia na dole
                Text(
                    text = image.title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(24.dp)
                        .background(
                            Color.Black.copy(alpha = 0.6f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun NasaThumbnail(image: NasaImage, onClick: () -> Unit) {
    // SubcomposeAsyncImage daje kontrole nad stanami: ladowanie / blad / sukces
    SubcomposeAsyncImage(
        model = image.url,
        contentDescription = image.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .aspectRatio(1f)          // kwadratowa miniatura
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        loading = {
            // placeholder gdy obraz sie laduje
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CardBackground),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = CyanAccent,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            }
        },
        error = {
            // gdy URL nie dziala — pokazuje ciemny kwadrat z napisem
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SurfaceColor),
                contentAlignment = Alignment.Center
            ) {
                Text("NASA", color = SecondaryText, style = MaterialTheme.typography.labelSmall)
            }
        }
    )
}
