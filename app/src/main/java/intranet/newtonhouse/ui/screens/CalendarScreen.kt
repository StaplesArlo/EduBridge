package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.data.remote.model.*
import intranet.newtonhouse.ui.theme.*
import intranet.newtonhouse.ui.viewmodel.CalendarViewModel

@Composable
fun CalendarScreen(
    user: User,
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val events by viewModel.events.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var evTitle by remember { mutableStateOf("") }
    var evLocation by remember { mutableStateOf("") }
    var evDate by remember { mutableStateOf("2026-11-15") }

    LaunchedEffect(Unit) { viewModel.loadEvents() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (user.role in listOf(Role.ADMIN, Role.HEAD_OF_DEPARTMENT, Role.TEACHER)) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, WebDivider)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Create Calendar Event", fontWeight = FontWeight.Bold, color = WebCharcoalText)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = evTitle,
                            onValueChange = { evTitle = it },
                            label = { Text("Event Title") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = evDate,
                                onValueChange = { evDate = it },
                                label = { Text("Date (YYYY-MM-DD)") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = evLocation,
                                onValueChange = { evLocation = it },
                                label = { Text("Location") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (evTitle.isNotBlank()) {
                                    viewModel.createEvent(
                                        title = evTitle,
                                        date = "${evDate.trim()}T09:00:00Z",
                                        location = evLocation.ifBlank { "Main Campus" }
                                    )
                                    evTitle = ""; evLocation = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WebTealBrand)
                        ) { Text("Add Event") }
                    }
                }
            }
        }

        if (isLoading) {
            item { LinearProgressIndicator(color = WebTealBrand, modifier = Modifier.fillMaxWidth()) }
        }

        if (error != null) {
            item {
                Surface(color = Color(0xFFFEF2F2), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)) {
                    Text(
                        text = error!!,
                        color = NewtonRed,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (!isLoading && events.isEmpty() && error == null) {
            item {
                Text(
                    "No calendar events yet.",
                    color = WebSlateIcon,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        items(events) { ev ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, WebDivider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = WebTealBrand)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(ev.title, fontWeight = FontWeight.Bold, color = WebCharcoalText)
                        Text(
                            "${ev.eventType ?: "Event"} • ${ev.eventDate.take(10)} ${if (!ev.location.isNullOrBlank()) "@ ${ev.location}" else ""}",
                            fontSize = 12.sp,
                            color = WebTealBrand
                        )
                        if (!ev.subtitle.isNullOrBlank()) {
                            Text(ev.subtitle, fontSize = 12.sp, color = WebSlateIcon)
                        }
                        if (!ev.createdByStaffName.isNullOrBlank()) {
                            Text("Organised by ${ev.createdByStaffName}", fontSize = 11.sp, color = WebSlateIcon)
                        }
                    }
                }
            }
        }
    }
}