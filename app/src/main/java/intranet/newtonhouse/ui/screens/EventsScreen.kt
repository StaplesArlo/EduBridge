package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.R
import intranet.newtonhouse.data.remote.dto.EventDto
import intranet.newtonhouse.ui.components.EmptyState
import intranet.newtonhouse.ui.components.ErrorState
import intranet.newtonhouse.ui.components.LoadingState
import intranet.newtonhouse.ui.components.OfflineBanner
import intranet.newtonhouse.ui.theme.*
import intranet.newtonhouse.ui.viewmodel.EventsViewModel
import intranet.newtonhouse.util.EventDateHelper
import intranet.newtonhouse.util.NetworkHelper
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun EventsScreen(
    onOpenEventMap: (EventDto) -> Unit,
    eventsViewModel: EventsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by eventsViewModel.state.collectAsState()

    var shownMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    LaunchedEffect(Unit) {
        eventsViewModel.loadEvents(NetworkHelper.isOnline(context))
    }

    val today = LocalDate.now()

    val eventDates = mutableListOf<LocalDate>()
    for (event in state.events) {
        val date = EventDateHelper.getDate(event.eventDate)
        if (date != null) {
            eventDates.add(date)
        }
    }

    val eventsToShow = mutableListOf<EventDto>()
    for (event in state.events) {
        if (selectedDate != null) {
            if (EventDateHelper.getDate(event.eventDate) == selectedDate) {
                eventsToShow.add(event)
            }
        } else {
            if (EventDateHelper.isUpcoming(event.eventDate, today)) {
                eventsToShow.add(event)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.events_heading),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = NewtonNavy
        )
        Text(
            text = stringResource(R.string.events_subheading),
            fontSize = 12.sp,
            color = NewtonTextMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (state.isOffline) {
            OfflineBanner()
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (state.isLoading) {
            LoadingState()
        } else if (state.errorMessageId != null) {
            ErrorState(
                message = stringResource(state.errorMessageId!!),
                onRetry = { eventsViewModel.loadEvents(NetworkHelper.isOnline(context)) }
            )
        } else {
            MonthCalendar(
                month = shownMonth,
                eventDates = eventDates,
                selectedDate = selectedDate,
                today = today,
                onPreviousMonth = { shownMonth = shownMonth.minusMonths(1) },
                onNextMonth = { shownMonth = shownMonth.plusMonths(1) },
                onDateClicked = { clickedDate ->
                    if (selectedDate == clickedDate) {
                        selectedDate = null
                    } else {
                        selectedDate = clickedDate
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val listHeading = if (selectedDate != null) {
                    stringResource(R.string.events_on_date, selectedDate.toString())
                } else {
                    stringResource(R.string.events_upcoming)
                }

                Text(
                    text = listHeading,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = NewtonTextDark,
                    modifier = Modifier.weight(1f)
                )

                if (selectedDate != null) {
                    TextButton(onClick = { selectedDate = null }) {
                        Text(stringResource(R.string.events_show_all), color = WebTealBrand)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (eventsToShow.isEmpty()) {
                EmptyState(message = stringResource(R.string.events_empty))
            } else {
                for (event in eventsToShow) {
                    EventCard(
                        event = event,
                        onClick = { onOpenEventMap(event) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun MonthCalendar(
    month: YearMonth,
    eventDates: List<LocalDate>,
    selectedDate: LocalDate?,
    today: LocalDate,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateClicked: (LocalDate) -> Unit
) {
    val locale = getCurrentLocale()

    val monthName = month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
    val monthTitle = monthName + " " + month.year

    val firstDayOfMonth = month.atDay(1)
    val emptyBoxesBefore = firstDayOfMonth.dayOfWeek.value - 1
    val daysInMonth = month.lengthOfMonth()
    val totalBoxes = emptyBoxesBefore + daysInMonth
    val numberOfRows = (totalBoxes + 6) / 7

    val weekDays = listOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
        DayOfWeek.SATURDAY,
        DayOfWeek.SUNDAY
    )

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, NewtonBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("events_calendar")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onPreviousMonth() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.events_previous_month),
                        tint = WebTealBrand
                    )
                }
                Text(
                    text = monthTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = NewtonNavy,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onNextMonth() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.events_next_month),
                        tint = WebTealBrand
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                for (day in weekDays) {
                    Text(
                        text = day.getDisplayName(TextStyle.SHORT, locale),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NewtonTextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            for (row in 0 until numberOfRows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (column in 0 until 7) {
                        val dayNumber = (row * 7) + column - emptyBoxesBefore + 1

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (dayNumber >= 1 && dayNumber <= daysInMonth) {
                                val date = month.atDay(dayNumber)
                                CalendarDayBox(
                                    dayNumber = dayNumber,
                                    hasEvent = eventDates.contains(date),
                                    isSelected = date == selectedDate,
                                    isToday = date == today,
                                    onClick = { onDateClicked(date) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarDayBox(
    dayNumber: Int,
    hasEvent: Boolean,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    var backgroundColor = Color.Transparent
    var textColor = NewtonTextDark

    if (isToday) {
        backgroundColor = WebActiveItemBg
        textColor = WebTealBrand
    }
    if (isSelected) {
        backgroundColor = WebTealBrand
        textColor = Color.White
    }

    Column(
        modifier = Modifier
            .padding(2.dp)
            .fillMaxSize()
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = dayNumber.toString(),
            fontSize = 13.sp,
            fontWeight = if (hasEvent) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
        if (hasEvent) {
            val dotColor = if (isSelected) Color.White else NewtonAmber
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@Composable
fun EventCard(
    event: EventDto,
    onClick: () -> Unit
) {
    val locale = getCurrentLocale()
    val date = EventDateHelper.getDate(event.eventDate)
    val time = EventDateHelper.getTime(event.eventDate)

    var dayText = "?"
    var monthText = ""
    if (date != null) {
        dayText = date.dayOfMonth.toString()
        monthText = date.month.getDisplayName(TextStyle.SHORT, locale)
    }

    val timeText = if (time != null) time else stringResource(R.string.events_all_day)

    var locationText = stringResource(R.string.events_location_tbc)
    val eventLocation = event.location
    if (eventLocation != null && eventLocation.isNotBlank()) {
        locationText = eventLocation
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, NewtonBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("event_card")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(getEventColor(event.color)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(dayText, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text(monthText, color = Color.White, fontSize = 11.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = NewtonTextDark,
                    maxLines = 2
                )
                val eventSubtitle = event.subtitle
                if (eventSubtitle != null && eventSubtitle.isNotBlank()) {
                    Text(
                        text = eventSubtitle,
                        fontSize = 12.sp,
                        color = NewtonTextMuted,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = null,
                        tint = NewtonTextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(timeText, fontSize = 12.sp, color = NewtonTextMuted)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Place,
                        contentDescription = null,
                        tint = NewtonTealPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(locationText, fontSize = 12.sp, color = NewtonTealPrimary, maxLines = 1)
                }
            }

            Text(
                text = stringResource(R.string.events_view_map),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = WebTealBrand
            )
        }
    }
}

@Composable
fun getCurrentLocale(): Locale {
    val configuration = LocalConfiguration.current
    if (configuration.locales.isEmpty) {
        return Locale.getDefault()
    }
    return configuration.locales.get(0)
}

fun getEventColor(colorText: String?): Color {
    if (colorText.isNullOrBlank()) {
        return NewtonTealPrimary
    }

    return try {
        Color(android.graphics.Color.parseColor(colorText))
    } catch (e: Exception) {
        NewtonTealPrimary
    }
}
