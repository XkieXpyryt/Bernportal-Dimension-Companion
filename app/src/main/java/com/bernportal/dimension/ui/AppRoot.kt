@file:OptIn(ExperimentalMaterial3Api::class)

package com.bernportal.dimension.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernportal.dimension.MainActivity
import com.bernportal.dimension.R
import com.bernportal.dimension.data.Store
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class Route(val name: String, val arg: String = "")

object Nav {
    val stack = mutableStateListOf(Route("home"))
    val current get() = stack.last()
    fun go(name: String, arg: String = "") { stack.add(Route(name, arg)) }
    fun tab(name: String) { stack.clear(); stack.add(Route("home")); if (name != "home") stack.add(Route(name)) }
    fun back(): Boolean { if (stack.size > 1) { stack.removeAt(stack.size - 1); return true }; return false }
    fun replace(name: String, arg: String = "") { if (stack.size > 1) stack.removeAt(stack.size - 1); stack.add(Route(name, arg)) }
}

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    NavTab("fasting", "Fasting", Icons.Filled.Timer),
    NavTab("prayer", "Prayer", Icons.Filled.VolunteerActivism),
    NavTab("nutrition", "Nutrition", Icons.Filled.Restaurant),
    NavTab("fitness", "Fitness", Icons.Filled.FitnessCenter),
    NavTab("meditation", "Meditate", Icons.Filled.SelfImprovement),
    NavTab("sounds", "Sounds", Icons.Filled.GraphicEq),
)

private val drawerItems = listOf(
    NavTab("home", "Home", Icons.Filled.Home),
    NavTab("companion", "Dimension Companion", Icons.Filled.AutoAwesome),
    NavTab("myjourney", "My Journey", Icons.Filled.Timeline),
    NavTab("bible", "Bible (KJV)", Icons.Filled.MenuBook),
    NavTab("journey365", "365-Day Journey", Icons.Filled.CalendarMonth),
    NavTab("journal", "Journal & Requests", Icons.Filled.EditNote),
    NavTab("calendar", "Fasting Calendar", Icons.Filled.Event),
    NavTab("reminders", "Reminders & Watches", Icons.Filled.NotificationsActive),
    NavTab("community", "Church & Community", Icons.Filled.Groups),
    NavTab("achievements", "Achievements", Icons.Filled.EmojiEvents),
    NavTab("learning", "Learning Centre", Icons.Filled.School),
    NavTab("workflow", "Workflow Centre", Icons.Filled.AccountTree),
    NavTab("safety", "Health & Safety", Icons.Filled.HealthAndSafety),
    NavTab("profile", "Profile", Icons.Filled.Person),
    NavTab("settings", "Settings", Icons.Filled.Settings),
)

private val titles = mapOf(
    "home" to "Bernportal Dimension", "fasting" to "Fasting Centre", "prayer" to "Prayer Centre", "nutrition" to "Nutrition",
    "fitness" to "Fitness", "meditation" to "Bible Meditation", "sounds" to "Sounds", "companion" to "Companion",
    "myjourney" to "My Journey", "bible" to "Bible", "journey365" to "365-Day Journey", "journal" to "Journal", "calendar" to "Fasting Calendar",
    "reminders" to "Reminders", "community" to "Church & Community", "achievements" to "Achievements", "learning" to "Learning Centre",
    "workflow" to "Workflow Centre", "safety" to "Health & Safety", "profile" to "Profile", "settings" to "Settings",
)

@Composable
fun AppRoot(act: MainActivity) {
    val s = Store.settings
    val base = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(base.density, base.fontScale * s.textScale)) {
        BdcTheme {
            Box(Modifier.fillMaxSize().background(BgBrush)) {
                var splash by remember { mutableStateOf(true) }
                when {
                    splash -> Splash(s.reduceMotion) { splash = false }
                    !act.unlocked.value -> LockScreen { act.authenticate() }
                    !s.onboarded -> Onboarding()
                    else -> Main(act)
                }
            }
        }
    }
}

