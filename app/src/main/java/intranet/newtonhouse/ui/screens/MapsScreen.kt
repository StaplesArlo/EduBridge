package intranet.newtonhouse.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.ui.theme.*
import intranet.newtonhouse.ui.viewmodel.LocationsViewModel

@Composable
fun MapsScreen(
    viewModel: LocationsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val locations by viewModel.locations.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadLocations()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Campus Map",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = WebCharcoalText
            )
            Text(
                "Tap a location to open in Google Maps",
                fontSize = 12.sp,
                color = WebSlateIcon
            )
            Spacer(modifier = Modifier.height(8.dp))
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

        if (!isLoading && locations.isEmpty() && error == null) {
            item {
                Text(
                    "No locations available.",
                    color = WebSlateIcon,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        items(locations) { loc ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, WebDivider),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (!loc.mapURL.isNullOrBlank()) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(loc.mapURL)))
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = WebTealBrand
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            loc.name,
                            fontWeight = FontWeight.Bold,
                            color = WebCharcoalText
                        )
                        Text(
                            loc.description ?: "Campus Facility",
                            fontSize = 12.sp,
                            color = WebSlateIcon
                        )
                    }
                }
            }
        }
    }
}