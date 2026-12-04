@file:OptIn(ExperimentalMaterial3Api::class)

package com.bernportal.dimension.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.bernportal.dimension.content.Food
import com.bernportal.dimension.content.NutritionLib
import com.bernportal.dimension.data.ShopItem
import com.bernportal.dimension.data.Store

@Composable
fun NutritionHome() {
    var tab by remember { mutableStateOf("Meal plan") }
    var diet by remember { mutableStateOf(Store.settings.diet) }
    var q by remember { mutableStateOf("") }
    var pick by remember { mutableStateOf<String?>(null) }  // "day-meal"
    val d = NutritionLib.diets.firstOrNull { it.id == diet } ?: NutritionLib.diets.first()
    Screen {
        item { Chips(listOf("Meal plan", "Food library", "Daniel Academy", "Hydration"), tab, { if (it == "Daniel Academy") Nav.go("daniel") else tab = it }) }
        when (tab) {
            "Meal plan" -> {
                item { Small("Dietary preference") }
                item { Chips(NutritionLib.diets.map { it.id }, diet, { diet = it; Store.updateSettings { s -> s.copy(diet = it) } }) { id -> NutritionLib.diets.first { it.id == id }.name } }
                item { Small(d.description, WarmWhite) }
                if (d.warning.isNotBlank()) item { WarningBox(d.warning) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            Store.mealPlan.clear(); Store.mealPlan.putAll(NutritionLib.generateWeek(diet, (System.currentTimeMillis() / 1000 % 7).toInt())); Store.save()
                        }) { Icon(Icons.Filled.AutoAwesome, null); Spacer(Modifier.width(6.dp)); Text("Generate week") }
                        OutlinedButton(onClick = { Nav.go("shopping") }) { Text("Shopping list") }
                    }
                }
                items(7) { day ->
                    GlassCard {
                        Column {
                            Text(NutritionLib.dayNames[day], style = MaterialTheme.typography.titleMedium, color = GoldLight)
                            NutritionLib.mealTypes.forEach { mt ->
                                val f = Store.mealPlan["$day-$mt"]?.let { NutritionLib.byId(it) }
                                Row(Modifier.fillMaxWidth().clickable { pick = "$day-$mt" }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(mt.replaceFirstChar { it.uppercase() }, color = Muted, modifier = Modifier.width(84.dp))
                                    Text(f?.name ?: "Tap to choose", color = if (f == null) Muted else WarmWhite, modifier = Modifier.weight(1f))
                                    if (f != null) IconButton(onClick = { Nav.go("food", f.id) }) { Icon(Icons.Filled.Info, null, tint = Gold) }
                                }
                            }
                            val kcal = NutritionLib.mealTypes.sumOf { mt -> Store.mealPlan["$day-$mt"]?.let { NutritionLib.byId(it)?.kcal } ?: 0 }
                            if (kcal > 0) Small("≈ $kcal kcal (approximate)")
                        }
                    }
                }
                item { Small(NutritionLib.note) }
            }
            "Food library" -> {
                item { OutlinedTextField(q, { q = it }, label = { Text("Search foods, ingredients, cuisine") }, leadingIcon = { Icon(Icons.Filled.Search, null) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { Chips(NutritionLib.diets.map { it.id }, diet, { diet = it }) { id -> NutritionLib.diets.first { it.id == id }.name } }
                val list = NutritionLib.forDiet(diet).filter { q.isBlank() || (it.name + it.cuisine + it.ingredients.joinToString() + it.tags.joinToString()).contains(q, true) }
                items(list.size) { i -> FoodCard(list[i]) }
            }
            else -> {
                item { Section("Hydration guidance") { Bullets(NutritionLib.hydration) } }
                item {
                    val g = Store.todayCount("water")
                    Section("Today: $g / ${Store.settings.waterGoal} glasses") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { Store.log("water", "Glass of water", amount = 1) }) { Text("+1 glass") }
                            OutlinedButton(onClick = { Nav.go("reminders") }) { Text("Hydration reminders") }
                        }
                        Small("Daily goal")
                        Chips(listOf("6", "8", "10", "12"), Store.settings.waterGoal.toString(), { v -> Store.updateSettings { it.copy(waterGoal = v.toInt()) } })
                    }
                }
            }
        }
    }
    pick?.let { key ->
        val mt = key.substringAfter("-")
        val options = NutritionLib.forDiet(diet).filter { it.meal == mt }.ifEmpty { NutritionLib.forDiet(diet) }
        AlertDialog(
            onDismissRequest = { pick = null },
            title = { Text("Choose ${mt}") },
            text = {
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(options.size) { i ->
                        val f = options[i]
                        Column(Modifier.fillMaxWidth().clickable { Store.mealPlan[key] = f.id; Store.save(); pick = null }.padding(vertical = 8.dp)) {
                            Text(f.name); Small("${f.cuisine} · ≈${f.kcal} kcal · ${f.minutes} min")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { Store.mealPlan.remove(key); Store.save(); pick = null }) { Text("Clear") } },
            dismissButton = { TextButton(onClick = { pick = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FoodCard(f: Food) {
    GlassCard(onClick = { Nav.go("food", f.id) }) {
        Column {
            Row { Text(f.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)); Small(f.cost, Gold) }
            Small("${f.cuisine} · ${f.meal} · ≈${f.kcal} kcal · ${f.protein}g protein · ${f.minutes} min")
            Small(f.tags.joinToString(" · "), Violet)
        }
    }
}

@Composable
fun FoodDetail(id: String) {
    val f = NutritionLib.byId(id) ?: return
    val fav = Store.favourites.contains("food:$id")
    Screen {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(f.name, style = MaterialTheme.typography.headlineMedium, color = GoldLight, modifier = Modifier.weight(1f))
                IconButton(onClick = { Store.toggleFav("food:$id") }) { Icon(if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, null, tint = Gold) }
            }
        }
        item { Small("${f.cuisine} · ${f.meal} · ${f.minutes} minutes · cost ${f.cost}") }
        item {
            Section("Nutrition per portion (${f.portion}) – approximate") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Stat("kcal", "${f.kcal}"); Stat("Protein", "${f.protein}g"); Stat("Carbs", "${f.carbs}g"); Stat("Fat", "${f.fat}g"); Stat("Fibre", "${f.fibre}g")
                }
            }
        }
        item { Section("Ingredients") { Bullets(f.ingredients) } }
        item { Section("Preparation") { Para(f.prep) } }
        item { Section("Allergens") { Para(f.allergens) } }
        item { Section("Suitable for") { Para(f.tags.joinToString(", ") { tagLabel(it) }) } }
        item {
            OutlinedButton(onClick = { f.ingredients.forEach { ing -> if (Store.shopping.none { it.text.equals(ing, true) }) Store.shopping.add(ShopItem(text = ing)) }; Store.save(); Nav.go("shopping") }, modifier = Modifier.fillMaxWidth()) {
                Text("Add ingredients to shopping list")
            }
        }
        item { Small(NutritionLib.note) }
    }
}

fun tagLabel(t: String) = when (t) {
    "daniel" -> "Daniel fast"; "gf" -> "gluten-free"; "raw" -> "raw / no cooking"; "fruit" -> "fruit only"; "diabetic" -> "diabetes-friendly"
    "highprotein" -> "high protein"; else -> t
}

@Composable
fun ShoppingList() {
    var add by remember { mutableStateOf("") }
    Screen {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    Store.mealPlan.values.mapNotNull { NutritionLib.byId(it) }.flatMap { it.ingredients }.distinct().forEach { ing ->
                        if (Store.shopping.none { it.text.equals(ing, true) }) Store.shopping.add(ShopItem(text = ing))
                    }
                    Store.save()
                }) { Text("Build from meal plan") }
                OutlinedButton(onClick = { Store.shopping.removeAll { it.done }; Store.save() }) { Text("Clear ticked") }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(add, { add = it }, label = { Text("Add item") }, singleLine = true, modifier = Modifier.weight(1f))
                IconButton(onClick = { if (add.isNotBlank()) { Store.shopping.add(ShopItem(text = add.trim())); Store.save(); add = "" } }) { Icon(Icons.Filled.AddCircle, null, tint = Gold) }
            }
        }
        if (Store.shopping.isEmpty()) item { Small("Your list is empty.") }
        items(Store.shopping.size) { i ->
            val it = Store.shopping[i]
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Checkbox(it.done, { v -> Store.shopping[i] = it.copy(done = v); Store.save() })
                Text(it.text, textDecoration = if (it.done) TextDecoration.LineThrough else null, color = if (it.done) Muted else WarmWhite, modifier = Modifier.weight(1f))
                IconButton(onClick = { Store.shopping.removeAt(i); Store.save() }) { Icon(Icons.Filled.Close, null, tint = Muted) }
            }
        }
    }
}

@Composable
fun DanielAcademy() {
    Screen {
        item { Text("Daniel Fast Academy", style = MaterialTheme.typography.headlineMedium, color = GoldLight) }
        item { VerseBlock("Daniel 1:17", onOpen = ::openRef) }
        items(NutritionLib.danielAcademy.size) { i ->
            val (t, b) = NutritionLib.danielAcademy[i]
            Section(t) { Para(b) }
        }
        item {
            Section("Daniel-fast meals") {
                NutritionLib.forDiet("daniel").filter { it.meal != "snack" }.take(12).forEach { f -> TextButton(onClick = { Nav.go("food", f.id) }) { Text(f.name, color = Gold) } }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { Store.updateSettings { it.copy(diet = "daniel") }; Store.mealPlan.clear(); Store.mealPlan.putAll(NutritionLib.generateWeek("daniel")); Store.save(); Nav.tab("nutrition") }) { Text("Make a Daniel meal plan") }
                OutlinedButton(onClick = { Nav.go("fast", "daniel") }) { Text("Start Daniel fast") }
            }
        }
    }
}
