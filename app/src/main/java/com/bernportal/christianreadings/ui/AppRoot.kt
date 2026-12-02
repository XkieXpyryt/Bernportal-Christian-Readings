@file:OptIn(ExperimentalMaterial3Api::class)

package com.bernportal.christianreadings.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bernportal.christianreadings.R
import com.bernportal.christianreadings.util.Net
import kotlinx.coroutines.launch

data class MenuItem(val route: String, val label: String, val icon: ImageVector)

val sideMenu = listOf(
    MenuItem("home", "Home Dashboard", Icons.Filled.Home), MenuItem("profile", "My Birth Profile", Icons.Filled.Person),
    MenuItem("scripture", "Bible & Declarations", Icons.Filled.MenuBook), MenuItem("numerology", "Numerology", Icons.Filled.Tag),
    MenuItem("astrology", "Astrology", Icons.Filled.Public), MenuItem("chart", "Birth Chart Wheel", Icons.Filled.TrackChanges),
    MenuItem("chinese", "Chinese Astrology & Lo Shu", Icons.Filled.Pets), MenuItem("spiritual", "Spiritual Guide", Icons.Filled.SelfImprovement),
    MenuItem("reading", "My Life Blueprint", Icons.Filled.AutoAwesome), MenuItem("journey", "Life Path Journey Map", Icons.Filled.Timeline),
    MenuItem("year/2027", "2027 Life Guide", Icons.Filled.CalendarMonth), MenuItem("year/2028", "2028 Life Guide", Icons.Filled.CalendarMonth),
    MenuItem("years", "Monthly Guide (Dec 2026–2028)", Icons.Filled.DateRange), MenuItem("daily", "Daily Guide", Icons.Filled.WbSunny),
    MenuItem("relationships", "Relationships", Icons.Filled.Favorite), MenuItem("career", "Career & Purpose", Icons.Filled.Work),
    MenuItem("names", "Name Analysis", Icons.Filled.Badge), MenuItem("personal", "Personal Numbers", Icons.Filled.Dialpad),
    MenuItem("compat", "Compatibility", Icons.Filled.People), MenuItem("journal", "Journal", Icons.Filled.EditNote),
    MenuItem("history", "Reading History & Saved", Icons.Filled.History), MenuItem("calendar", "Cosmic & Prophetic Calendar", Icons.Filled.Event),
    MenuItem("library", "Knowledge Library", Icons.Filled.LocalLibrary), MenuItem("ai", "AI Life Guide", Icons.Filled.Psychology),
    MenuItem("reports", "Reports (PDF)", Icons.Filled.PictureAsPdf), MenuItem("achievements", "Growth Journey", Icons.Filled.EmojiEvents),
    MenuItem("settings", "Settings", Icons.Filled.Settings), MenuItem("privacy", "Privacy", Icons.Filled.Lock), MenuItem("about", "About Bernportal", Icons.Filled.Info)
)

val tabs = listOf("home" to "Home", "reading" to "My Reading", "years" to "2027/2028", "journal" to "Journal", "ai" to "AI Guide")

@Composable
fun AppRoot(vm: AppVm) {
    val s = vm.settings
    when {
        !vm.introDone -> IntroScreen(vm.settings.ambientSound, !s.lowPerformance) { vm.introDone = true }
        !vm.unlocked -> LockScreen(vm)
        vm.profile?.isComplete != true -> CosmicBackground(s.animations) { Onboarding(vm, null) { } }
        else -> MainShell(vm)
    }
}

