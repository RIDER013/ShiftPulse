package com.rider.watermanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF0A2540)
private val DeepBlue = Color(0xFF0D3B66)
private val Aqua = Color(0xFF00B4D8)
private val AppBg = Color(0xFFF6F8FB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RiderWaterManagerApp() }
    }
}

private data class NavItem(val label: String, val icon: ImageVector)

@Composable
private fun RiderWaterManagerApp() {
    var selectedTab by remember { mutableStateOf(0) }
    var darkMode by remember { mutableStateOf(false) }
    var language by remember { mutableStateOf("EN") }
    var area by remember { mutableStateOf("Surgana • W4") }
    val navItems = listOf(
        NavItem("Home", Icons.Default.Home),
        NavItem("Schedule", Icons.Default.CalendarMonth),
        NavItem("Community", Icons.Default.Campaign),
        NavItem("Complaints", Icons.Default.ErrorOutline),
        NavItem("Profile", Icons.Default.Person)
    )
    val colors = if (darkMode) darkColorScheme(
        primary = Aqua, secondary = Aqua, background = Color(0xFF09090B),
        surface = Color(0xFF111114), onSurface = Color(0xFFF4F4F5)
    ) else lightColorScheme(
        primary = Navy, secondary = Aqua, background = AppBg,
        surface = Color.White, onSurface = Color(0xFF172033)
    )

    MaterialTheme(colorScheme = colors) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Row(
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = if (darkMode) Aqua else Navy, shape = RoundedCornerShape(9.dp)) {
                            Icon(Icons.Default.WaterDrop, null, tint = Color.White, modifier = Modifier.padding(7.dp).size(19.dp))
                        }
                        Spacer(Modifier.width(9.dp))
                        Text("RIDER", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    TextButton(onClick = { area = if (area == "Surgana • W4") "Surgana • W2" else "Surgana • W4" }) {
                        Text("⌖  $area  ▾", color = Aqua, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    navItems.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when (selectedTab) {
                    0 -> HomeScreen(onSchedule = { selectedTab = 1 }, onReport = { selectedTab = 2 })
                    1 -> ScheduleScreen()
                    2 -> CommunityScreen()
                    3 -> ComplaintsScreen()
                    else -> ProfileScreen(
                        area = area,
                        darkMode = darkMode,
                        language = language,
                        onTheme = { darkMode = !darkMode },
                        onLanguage = { language = it },
                        onArea = { area = if (area == "Surgana • W4") "Surgana • W2" else "Surgana • W4" }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenContent(content: @Composable ColumnScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) { item { Column(verticalArrangement = Arrangement.spacedBy(14.dp), content = content) } }
}

@Composable
private fun HomeScreen(onSchedule: () -> Unit, onReport: () -> Unit) {
    ScreenContent {
        Text("Water supply", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(26.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Color(0xFF1B8D68), shape = CircleShape) {
                        Text("  ON  ", color = Color.White, modifier = Modifier.padding(vertical = 5.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("Next supply • Demo", color = Aqua, fontSize = 12.sp)
                }
                Spacer(Modifier.height(22.dp))
                Text("6:30 AM – 8:00 AM", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(7.dp))
                Text("Expected supply window", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                Text("Sample schedule — not a live supply status", color = Color(0xFFB6D5E5), fontSize = 11.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction("✓", "Confirm water", Modifier.weight(1f)) { onReport() }
            QuickAction("!", "Report issue", Modifier.weight(1f)) { onReport() }
            QuickAction("▦", "Schedule", Modifier.weight(1f)) { onSchedule() }
        }
        SectionTitle("Today's timeline")
        InfoRow("6:30 AM", "Expected start", "Estimated")
        InfoRow("8:00 AM", "Expected stop", "Estimated")
        SectionTitle("Area updates")
        InfoRow("Community reports", "Check reports from your area", "Open")
    }
}

@Composable
private fun QuickAction(symbol: String, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 15.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(symbol, color = Aqua, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ScheduleScreen() {
    ScreenContent {
        Text("Supply schedule", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        SectionTitle("Today")
        InfoRow("6:30 AM – 8:00 AM", "Expected window", "Estimated")
        SectionTitle("This week")
        listOf("Monday" to "6:30 AM", "Tuesday" to "6:30 AM", "Wednesday" to "6:30 AM", "Thursday" to "7:00 AM", "Friday" to "6:30 AM").forEach {
            InfoRow(it.first, it.second, "Planned")
        }
        SectionTitle("Recent history")
        InfoRow("29 Dec", "Duration: 1h 28m", "Recorded")
        InfoRow("28 Dec", "Duration: 1h 25m", "Recorded")
    }
}

@Composable
private fun CommunityScreen() {
    ScreenContent {
        Text("Community", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Resident-submitted reports are separate from official updates.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f), fontSize = 12.sp)
        listOf(
            Triple("Low pressure", "Surgana • W4", "7 confirmations"),
            Triple("Pipeline leakage", "Surgana • W4", "14 confirmations"),
            Triple("Water quality concern", "Surgana • W2", "4 confirmations")
        ).forEach { (title, location, votes) ->
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(title, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(location, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f), fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(votes, color = Aqua, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }
        Button(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Submit a community report") }
    }
}

@Composable
private fun ComplaintsScreen() {
    ScreenContent {
        Text("Complaints", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Button(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("+ New complaint") }
        listOf(
            Triple("RWM-1042", "Pipeline leakage", "In progress"),
            Triple("RWM-1038", "No water supply", "Resolved")
        ).forEach { (id, issue, status) ->
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(id, color = Aqua, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(5.dp))
                    Text(issue, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(status, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    area: String, darkMode: Boolean, language: String,
    onTheme: () -> Unit, onLanguage: (String) -> Unit, onArea: () -> Unit
) {
    ScreenContent {
        Text("Profile & settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Card(shape = RoundedCornerShape(20.dp)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = Navy) {
                    Text("R", color = Color.White, modifier = Modifier.padding(15.dp), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Resident account", fontWeight = FontWeight.Bold)
                    Text("RIDER Water Manager", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f), fontSize = 12.sp)
                }
            }
        }
        SettingRow("Selected area", area, onArea)
        SettingRow("Appearance", if (darkMode) "Dark mode" else "Light mode", onTheme)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Language", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            listOf("EN", "MR", "HI").forEach { code ->
                FilterChip(selected = language == code, onClick = { onLanguage(code) }, label = { Text(code) })
                Spacer(Modifier.width(4.dp))
            }
        }
        Text("Privacy • Help & support • About RIDER", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f), fontSize = 12.sp)
    }
}

@Composable
private fun SettingRow(title: String, value: String, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(15.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(value, color = Aqua, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun InfoRow(title: String, subtitle: String, status: String) {
    Card(shape = RoundedCornerShape(15.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(Modifier.height(3.dp))
                Text(subtitle, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f), fontSize = 11.sp)
            }
            Text(status, color = Aqua, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