@Composable
private fun Main(act: MainActivity) {
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val route = Nav.current
    BackHandler(enabled = Nav.stack.size > 1 || drawer.isOpen) { if (drawer.isOpen) scope.launch { drawer.close() } else Nav.back() }

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = NavyDeep) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.brand_logo), null, Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)))
                        Spacer(Modifier.size(12.dp))
                        Column {
                            Text("Bernportal Dimension", style = MaterialTheme.typography.titleMedium, color = GoldLight)
                            Text("Faith & Wellness 360", style = MaterialTheme.typography.bodyMedium, color = Muted)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    (drawerItems.take(1) + tabs + drawerItems.drop(1)).forEach { t ->
                        NavigationDrawerItem(
                            label = { Text(t.label) }, icon = { Icon(t.icon, null, tint = Gold) },
                            selected = Nav.stack.any { it.name == t.route },
                            onClick = { scope.launch { drawer.close() }; Nav.tab(t.route) },
                            colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent, selectedContainerColor = Color(0x33E7B84A))
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Bernportal System Innovation", style = MaterialTheme.typography.bodyMedium, color = Muted, modifier = Modifier.padding(12.dp))
                }
            }
        }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = WarmWhite,
            topBar = {
                TopAppBar(
                    title = { Text(titles[route.name] ?: titles[Nav.stack.lastOrNull { titles.containsKey(it.name) }?.name] ?: "", style = MaterialTheme.typography.titleLarge, color = GoldLight, maxLines = 1) },
                    navigationIcon = {
                        if (Nav.stack.size > 1) IconButton(onClick = { Nav.back() }) { Icon(Icons.Filled.ArrowBack, "Back", tint = Gold) }
                        else IconButton(onClick = { scope.launch { drawer.open() } }) { Icon(Icons.Filled.Menu, "Menu", tint = Gold) }
                    },
                    actions = {
                        IconButton(onClick = { Nav.go("search") }) { Icon(Icons.Filled.Search, "Search", tint = Gold) }
                        IconButton(onClick = { Nav.tab("companion") }) { Icon(Icons.Filled.AutoAwesome, "Companion", tint = Gold) }
                        if (Nav.stack.size > 1) IconButton(onClick = { scope.launch { drawer.open() } }) { Icon(Icons.Filled.Menu, "Menu", tint = Gold) }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = NavyDeep.copy(alpha = .96f)) {
                    tabs.forEach { t ->
                        NavigationBarItem(
                            selected = Nav.stack.getOrNull(1)?.name == t.route,
                            onClick = { Nav.tab(t.route) },
                            icon = { Icon(t.icon, t.label) },
                            label = { Text(t.label, fontSize = 10.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = NavyDeep, indicatorColor = Gold, unselectedIconColor = Muted, selectedTextColor = Gold, unselectedTextColor = Muted)
                        )
                    }
                }
            }
        ) { pad ->
            Box(Modifier.padding(pad)) { Router(route, act) }
        }
    }
}

@Composable
private fun Router(r: Route, act: MainActivity) {
    when (r.name) {
        "home" -> HomeScreen(act)
        "fasting" -> FastingHome()
        "fast" -> FastDetail(r.arg)
        "faststart" -> FastStart(r.arg)
        "fastrun" -> FastRunning(act)
        "fasthistory" -> FastHistory()
        "screening" -> ScreeningScreen(r.arg)
        "safety" -> SafetyScreen()
        "breaking" -> BreakingFastScreen()
        "calendar" -> FastCalendar()
        "prayer" -> PrayerHome()
        "prayerdetail" -> PrayerDetail(r.arg, act)
        "praysession" -> PrayerSession(r.arg)
        "nutrition" -> NutritionHome()
        "food" -> FoodDetail(r.arg)
        "shopping" -> ShoppingList()
        "daniel" -> DanielAcademy()
        "fitness" -> FitnessHome()
        "workout" -> WorkoutDetail(r.arg)
        "workoutrun" -> WorkoutPlayer(r.arg)
        "exercise" -> ExerciseDetail(r.arg)
        "programme" -> ProgrammeDetail(r.arg)
        "meditation" -> MeditationHome()
        "med" -> MeditationDetail(r.arg)
        "medrun" -> MeditationPlayer(r.arg)
        "journey365" -> JourneyHome()
        "journeyday" -> JourneyDayScreen(r.arg.toIntOrNull() ?: 1)
        "sounds" -> SoundsHome(act)
        "bible" -> BibleHome()
        "chapter" -> ChapterScreen(r.arg, act)
        "search" -> SearchScreen()
        "journal" -> JournalHome()
        "journalentry" -> JournalEditor(r.arg)
        "request" -> RequestEditor(r.arg)
        "myjourney" -> MyJourney()
        "community" -> CommunityHome(act)
        "group" -> GroupDetail(r.arg, act)
        "achievements" -> Achievements()
        "learning" -> LearningCentre()
        "workflow" -> WorkflowCentre()
        "profile" -> ProfileScreen()
        "settings" -> SettingsScreen(act)
        "reminders" -> RemindersScreen(act)
        "companion" -> CompanionScreen()
        else -> HomeScreen(act)
    }
}