@Composable
fun MainShell(vm: AppVm) {
    val nav = rememberNavController()
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: "home"
    val ctx = LocalContext.current
    val online = remember(route) { Net.online(ctx) }
    LaunchedEffect(route) { vm.visit(entry?.arguments?.getString("y")?.let { "year$it" } ?: route) }

    ModalNavigationDrawer(drawerState = drawer, drawerContent = {
        ModalDrawerSheet(drawerContainerColor = BP.Midnight) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.ic_main), null, Modifier.size(56.dp))
                    Spacer(Modifier.width(12.dp))
                    Column { Text("Bernportal", color = BP.Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp); Text("Christian Readings 2027/2028", color = BP.Champagne, fontSize = 12.sp) }
                }
                HorizontalDivider(color = BP.Gold.copy(alpha = 0.3f))
                sideMenu.forEach { m ->
                    NavigationDrawerItem(
                        label = { Text(m.label) }, icon = { Icon(m.icon, null, tint = BP.Gold) }, selected = route == m.route,
                        onClick = { scope.launch { drawer.close() }; go(nav, m.route) },
                        modifier = Modifier.padding(horizontal = 8.dp),
                        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent, selectedContainerColor = BP.Royal, unselectedTextColor = BP.Celestial, selectedTextColor = BP.Gold)
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column {
                    TopAppBar(
                        title = { Text(sideMenu.firstOrNull { it.route == route }?.label ?: titleFor(route), color = BP.Gold, fontWeight = FontWeight.Bold, maxLines = 1) },
                        navigationIcon = { IconButton(onClick = { scope.launch { drawer.open() } }) { Icon(Icons.Filled.Menu, "Menu", tint = BP.Gold) } },
                        actions = {
                            StatusPill(if (online) "AI available" else "Offline", if (online) BP.Teal else Color(0xFFFFB74D))
                            IconButton(onClick = { go(nav, "library") }) { Icon(Icons.Filled.Search, "Search", tint = BP.Gold) }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = BP.Night)
                    )
                    val idx = tabs.indexOfFirst { it.first == route }
                    if (idx >= 0) {
                        ScrollableTabRow(selectedTabIndex = idx, containerColor = BP.Night, contentColor = BP.Gold, edgePadding = 8.dp) {
                            tabs.forEachIndexed { i, (r, l) -> Tab(selected = i == idx, onClick = { go(nav, r) }, text = { Text(l) }) }
                        }
                    }
                }
            }
        ) { pad ->
            CosmicBackground(vm.settings.animations && !vm.settings.lowPerformance, Modifier.padding(pad)) {
                NavHost(nav, startDestination = "home",
                    enterTransition = { if (vm.settings.animations) fadeIn(tween(350)) + slideInHorizontally(tween(350)) { it / 8 } else EnterTransition.None },
                    exitTransition = { if (vm.settings.animations) fadeOut(tween(250)) else ExitTransition.None }) {
                    composable("home") { Dashboard(vm) { go(nav, it) } }
                    composable("profile") { Onboarding(vm, vm.profile) { nav.popBackStack() } }
                    composable("reading") { vm.report?.let { ReadingView(it.fullReading(), vm) } }
                    composable("numerology") { NumerologyScreen(vm) { go(nav, it) } }
                    composable("lifepath") { vm.report?.let { ReadingView(it.lifePathReading(), vm) { NumberCrystal(it.lifePath.value, "Life Path", 150) } } }
                    composable("core") { vm.report?.let { ReadingView(it.coreNumbersReading(), vm) } }
                    composable("pinnacles") { vm.report?.let { ReadingView(it.pinnaclesReading(), vm) } }
                    composable("loshu") { vm.report?.let { ReadingView(it.loShuReading(), vm) } }
                    composable("astrology") { vm.report?.let { ReadingView(it.astrologyReading(), vm) { ChartWheelCard(it.chart) { go(nav, "chart") } } } }
                    composable("chart") { ChartScreen(vm) }
                    composable("chinese") { ChineseScreen(vm) { go(nav, it) } }
                    composable("spiritual") { SpiritualScreen(vm) { go(nav, it) } }
                    composable("scripture") { ScriptureScreen(vm) }
                    composable("years") { YearsScreen(vm) { go(nav, it) } }
                    composable("year/{y}") { e -> vm.report?.let { ReadingView(it.yearReading(e.arguments?.getString("y")?.toIntOrNull() ?: 2027), vm) } }
                    composable("month/{y}/{m}") { e ->
                        val y = e.arguments?.getString("y")?.toIntOrNull() ?: 2027; val m = e.arguments?.getString("m")?.toIntOrNull() ?: 1
                        vm.report?.let { ReadingView(it.monthReading(y, m), vm) }
                    }
                    composable("daily") { DailyScreen(vm) }
                    composable("relationships") { FocusScreen(vm, "relationships") { go(nav, it) } }
                    composable("career") { FocusScreen(vm, "career") { go(nav, it) } }
                    composable("names") { NamesScreen(vm) }
                    composable("personal") { PersonalNumbersScreen(vm) }
                    composable("compat") { CompatScreen(vm) }
                    composable("journal") { JournalScreen(vm) }
                    composable("history") { HistoryScreen(vm) }
                    composable("calendar") { CalendarScreen(vm) }
                    composable("library") { LibraryScreen(vm) }
                    composable("ai") { AiScreen(vm) }
                    composable("reports") { ReportsScreen(vm) }
                    composable("achievements") { AchievementsScreen(vm) }
                    composable("journey") { JourneyMapScreen(vm) { go(nav, it) } }
                    composable("settings") { SettingsScreen(vm) }
                    composable("privacy") { PrivacyScreen(vm) }
                    composable("about") { AboutScreen(vm) }
                    composable("hub") { HubScreen { go(nav, it) } }
                }
            }
        }
    }
}

fun go(nav: NavHostController, route: String) {
    nav.navigate(route) {
        if (route == "home") popUpTo("home") { inclusive = true }
        launchSingleTop = true
    }
}

fun titleFor(route: String) = when {
    route.startsWith("year") -> "Life Guide"; route.startsWith("month") -> "Monthly Reading"; route == "lifepath" -> "Life Path"
    route == "core" -> "Core Numbers"; route == "pinnacles" -> "Pinnacles"; route == "loshu" -> "Lo Shu Grid"; route == "hub" -> "Prophet Bern Hub"
    else -> "Bernportal"
}
