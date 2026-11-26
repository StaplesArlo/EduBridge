package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import intranet.newtonhouse.data.remote.dto.MediaDto
import intranet.newtonhouse.ui.theme.*
import intranet.newtonhouse.ui.viewmodel.GalleryViewModel

@Composable
fun GalleryScreen(
    viewModel: GalleryViewModel = hiltViewModel()
) {
    val mediaList by viewModel.mediaList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadMedia()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Media Gallery",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = NewtonNavy
            )
        }

        if (isLoading) {
            item { LinearProgressIndicator(color = WebTealBrand, modifier = Modifier.fillMaxWidth()) }
        }

        if (error != null) {
            item {
                Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = error!!,
                        color = NewtonRed,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (!isLoading && mediaList.isEmpty() && error == null) {
            item {
                Text(
                    "No media in the gallery yet.",
                    fontSize = 13.sp,
                    color = NewtonTextMuted
                )
            }
        }

        items(mediaList) { m ->
            MediaCard(m)
        }
    }
}

@Composable
private fun MediaCard(m: MediaDto) {
    val isImage = m.mediaType.equals("Image", ignoreCase = true) ||
            m.mediaType.equals("Photo", ignoreCase = true)

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(8.dp))
    ) {
        Column {
            if (isImage) {
                AsyncImage(
                    model = m.fileURL,
                    contentDescription = m.description,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(NewtonSlateBg)
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth().height(140.dp).background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.PlayCircleOutline,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = m.description ?: "Untitled",
                    fontWeight = FontWeight.Bold,
                    color = NewtonNavy,
                    fontSize = 16.sp
                )
                Text(
                    text = "Type: ${m.mediaType}",
                    fontSize = 12.sp,
                    color = NewtonTextMuted
                )
            }
        }
    }
}