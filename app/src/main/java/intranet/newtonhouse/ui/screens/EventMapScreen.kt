package intranet.newtonhouse.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import intranet.newtonhouse.R
import intranet.newtonhouse.data.remote.dto.EventDto
import intranet.newtonhouse.ui.components.EmptyState
import intranet.newtonhouse.ui.components.OfflineBanner
import intranet.newtonhouse.ui.theme.*
import intranet.newtonhouse.util.EventDateHelper
import intranet.newtonhouse.util.NetworkHelper

const val SCHOOL_ADDRESS = "Newton House School, 118 CR Swart Drive, Boskruin, Randburg"

fun getMapSearchText(event: EventDto): String {
    val location = event.location
    if (location.isNullOrBlank()) {
        return SCHOOL_ADDRESS
    }
    return location + ", " + SCHOOL_ADDRESS
}

@Composable
fun EventMapScreen(event: EventDto?) {
    val context = LocalContext.current

    if (event == null) {
        EmptyState(message = stringResource(R.string.events_no_event_selected))
        return
    }

    val isOnline = NetworkHelper.isOnline(context)
    val mapSearchText = getMapSearchText(event)
    val mapUrl = "https://maps.google.com/maps?q=" + Uri.encode(mapSearchText) + "&z=17&output=embed"

    val date = EventDateHelper.getDate(event.eventDate)
    val time = EventDateHelper.getTime(event.eventDate)

    var dateText = event.eventDate
    if (date != null) {
        dateText = date.toString()
    }

    val timeText = if (time != null) time else stringResource(R.string.events_all_day)

    var locationText = stringResource(R.string.events_location_tbc)
    val eventLocation = event.location
    if (eventLocation != null && eventLocation.isNotBlank()) {
        locationText = eventLocation
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, NewtonBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = event.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = NewtonNavy
                )
                val eventSubtitle = event.subtitle
                if (eventSubtitle != null && eventSubtitle.isNotBlank()) {
                    Text(
                        text = eventSubtitle,
                        fontSize = 13.sp,
                        color = NewtonTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                EventDetailRow(icon = Icons.Outlined.CalendarMonth, text = dateText)
                EventDetailRow(icon = Icons.Outlined.AccessTime, text = timeText)
                EventDetailRow(icon = Icons.Outlined.Place, text = locationText)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isOnline) {
            AndroidView(
                factory = { viewContext ->
                    val webView = WebView(viewContext)
                    webView.settings.javaScriptEnabled = true
                    webView.webViewClient = WebViewClient()
                    webView.loadUrl(mapUrl)
                    webView
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("event_map")
            )
        } else {
            OfflineBanner()
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.events_map_offline),
                fontSize = 12.sp,
                color = NewtonTextMuted
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val mapsIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(mapSearchText)))
                try {
                    context.startActivity(mapsIntent)
                } catch (e: ActivityNotFoundException) {
                    val browserIntent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(mapSearchText))
                    )
                    try {
                        context.startActivity(browserIntent)
                    } catch (e2: ActivityNotFoundException) {
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = NewtonNavy),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Outlined.Map, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.maps_open))
        }
    }
}

@Composable
fun EventDetailRow(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NewtonTealPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontSize = 13.sp, color = NewtonTextDark)
    }
}
