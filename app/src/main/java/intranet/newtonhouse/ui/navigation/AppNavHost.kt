package intranet.newtonhouse.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import intranet.newtonhouse.R
import intranet.newtonhouse.data.remote.dto.EventDto

import intranet.newtonhouse.data.remote.model.*
import intranet.newtonhouse.ui.screens.*
import intranet.newtonhouse.ui.viewmodel.AppPreferencesViewModel
import intranet.newtonhouse.ui.viewmodel.DashboardViewModel

private data class NavItem(
    val route: String,
    @StringRes val labelId: Int,
    val icon: ImageVector,
    val allowedRoles: Set<Role>
)

private val navItems = listOf(
    NavItem("dashboard", R.string.nav_home, Icons.Outlined.Home,
        setOf(Role.ADMIN, Role.TEACHER, Role.HEAD_OF_DEPARTMENT, Role.PARENT, Role.STUDENT)),
    NavItem("academic", R.string.nav_academics, Icons.Outlined.School,
        setOf(Role.ADMIN, Role.TEACHER, Role.HEAD_OF_DEPARTMENT, Role.PARENT, Role.STUDENT)),
    NavItem("notices", R.string.notices_title, Icons.Outlined.Notifications,
        setOf(Role.ADMIN, Role.TEACHER, Role.HEAD_OF_DEPARTMENT, Role.PARENT, Role.STUDENT)),
    NavItem("contacts", R.string.contacts_directory, Icons.Outlined.ContactPage,
        setOf(Role.ADMIN, Role.TEACHER, Role.HEAD_OF_DEPARTMENT, Role.PARENT, Role.STUDENT)),
    NavItem("payments", R.string.invoices_and_fees, Icons.Outlined.CreditCard,
        setOf(Role.ADMIN, Role.PARENT)),
    NavItem("settings", R.string.nav_settings, Icons.Outlined.Settings,
        setOf(Role.ADMIN, Role.TEACHER, Role.HEAD_OF_DEPARTMENT, Role.PARENT, Role.STUDENT))
)

// Pages opened from the top bar or from another page, not from the bottom bar.
private val otherPageTitles = mapOf(
    "events" to R.string.calendar_title,
    "eventMap" to R.string.maps_title,
    "progress" to R.string.progress_title,
    "language" to R.string.language_title
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(
    user: User,
    onLogout: () -> Unit,
    // Keyed by user, because this one outlives sign-out. Each user gets their own instance,
    // so nobody sees the dashboard of whoever was logged in before them.
    dashboardViewModel: DashboardViewModel = hiltViewModel(key = "dashboard-${user.id}"),
    // Created here, outside the NavHost, so it is the same instance MainActivity
    // reads the language from. Inside a destination, hiltViewModel() returns a new one.
    appPreferencesViewModel: AppPreferencesViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val dashboardState by dashboardViewModel.state.collectAsState()
    val selectedChild = dashboardState.children.firstOrNull { it.id == dashboardState.selectedChildId }

    val visibleItems = navItems.filter { user.role in it.allowedRoles }
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "dashboard"
    val currentTitleId = navItems.find { it.route == currentRoute }?.labelId
        ?: otherPageTitles[currentRoute]
        ?: R.string.nav_home
    var selectedEvent by remember { mutableStateOf<EventDto?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(currentTitleId)) },
                actions = {
                    IconButton(onClick = { navController.navigate("events") { launchSingleTop = true } }) {
                        Icon(
                            Icons.Outlined.CalendarMonth,
                            contentDescription = stringResource(R.string.calendar_title)
                        )
                    }
                    if (user.role == Role.STUDENT || user.role == Role.PARENT) {
                        IconButton(onClick = { navController.navigate("progress") { launchSingleTop = true } }) {
                            Icon(
                                Icons.Outlined.BarChart,
                                contentDescription = stringResource(R.string.progress_title)
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                visibleItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            if (item.route == "dashboard") {
                                // Restoring saved state here would bring back the last page instead.
                                navController.popBackStack("dashboard", inclusive = false)
                            } else {
                                navController.navigate(item.route) {
                                    popUpTo("dashboard") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = stringResource(item.labelId)) },
                        label = { Text(stringResource(item.labelId)) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(padding)
        ) {
            composable("dashboard") {
                RoleBasedDashboardScreen(
                    user = user,
                    state = dashboardState,
                    selectedChild = selectedChild,
                    onSelectChild = { dashboardViewModel.selectChild(it.id) },
                    onNavigate = { route -> navController.navigate(route) }
                )
            }

            composable("academic") {
                AcademicScreen(
                    user = user,
                    studentId = selectedChild?.id ?: 0
                )
            }

            composable("notices") {
                NoticesScreen(
                    user = user,
                    noticesViewModel = hiltViewModel()
                )
            }

            composable("contacts") {
                ContactsScreen()
            }

            composable("payments") {
                PaymentsScreen(studentId = selectedChild?.id ?: 0)
            }
            composable("enrolment") {
                EnrolmentScreen(
                    onSuccess = {
                        dashboardViewModel.loadDashboard()
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("settings") {
                SettingsScreen(
                    user = user,
                    ttsEnabled = false,
                    onToggleTts = {},
                    onLogout = onLogout,
                    onOpenLanguage = { navController.navigate("language") },
                    appPreferencesViewModel = appPreferencesViewModel
                )
            }

            composable("language") {
                LanguageScreen(appPreferencesViewModel = appPreferencesViewModel)
            }

            composable("events") {
                EventsScreen(
                    onOpenEventMap = { event ->
                        selectedEvent = event
                        navController.navigate("eventMap")
                    }
                )
            }

            composable("eventMap") {
                EventMapScreen(event = selectedEvent)
            }

            composable("progress") {
                ProgressScreen(studentId = selectedChild?.id ?: 0)
            }
        }
    }
}

