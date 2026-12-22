package com.gingaos.launcher

import android.content.Intent
import android.os.Bundle
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.graphics.asImageBitmap
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF06142B)
private val Blue = Color(0xFF087BDF)
private val Cyan = Color(0xFF25B9E8)
private val White = Color(0xFFF4F8FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GingaApp() }
    }
}

data class LaunchApp(val title: String, val packageName: String, val icon: Drawable)

@Composable
fun GingaApp() {
    var page by remember { mutableStateOf("home") }
    var search by remember { mutableStateOf("") }
    val context = LocalContext.current
    val apps = remember {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), PackageManager.MATCH_ALL)
            .map { LaunchApp(it.loadLabel(pm).toString(), it.activityInfo.packageName, it.loadIcon(pm)) }
            .filter { it.packageName != context.packageName }
            .distinctBy { it.packageName }
            .sortedBy { it.title.lowercase() }
    }
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF020916), Color(0xFF073A86), Color(0xFF087BC5), Color(0xFF06142B))))) {
        when (page) {
            "settings" -> SettingsPage(onBack = { page = "home" })
            "apps" -> AppDrawer(apps, search, { search = it }, onBack = { page = "home" }) { launch ->
                context.packageManager.getLaunchIntentForPackage(launch.packageName)?.let(context::startActivity)
            }
            else -> HomePage(onSettings = { page = "settings" }, onApps = { page = "apps" }, apps = apps.take(4)) { launch ->
                context.packageManager.getLaunchIntentForPackage(launch.packageName)?.let(context::startActivity)
            }
        }
    }
}

@Composable
fun HomePage(onSettings: () -> Unit, onApps: () -> Unit, apps: List<LaunchApp>, onLaunch: (LaunchApp) -> Unit) {
    val time = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(22.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("GINGAOS", color = White.copy(.8f), fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
            IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, null, tint = White) }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(time, color = White, fontSize = 76.sp, fontWeight = FontWeight.Light)
            Text(SimpleDateFormat("EEEE, d MMMM", Locale("id", "ID")).format(Date()), color = White.copy(.72f), fontSize = 16.sp)
            Spacer(Modifier.height(38.dp))
            GlassPanel(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    apps.forEach { app -> AppShortcut(app, Modifier.weight(1f), onLaunch) }
                    if (apps.isEmpty()) Text("Belum ada aplikasi", color = White)
                }
            }
        }
        GlassPanel(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                DockButton(Icons.Default.Apps, "Aplikasi", onApps)
                DockButton(Icons.Default.Settings, "Pengaturan", onSettings)
            }
        }
    }
}

