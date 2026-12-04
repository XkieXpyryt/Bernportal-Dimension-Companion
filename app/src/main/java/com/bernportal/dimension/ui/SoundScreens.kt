@file:OptIn(ExperimentalMaterial3Api::class)

package com.bernportal.dimension.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bernportal.dimension.MainActivity
import com.bernportal.dimension.content.SoundLib
import com.bernportal.dimension.content.SoundSession
import com.bernportal.dimension.data.Store
import com.bernportal.dimension.engine.SoundEngine
import kotlinx.coroutines.delay

@Composable
fun SoundsHome(act: MainActivity) {
    val ctx = LocalContext.current
    var tab by remember { mutableStateOf("Sessions") }
    var group by remember { mutableStateOf(SoundLib.groups.first()) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var active by remember { mutableStateOf<SoundSession?>(null) }
    LaunchedEffect(Unit) { while (true) { delay(1000); now = System.currentTimeMillis() } }
    Screen {
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Filled.GraphicEq, Gold); Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (SoundEngine.playing) "Now playing" else "Player", style = MaterialTheme.typography.titleMedium)
                            Small(SoundEngine.layers.joinToString(" + ") { it.name }.ifBlank { "Tap any sound below (up to 3 layers)" })
                            if (SoundEngine.endAt > 0) Small("Fades out in ${fmtDuration((SoundEngine.endAt - now).coerceAtLeast(0))}", Gold)
                        }
                        IconButton(onClick = { if (SoundEngine.playing) SoundEngine.stop(ctx) else if (SoundEngine.layers.isNotEmpty()) SoundEngine.start(ctx) }) {
                            Icon(if (SoundEngine.playing) Icons.Filled.StopCircle else Icons.Filled.PlayCircle, null, tint = Gold, modifier = Modifier.size(40.dp))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VolumeDown, null, tint = Muted)
                        Slider(SoundEngine.volume, { SoundEngine.volume = it }, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.VolumeUp, null, tint = Muted)
                    }
                    Small("Sleep timer")
                    Chips(listOf("0", "10", "15", "30", "45", "60", "90"), "", { SoundEngine.setTimer(it.toInt()) }) { if (it == "0") "Off" else "${it}m" }
                }
            }
        }
        item { Chips(listOf("Sessions", "Library"), tab, { tab = it }) }
        if (tab == "Sessions") {
            items(SoundLib.sessions.size) { i ->
                val s = SoundLib.sessions[i]
                GlassCard(onClick = {
                    SoundEngine.layers.clear(); s.layers.mapNotNull { SoundLib.byId(it) }.forEach { SoundEngine.layers.add(it) }
                    SoundEngine.setTimer(s.minutes)
                    if (!SoundEngine.playing) SoundEngine.start(ctx)
                    Store.log("sound", s.title, minutes = s.minutes)
                    active = s
                }) {
                    Column {
                        Row { Text(s.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)); Small("${s.minutes} min", Gold) }
                        Small(s.purpose)
                        Small(s.layers.mapNotNull { SoundLib.byId(it)?.name }.joinToString(" + "), Violet)
                    }
                }
            }
            active?.let { s ->
                item { Section("${s.title} – guidance") { Para(s.guidance); s.refs.forEach { VerseBlock(it, onOpen = ::openRef, maxChars = 400) } } }
            }
        } else {
            item { Chips(SoundLib.groups, group, { group = it }) }
            val list = SoundLib.all.filter { it.group == group }
            items(list.size) { i ->
                val s = list[i]
                val on = SoundEngine.layers.any { it.id == s.id }
                GlassCard(onClick = { SoundEngine.toggleLayer(ctx, s) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (on) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle, null, tint = if (on) Gold else Muted, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.name + if (s.headphones) "  🎧" else "", style = MaterialTheme.typography.titleMedium)
                            Small("Use: ${s.uses}")
                            Small("Spiritual use: ${s.spiritual}", GoldLight)
                        }
                    }
                }
            }
            if (group.startsWith("Brainwave (binaural)")) item { Small("Binaural beats need headphones: each ear hears a slightly different tone. Not recommended if you have epilepsy, or while driving.") }
        }
        item { WarningBox(SoundLib.honesty, Violet) }
    }
}
