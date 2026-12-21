package com.example.cocviewer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val pagePad = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/** ট্যাগ দিয়ে প্লেয়ার দেখা। ম্যানুয়াল সেটআপে যাওয়ার বোতামও এখানে আছে। */
@Composable
fun AccountScreen(vm: MainViewModel, onBack: () -> Unit) {
    var setup by rememberSaveable { mutableStateOf(false) }
    if (setup) {
        ManualSetupScreen(vm, onBack = { setup = false })
        return
    }

    val cached = vm.cached
    var tag by rememberSaveable { mutableStateOf(cached?.info?.tag.orEmpty()) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = pagePad, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "ফিরে যান")
                }
                ScreenTitle(Icons.Rounded.Person, "প্লেয়ার", "ট্যাগ দিয়ে তথ্য আনুন")
            }
        }

        item {
            AppCard {
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("প্লেয়ার ট্যাগ (#ABC123)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { vm.openTag(tag) },
                    enabled = tag.isNotBlank() && !vm.busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Search, null)
                    Spacer(Modifier.width(8.dp))
                    Text("দেখুন")
                }
                if (vm.token.isBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "API টোকেন নেই। সেটিংসে টোকেন দিন। তবে আগে সেভ করা ডেটা দেখা যাবে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (cached != null) {
            item {
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GameImage(GameData.imagePath("Town Hall", cached.info.townHall), Modifier.size(64.dp), "Town Hall")
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(cached.info.name, style = MaterialTheme.typography.titleLarge)
                            Text(
                                "TH ${cached.info.townHall} · Exp ${cached.info.expLevel}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            cached.info.clanName?.let {
                                Text("ক্ল্যান: $it", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "শেষ আপডেট: ${fmtTime(cached.updatedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { vm.refreshPlayer() },
                        enabled = !vm.busy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Refresh, null)
                        Spacer(Modifier.width(8.dp))
                        Text("API থেকে আপডেট করুন")
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { setup = true; vm.loadManual() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ডিফেন্স ও বিল্ডিং সেটআপ")
                    }
                }
            }

            item {
                Text("হিরো, সৈন্য ও স্পেল", style = MaterialTheme.typography.titleMedium)
            }

            items(cached.units, key = { it.kind + it.name }) { u ->
                ListRowSurface {
                    GameImage(GameData.imagePath(u.name), Modifier.size(36.dp), u.name)
                    Spacer(Modifier.width(10.dp))
                    Text(u.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "L${u.level}/${u.maxLevel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** ডিফেন্স/ওয়াল/ট্র্যাপের লেভেল ও সংখ্যা হাতে লেখার স্ক্রীন। */
@Composable
fun ManualSetupScreen(vm: MainViewModel, onBack: () -> Unit) {
    val names = remember { DEFENSES.sorted() }
    val levels = remember { mutableStateMapOf<String, String>() }
    val counts = remember { mutableStateMapOf<String, String>() }
    val th = vm.cached?.info?.townHall ?: 0

    // আগে সেভ করা মান বসানো
    LaunchedEffect(vm.manual) {
        vm.manual.forEach {
            levels[it.name] = it.level.toString()
            counts[it.name] = it.count.toString()
        }
    }
    LaunchedEffect(Unit) { vm.loadManual() }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = pagePad, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "ফিরে যান")
                }
                ScreenTitle(Icons.Rounded.Person, "ম্যানুয়াল সেটআপ", "প্রতিটির লেভেল ও সংখ্যা লিখুন")
            }
        }

        item {
            Button(
                onClick = {
                    val rows = names.mapNotNull { n ->
                        val l = levels[n]?.toIntOrNull()
                        val c = counts[n]?.toIntOrNull()
                        if (l != null && c != null && l > 0 && c > 0) ManualRow(n, l, c) else null
                    }
                    vm.saveManual(rows)
                },
                enabled = vm.cached != null && !vm.busy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("সেভ করুন")
            }
            if (vm.cached == null) {
                Text(
                    "আগে প্লেয়ার ট্যাগ দিয়ে তথ্য আনুন",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(names, key = { it }) { n ->
            val max = GameData.maxLevel(n, th)
            ListRowSurface {
                GameImage(GameData.imagePath(n), Modifier.size(32.dp), n)
                Spacer(Modifier.width(8.dp))
                Text(n, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                OutlinedTextField(
                    value = levels[n].orEmpty(),
                    onValueChange = { levels[n] = it.filter(Char::isDigit).take(2) },
                    label = { Text("লেভেল") },
                    supportingText = { if (max != null) Text("সর্বোচ্চ $max") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(104.dp)
                )
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(
                    value = counts[n].orEmpty(),
                    onValueChange = { counts[n] = it.filter(Char::isDigit).take(2) },
                    label = { Text("সংখ্যা") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(96.dp)
                )
            }
        }
    }
}

private fun fmtTime(epochMs: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(Date(epochMs))