@Composable
fun AppDrawer(apps: List<LaunchApp>, search: String, onSearch: (String) -> Unit, onBack: () -> Unit, onLaunch: (LaunchApp) -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text("Semua aplikasi", color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        OutlinedTextField(value = search, onValueChange = onSearch, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Cari aplikasi…") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true, shape = RoundedCornerShape(24.dp), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = White, unfocusedTextColor = White, focusedBorderColor = Cyan, unfocusedBorderColor = White.copy(.35f), focusedLeadingIconColor = White, unfocusedLeadingIconColor = White, focusedPlaceholderColor = White.copy(.6f), unfocusedPlaceholderColor = White.copy(.6f)))
        Spacer(Modifier.height(18.dp))
        val filtered = apps.filter { it.title.contains(search, true) }
        LazyVerticalGrid(columns = GridCells.Fixed(4), contentPadding = PaddingValues(bottom = 28.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            items(filtered) { AppShortcut(it, Modifier, onLaunch) }
        }
    }
}

@Composable
fun SettingsPage(onBack: () -> Unit) {
    var glass by remember { mutableStateOf(true) }
    var blur by remember { mutableStateOf(true) }
    var dynamicColor by remember { mutableStateOf(true) }
    var columns by remember { mutableFloatStateOf(4f) }
    var iconSize by remember { mutableFloatStateOf(56f) }
    var wallpaper by remember { mutableStateOf("Ocean Blue") }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text("Pengaturan", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        SectionLabel("LAYAR UTAMA")
        SettingRow(Icons.Default.PhoneAndroid, "Layar utama & Dock", "Atur tampilan dan pintasan layar utama")
        SettingRow(Icons.Default.GridView, "Kisi layar", "${columns.toInt()} kolom aplikasi")
        Slider(value = columns, onValueChange = { columns = it }, valueRange = 3f..6f, steps = 2, colors = SliderDefaults.colors(thumbColor = White, activeTrackColor = Cyan))
        SettingRow(Icons.Default.Apps, "Ikon aplikasi", "Ukuran ikon ${iconSize.toInt()} dp")
        Slider(value = iconSize, onValueChange = { iconSize = it }, valueRange = 40f..72f, colors = SliderDefaults.colors(thumbColor = White, activeTrackColor = Cyan))
        SettingRow(Icons.Default.Folder, "Pustaka aplikasi", "Cari dan buka semua aplikasi")
        Spacer(Modifier.height(18.dp))
        SectionLabel("TAMPILAN & EFEK")
        SettingSwitch(Icons.Default.WaterDrop, "Liquid Glass", "Panel kaca transparan", glass) { glass = it }
        SettingSwitch(Icons.Default.BlurOn, "Efek blur", "Tampilan frosted glass", blur) { blur = it }
        SettingSwitch(Icons.Default.Palette, "Warna dinamis", "Gunakan aksen biru GingaOS", dynamicColor) { dynamicColor = it }
        Spacer(Modifier.height(10.dp))
        GlassPanel(Modifier.fillMaxWidth()) {
            Text("Wallpaper", color = White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("Pilih nuansa latar belakang", color = White.copy(.68f), fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Ocean Blue", "Midnight", "Aurora").forEach { name ->
                    val selected = wallpaper == name
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(if (selected) Blue.copy(.7f) else White.copy(.08f)).border(1.dp, White.copy(if (selected) .65f else .18f), RoundedCornerShape(16.dp)).clickable { wallpaper = name }.padding(vertical = 13.dp), contentAlignment = Alignment.Center) {
                        Text(name, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        SectionLabel("SISTEM")
        SettingRow(Icons.Default.Info, "Tentang GingaOS", "Launcher Android • Versi 1.0")
        Spacer(Modifier.height(28.dp))
    }
}

@Composable fun SectionLabel(text: String) { Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 8.dp, top = 14.dp, bottom = 10.dp)) { Box(Modifier.width(24.dp).height(3.dp).clip(CircleShape).background(Cyan)); Spacer(Modifier.width(10.dp)); Text(text, color = White.copy(.78f), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp) } }

@Composable
fun GlassPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color.White.copy(.16f), Color(0xFF3AA9FF).copy(.12f), Color.White.copy(.07f)))).border(1.dp, Color.White.copy(.28f), RoundedCornerShape(28.dp)).padding(18.dp), content = content)
}

@Composable
fun SettingRow(icon: ImageVector, title: String, subtitle: String) {
    GlassPanel(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Blue.copy(.42f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = White, modifier = Modifier.size(25.dp)) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) { Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text(subtitle, color = White.copy(.7f), fontSize = 12.sp) }
            Icon(Icons.Default.ChevronRight, null, tint = White.copy(.75f))
        }
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
fun SettingSwitch(icon: ImageVector, title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    GlassPanel(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(Blue.copy(.4f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = White) }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) { Text(title, color = White, fontWeight = FontWeight.Bold); Text(subtitle, color = White.copy(.7f), fontSize = 12.sp) }
            Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedThumbColor = White, checkedTrackColor = Blue, uncheckedThumbColor = White.copy(.8f), uncheckedTrackColor = Ink.copy(.6f)))
        }
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
fun AppShortcut(app: LaunchApp, modifier: Modifier = Modifier, onLaunch: (LaunchApp) -> Unit) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).clickable { onLaunch(app) }.padding(5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        androidx.compose.foundation.Image(bitmap = app.icon.toBitmap().asImageBitmap(), contentDescription = app.title, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(5.dp)); Text(app.title, color = White, fontSize = 11.sp, maxLines = 1)
    }
}

@Composable fun DockButton(icon: ImageVector, label: String, onClick: () -> Unit) { Column(Modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(horizontal = 30.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) { Icon(icon, null, tint = White, modifier = Modifier.size(25.dp)); Text(label, color = White.copy(.85f), fontSize = 11.sp) } }

private fun Drawable.toBitmap(): Bitmap {
    val w = intrinsicWidth.coerceAtLeast(1)
    val h = intrinsicHeight.coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap
}