@Composable
private fun Splash(reduceMotion: Boolean, done: () -> Unit) {
    LaunchedEffect(Unit) { delay(if (reduceMotion) 600 else 3200); done() }
    val inf = rememberInfiniteTransition(label = "glow")
    val glow by inf.animateFloat(0.35f, 1f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "g")
    val appear = remember { androidx.compose.animation.core.Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(1400)) }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2, size.height * 0.36f)
            drawCircle(Brush.radialGradient(listOf(GoldLight.copy(alpha = .55f * glow), Gold.copy(alpha = .15f * glow), Color.Transparent), center = c, radius = size.minDimension * 0.75f), radius = size.minDimension * 0.75f, center = c)
            for (i in 0 until 24) {
                val a = Math.toRadians(i * 15.0)
                val r1 = size.minDimension * 0.18f; val r2 = size.minDimension * (0.42f + 0.06f * glow)
                drawLine(GoldLight.copy(alpha = .18f * glow), Offset(c.x + (r1 * Math.cos(a)).toFloat(), c.y + (r1 * Math.sin(a)).toFloat()),
                    Offset(c.x + (r2 * Math.cos(a)).toFloat(), c.y + (r2 * Math.sin(a)).toFloat()), strokeWidth = 3f)
            }
            val w = size.minDimension * 0.035f; val h = size.minDimension * 0.30f
            drawRect(GoldBrush, Offset(c.x - w / 2, c.y - h / 2), Size(w, h))
            drawRect(GoldBrush, Offset(c.x - h * 0.33f, c.y - h * 0.22f), Size(h * 0.66f, w))
        }
        Column(Modifier.fillMaxWidth().padding(24.dp).alpha(appear.value), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(300.dp))
            Image(painterResource(R.drawable.brand_logo), null, Modifier.size(110.dp).scale(0.9f + 0.1f * appear.value).clip(RoundedCornerShape(26.dp)))
            Spacer(Modifier.height(16.dp))
            Text("Bernportal Dimension Companion", style = MaterialTheme.typography.headlineMedium, color = GoldLight, textAlign = TextAlign.Center)
            Text("Faith & Wellness 360", style = MaterialTheme.typography.titleMedium, color = WarmWhite)
            Spacer(Modifier.height(10.dp))
            Text("Strengthen Your Spirit. Renew Your Mind. Transform Your Body.", style = MaterialTheme.typography.bodyLarge, color = Muted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            TextButton(onClick = done) { Text("Skip", color = Gold) }
        }
    }
}

@Composable
private fun LockScreen(onUnlock: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Filled.Lock, null, tint = Gold, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text("Locked", style = MaterialTheme.typography.headlineMedium, color = GoldLight)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onUnlock) { Text("Unlock") }
    }
}

@Composable
private fun Onboarding() {
    var name by remember { mutableStateOf("") }
    var page by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Spacer(Modifier.height(24.dp))
        Image(painterResource(R.drawable.brand_logo), null, Modifier.size(96.dp).clip(RoundedCornerShape(22.dp)))
        when (page) {
            0 -> {
                Text("Welcome", style = MaterialTheme.typography.headlineLarge)
                Para("Bernportal Dimension Companion brings fasting, prayer, Bible meditation, nutrition, fitness and sound into one daily companion.")
                OutlinedTextField(name, { name = it }, label = { Text("Your first name (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { page = 1 }, modifier = Modifier.fillMaxWidth()) { Text("Continue") }
            }
            1 -> {
                Text("Safe & private", style = MaterialTheme.typography.headlineLarge)
                Bullets(listOf(
                    "Everything stays on your phone. No account, no tracking, no adverts.",
                    "Back up to Google Drive or your phone whenever you choose.",
                    "Fasting is a spiritual discipline, not a competition. The app will always help you stop safely.",
                    "This app gives general guidance – it does not replace your doctor, dietitian or pastor."
                ))
                WarningBox(com.bernportal.dimension.content.Guides.disclaimer)
                Button(onClick = { page = 2 }, modifier = Modifier.fillMaxWidth()) { Text("I understand") }
            }
            else -> {
                Text("Your focus", style = MaterialTheme.typography.headlineLarge)
                Small("Choose your fitness level (you can change this later).")
                var lvl by remember { mutableStateOf("beginner") }
                Chips(listOf("beginner", "intermediate", "advanced"), lvl, { lvl = it }) { it.replaceFirstChar { c -> c.uppercase() } }
                Small("Choose your usual eating style.")
                var diet by remember { mutableStateOf("balanced") }
                Chips(com.bernportal.dimension.content.NutritionLib.diets.map { it.id }, diet, { diet = it }) { id -> com.bernportal.dimension.content.NutritionLib.diets.first { it.id == id }.name }
                Button(onClick = {
                    Store.updateSettings { it.copy(name = name.trim(), onboarded = true, fitnessLevel = lvl, diet = diet, journeyStart = System.currentTimeMillis()) }
                }, modifier = Modifier.fillMaxWidth()) { Text("Begin my journey") }
            }
        }
    }
}
