package com.bernportal.dimension.content

data class Food(
    val id: String,
    val name: String,
    val cuisine: String,
    val meal: String,               // breakfast, lunch, dinner, snack
    val ingredients: List<String>,
    val kcal: Int, val protein: Int, val carbs: Int, val fat: Int, val fibre: Int,
    val portion: String,
    val prep: String,
    val allergens: String,
    val tags: Set<String>,
    val minutes: Int,
    val cost: String,
)

data class Diet(val id: String, val name: String, val description: String, val requires: Set<String>, val warning: String = "")

object NutritionLib {
    const val note = "Nutrition values are approximate estimates per portion, for general guidance only. They have not yet been reviewed by a registered dietitian. If you have a medical condition, allergies or special dietary needs, please check with your GP or a registered dietitian."

    val diets = listOf(
        Diet("balanced", "Balanced everyday", "Varied meals with protein, vegetables, whole grains and healthy fats.", emptySet()),
        Diet("daniel", "Daniel fast", "Plant-based, unprocessed food and water – see Daniel Fast Academy.", setOf("daniel")),
        Diet("vegan", "Vegan", "No animal products.", setOf("vegan")),
        Diet("vegetarian", "Vegetarian", "No meat or fish.", setOf("vegetarian")),
        Diet("diabetic", "Diabetes-friendly", "Lower in sugar and refined carbohydrate, with fibre and protein to slow digestion.", setOf("diabetic"),
            "Follow your diabetes care plan. Food-restriction fasting with diabetes needs medical supervision."),
        Diet("gf", "Gluten-free", "No wheat, barley or rye.", setOf("gf"), "For coeliac disease, also check labels for cross-contamination."),
        Diet("raw", "Raw (no fire or heat)", "Foods eaten without cooking – fruits, vegetables, nuts, seeds, sprouted and soaked foods.", setOf("raw"),
            "Raw diets can be low in protein, B12, iron and calories. Not advised in pregnancy, for children or long-term without professional advice. Wash produce well."),
        Diet("fruit", "Fruit only", "Fruit-only meals for short fasts.", setOf("fruit"),
            "Fruit-only eating is not nutritionally complete and is high in natural sugar. Keep it short (1–3 days) and avoid it if you have diabetes."),
        Diet("highprotein", "High-protein", "Meals with good protein to support strength training and satiety.", setOf("highprotein")),
        Diet("budget", "Budget-friendly", "Low-cost healthy meals.", setOf("budget")),
        Diet("ghanaian", "Ghanaian & West African", "Healthy versions of home favourites.", setOf("ghanaian")),
    )

    private fun f(id: String, name: String, cuisine: String, meal: String, ing: String, k: Int, p: Int, c: Int, fa: Int, fi: Int, portion: String, prep: String, allergens: String, tags: String, min: Int, cost: String) =
        Food(id, name, cuisine, meal, ing.split(";").map { it.trim() }, k, p, c, fa, fi, portion, prep, allergens, tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet(), min, cost)

    val foods: List<Food> = listOf(
        // ---- Ghanaian & West African ----
        f("tombrown", "Tom brown porridge", "Ghanaian", "breakfast", "Roasted maize, millet & groundnut flour; water; pinch of salt", 230, 7, 38, 6, 5, "1 bowl (300ml)", "Whisk 4 tbsp flour into cold water, then bring to the boil, stirring, for 8–10 minutes. Sweeten lightly with fruit if needed.", "Peanuts", "vegan,vegetarian,daniel,gf,budget,ghanaian,diabetic", 12, "£"),
        f("koko", "Hausa koko with groundnuts", "Ghanaian", "breakfast", "Millet; ginger; cloves; pepper; roasted groundnuts", 260, 8, 40, 8, 4, "1 bowl + small handful groundnuts", "Cook fermented millet paste in water with ginger and spice, stirring until smooth. Serve with groundnuts instead of sugar bread.", "Peanuts", "vegan,vegetarian,daniel,gf,budget,ghanaian", 15, "£"),
        f("oats-fruit", "Oats with banana & groundnut", "International", "breakfast", "Rolled oats; water or plant milk; banana; peanut butter or groundnuts; cinnamon", 340, 11, 52, 11, 7, "50g oats + toppings", "Simmer oats in water 5 minutes. Top with sliced banana, a spoon of peanut butter and cinnamon.", "Oats (gluten traces), peanuts", "vegan,vegetarian,daniel,budget", 7, "£"),
        f("kontomire", "Kontomire stew with boiled yam", "Ghanaian", "lunch", "Cocoyam leaves; tomatoes; onion; palm oil (small); garden eggs; agushi (melon seeds); yam", 480, 14, 68, 16, 11, "1 plate", "Steam chopped kontomire. Fry onion and tomato in a little palm oil, add ground agushi and garden eggs, then the leaves. Serve with boiled yam. (Add salted fish or egg if not on a Daniel fast.)", "None common", "vegan,vegetarian,daniel,gf,ghanaian", 45, "££"),
        f("redred", "Red-red (bean stew) with plantain", "Ghanaian", "lunch", "Black-eyed beans; onion; tomato; palm oil (small); pepper; ripe plantain", 520, 20, 82, 13, 16, "1 plate", "Cook beans until soft. Simmer in onion-tomato-pepper sauce with a little palm oil. Serve with boiled or grilled (not deep-fried) plantain.", "None common", "vegan,vegetarian,daniel,gf,budget,ghanaian,highprotein", 50, "£"),
        f("lightsoup-fish", "Light soup with fish & fufu (small)", "Ghanaian", "dinner", "Tilapia or mackerel; tomatoes; onion; garden eggs; pepper; ginger; small fufu ball", 520, 34, 60, 13, 6, "1 bowl + small fufu", "Steam fish with onion and ginger. Blend boiled tomatoes, pepper and garden eggs, strain into the pot and simmer 20 minutes. Keep the fufu portion small.", "Fish", "gf,ghanaian,highprotein,diabetic", 50, "££"),
        f("lightsoup-veg", "Light vegetable soup with boiled yam", "Ghanaian", "dinner", "Tomatoes; onion; garden eggs; mushrooms; okra; pepper; ginger; yam", 380, 9, 72, 3, 10, "1 bowl", "Blend boiled tomatoes, pepper and garden eggs, strain and simmer with mushrooms and okra. Serve with boiled yam.", "None common", "vegan,vegetarian,daniel,gf,budget,ghanaian", 40, "£"),
        f("groundnutsoup", "Groundnut soup with chicken & brown rice balls", "Ghanaian", "dinner", "Skinless chicken; natural groundnut paste; tomatoes; onion; pepper; brown rice", 620, 38, 55, 26, 6, "1 bowl + 2 small rice balls", "Steam chicken with onion. Add blended tomatoes and groundnut paste loosened with water; simmer 30 minutes until the oil rises. Serve with brown-rice omo tuo.", "Peanuts", "gf,ghanaian,highprotein", 60, "££"),
        f("waakye-brown", "Brown-rice waakye with egg & salad", "Ghanaian", "lunch", "Brown rice; black-eyed beans; millet leaves (for colour); boiled egg; lettuce; tomato; cucumber; light shito", 560, 22, 88, 12, 12, "1 plate", "Cook beans with millet leaves until nearly soft, add brown rice and cook together. Serve with a boiled egg and fresh salad; go easy on the shito and skip the gari and spaghetti.", "Egg", "vegetarian,gf,ghanaian,budget", 60, "£"),
        f("kenkey-fish", "Kenkey with grilled fish & pepper", "Ghanaian", "dinner", "Fante or Ga kenkey (half ball); grilled tilapia or mackerel; fresh pepper; tomato; onion", 540, 36, 62, 14, 5, "½ kenkey + 1 fish", "Grill or bake the fish rather than frying. Serve with fresh ground pepper, tomato and onion.", "Fish", "gf,ghanaian,highprotein", 30, "££"),
        f("palava", "Palava sauce (spinach & egusi) with boiled plantain", "Ghanaian", "lunch", "Spinach or kontomire; egusi; onion; tomato; palm oil (small); unripe plantain", 470, 16, 62, 18, 10, "1 plate", "Cook onion and tomato, add ground egusi and simmer to form curds, fold in greens. Serve with boiled green plantain.", "None common", "vegan,vegetarian,daniel,gf,ghanaian,diabetic", 40, "£"),
        f("oto", "Oto (mashed yam with egg)", "Ghanaian", "breakfast", "Yam; palm oil (1 tsp); onion; boiled eggs; avocado", 420, 15, 58, 15, 7, "1 plate", "Boil and mash yam with onion and a teaspoon of palm oil. Serve with boiled eggs and avocado.", "Egg", "vegetarian,gf,ghanaian", 30, "£"),
        f("beans-gari-healthy", "Beans stew with avocado (no gari)", "Ghanaian", "lunch", "Black-eyed beans; onion; tomato; little palm oil; avocado; ripe plantain (boiled)", 540, 21, 70, 20, 18, "1 plate", "Cook beans and simmer in a light tomato stew. Serve with avocado and boiled plantain.", "None common", "vegan,vegetarian,daniel,gf,budget,ghanaian,highprotein", 50, "£"),
        f("jollof-brown", "Brown-rice jollof with grilled chicken & salad", "West African", "dinner", "Brown rice; tomatoes; peppers; onion; spices; chicken breast; mixed salad", 600, 40, 72, 15, 8, "1 plate", "Cook brown rice in a blended tomato-pepper base with thyme and curry. Grill the chicken. Fill half the plate with salad.", "None common", "gf,highprotein", 60, "££"),
        f("jollof-veg", "Vegetable brown-rice jollof", "West African", "dinner", "Brown rice; tomatoes; peppers; onion; carrots; peas; green beans; spices", 470, 11, 86, 9, 9, "1 plate", "As jollof, with mixed vegetables instead of meat. Daniel-fast friendly if no stock cubes with additives.", "None common", "vegan,vegetarian,daniel,gf,budget", 50, "£"),
        f("moimoi", "Moi moi (steamed bean pudding)", "West African", "lunch", "Black-eyed beans (peeled); red pepper; onion; a little oil; optional egg", 300, 16, 36, 10, 9, "2 wraps", "Blend peeled beans with pepper and onion, add a little oil, pour into foil or leaves and steam for 45 minutes.", "None (egg if added)", "vegan,vegetarian,daniel,gf,highprotein,diabetic", 60, "£"),
        f("garden-egg-dip", "Garden egg stew with boiled yam", "Ghanaian", "dinner", "Garden eggs; tomato; onion; pepper; little palm oil; yam", 400, 8, 70, 10, 12, "1 plate", "Boil and mash garden eggs, then simmer in light tomato-onion sauce.", "None common", "vegan,vegetarian,daniel,gf,budget,ghanaian", 35, "£"),
        f("roasted-plantain", "Roasted plantain & groundnuts", "Ghanaian", "snack", "Ripe plantain; roasted groundnuts", 300, 7, 45, 11, 4, "½ plantain + handful", "Roast plantain in the oven or on a grill until golden. Serve with groundnuts.", "Peanuts", "vegan,vegetarian,daniel,gf,budget,ghanaian", 25, "£"),
        f("coconut", "Fresh coconut pieces", "Ghanaian", "snack", "Fresh coconut", 180, 2, 8, 17, 5, "50g", "Crack, drink the water and eat the flesh.", "Coconut", "vegan,vegetarian,daniel,gf,raw,ghanaian,diabetic", 5, "£"),
        // ---- British ----
        f("porridge", "Scottish porridge with berries", "British", "breakfast", "Porridge oats; semi-skimmed milk or water; blueberries; pumpkin seeds", 320, 13, 48, 8, 7, "50g oats", "Simmer oats in milk 5 minutes, top with berries and seeds.", "Milk, oats (gluten traces)", "vegetarian,diabetic,budget,british", 7, "£"),
        f("beans-toast", "Beans on wholemeal toast", "British", "breakfast", "Reduced-sugar baked beans; wholemeal bread; tomato", 340, 16, 56, 5, 13, "½ tin + 2 slices", "Heat beans, toast bread, add grilled tomato.", "Wheat (gluten)", "vegan,vegetarian,budget,british,highprotein", 8, "£"),
        f("eggs-spinach", "Scrambled eggs, spinach & wholemeal toast", "British", "breakfast", "Eggs; spinach; wholemeal toast; black pepper", 360, 22, 28, 17, 5, "2 eggs + 1 slice", "Wilt spinach, scramble eggs gently, serve on toast.", "Egg, wheat", "vegetarian,highprotein,diabetic,british", 10, "£"),
        f("jacket-potato", "Jacket potato with beans & salad", "British", "lunch", "Baking potato; baked beans; mixed salad", 420, 15, 82, 2, 13, "1 medium potato", "Bake potato at 200°C for an hour (or microwave 8 min then oven 15). Fill with beans.", "None common", "vegan,vegetarian,gf,budget,british", 60, "£"),
        f("salmon-veg", "Baked salmon, new potatoes & greens", "British", "dinner", "Salmon fillet; new potatoes; broccoli; green beans; lemon", 560, 36, 40, 26, 8, "1 fillet", "Bake salmon at 200°C for 15 minutes; boil potatoes; steam greens.", "Fish", "gf,highprotein,diabetic,british", 30, "£££"),
        f("lentil-soup", "Red lentil & vegetable soup", "British", "lunch", "Red lentils; carrots; onion; celery; vegetable stock; cumin", 300, 17, 46, 4, 10, "1 large bowl", "Simmer everything for 25 minutes and blend.", "Celery", "vegan,vegetarian,daniel,gf,budget,british,diabetic", 35, "£"),
        f("chicken-traybake", "Chicken & vegetable traybake", "British", "dinner", "Chicken thighs (skinless); sweet potato; peppers; red onion; olive oil; herbs", 520, 34, 42, 22, 8, "1 plate", "Toss everything in oil and herbs, roast at 200°C for 35–40 minutes.", "None common", "gf,highprotein,british", 45, "££"),
        f("shepherds-lentil", "Lentil shepherd's pie", "British", "dinner", "Green lentils; carrot; onion; tomato purée; mashed potato & sweet potato", 450, 17, 72, 8, 14, "1 portion", "Simmer lentils and veg in tomato sauce, top with mash, bake 25 minutes.", "None (milk if added to mash)", "vegan,vegetarian,daniel,gf,budget,british", 60, "£"),
        // ---- European & international ----
        f("greek-salad", "Greek salad with chickpeas", "European", "lunch", "Tomato; cucumber; red onion; olives; chickpeas; feta (optional); olive oil; oregano", 420, 15, 30, 26, 10, "1 large bowl", "Chop, toss and dress with olive oil and lemon. Leave out feta for vegan/Daniel.", "Milk (feta)", "vegetarian,gf,diabetic,european,raw", 10, "££"),
        f("minestrone", "Minestrone", "European", "dinner", "Beans; carrots; celery; tomatoes; courgette; wholewheat pasta; basil", 380, 15, 62, 6, 12, "1 large bowl", "Sauté veg, add tomatoes, beans, stock and pasta; simmer 20 minutes.", "Wheat, celery", "vegan,vegetarian,budget,european", 40, "£"),
        f("veg-stirfry", "Tofu & vegetable stir-fry with brown rice", "International", "dinner", "Tofu; broccoli; peppers; carrots; garlic; ginger; soy sauce; brown rice", 520, 26, 68, 15, 9, "1 plate", "Stir-fry tofu until golden, add veg and sauce, serve on brown rice.", "Soy, wheat (soy sauce)", "vegan,vegetarian,highprotein", 25, "££"),
        f("dal", "Chana dal with brown rice", "International", "dinner", "Split chickpeas; onion; garlic; ginger; tomato; turmeric; cumin; brown rice", 500, 20, 84, 8, 14, "1 plate", "Simmer dal with spices until soft, temper with fried cumin and garlic.", "None common", "vegan,vegetarian,daniel,gf,budget,highprotein", 50, "£"),
        f("quinoa-bowl", "Quinoa, black bean & avocado bowl", "International", "lunch", "Quinoa; black beans; avocado; corn; tomato; lime; coriander", 540, 19, 70, 21, 17, "1 bowl", "Cook quinoa, top with beans, corn, avocado and salsa.", "None common", "vegan,vegetarian,daniel,gf,highprotein", 20, "££"),
        f("omelette", "Vegetable omelette & salad", "European", "dinner", "Eggs; peppers; onion; spinach; tomato; mixed leaves", 340, 22, 10, 23, 4, "3-egg omelette", "Cook veg, add beaten eggs, fold. Serve with salad.", "Egg", "vegetarian,gf,highprotein,diabetic", 15, "£"),
        f("chickpea-curry", "Chickpea & spinach curry", "International", "dinner", "Chickpeas; spinach; tomato; onion; garlic; curry spices; brown rice", 510, 18, 80, 12, 15, "1 plate", "Simmer chickpeas in spiced tomato sauce, stir in spinach.", "None common", "vegan,vegetarian,daniel,gf,budget", 35, "£"),
        f("tuna-salad", "Tuna, bean & egg salad", "European", "lunch", "Tinned tuna; cannellini beans; boiled egg; leaves; tomato; olive oil", 430, 38, 24, 19, 8, "1 large bowl", "Combine and dress with olive oil and lemon.", "Fish, egg", "gf,highprotein,diabetic,budget", 15, "££"),
        f("yoghurt-nuts", "Greek yoghurt with nuts & seeds", "European", "snack", "Plain Greek yoghurt; walnuts; pumpkin seeds; cinnamon", 250, 15, 10, 17, 2, "150g + small handful", "Top yoghurt with nuts and cinnamon.", "Milk, tree nuts", "vegetarian,gf,highprotein,diabetic", 2, "£"),
        f("hummus-veg", "Hummus with vegetable sticks", "International", "snack", "Hummus; carrot; cucumber; pepper", 200, 6, 18, 11, 6, "4 tbsp + veg", "Cut veg into sticks.", "Sesame", "vegan,vegetarian,daniel,gf,raw,diabetic", 5, "£"),
        // ---- Raw / no fire ----
        f("overnight-oats", "Overnight oats (no cooking)", "International", "breakfast", "Rolled oats; plant milk; chia seeds; grated apple; cinnamon", 330, 10, 50, 10, 10, "1 jar", "Mix everything the night before and refrigerate. Eat cold.", "Oats (gluten traces)", "vegan,vegetarian,daniel,raw,budget", 5, "£"),
        f("rainbow-salad", "Rainbow raw salad with seeds", "International", "lunch", "Red cabbage; carrot; beetroot; cucumber; peppers; sprouted lentils; sunflower & pumpkin seeds; lemon-olive oil dressing", 380, 13, 32, 23, 13, "1 large bowl", "Grate and slice the vegetables, add sprouted lentils and seeds, dress.", "None common", "vegan,vegetarian,daniel,gf,raw,diabetic", 15, "££"),
        f("sprout-wrap", "Lettuce wraps with avocado & sprouts", "International", "dinner", "Large lettuce leaves; avocado; sprouted mung beans; tomato; cucumber; lime", 330, 10, 22, 23, 12, "4 wraps", "Fill leaves with mashed avocado, sprouts and veg.", "None common", "vegan,vegetarian,daniel,gf,raw,diabetic", 10, "££"),
        f("soaked-nuts", "Soaked almonds & dates", "International", "snack", "Almonds soaked overnight; dates", 220, 6, 22, 13, 4, "15 almonds + 2 dates", "Soak almonds overnight in water, drain.", "Tree nuts", "vegan,vegetarian,daniel,gf,raw", 2, "££"),
        f("green-smoothie", "Green smoothie", "International", "breakfast", "Spinach; banana; pineapple; ginger; chia; water", 250, 6, 46, 5, 9, "400ml", "Blend until smooth.", "None common", "vegan,vegetarian,daniel,gf,raw", 5, "£"),
        f("gazpacho", "Gazpacho (cold tomato soup)", "European", "lunch", "Ripe tomatoes; cucumber; pepper; garlic; olive oil; vinegar", 200, 4, 18, 13, 5, "1 bowl", "Blend everything and chill.", "None common", "vegan,vegetarian,gf,raw,diabetic", 10, "£"),
        f("avocado-tomato", "Avocado, tomato & onion salad", "Ghanaian", "snack", "Avocado; tomato; onion; lime; salt", 240, 3, 14, 20, 9, "1 bowl", "Chop and toss with lime.", "None common", "vegan,vegetarian,daniel,gf,raw,ghanaian,diabetic", 5, "£"),
        // ---- Fruit ----
        f("pawpaw", "Pawpaw (papaya) with lime", "Ghanaian", "breakfast", "Ripe pawpaw; lime", 120, 1, 30, 0, 5, "300g", "Slice and squeeze lime over.", "None", "vegan,vegetarian,daniel,gf,raw,fruit,ghanaian", 3, "£"),
        f("pineapple-orange", "Pineapple & orange bowl", "Ghanaian", "snack", "Pineapple; oranges", 150, 2, 38, 0, 5, "1 bowl", "Peel and chop.", "None", "vegan,vegetarian,daniel,gf,raw,fruit,ghanaian", 5, "£"),
        f("watermelon", "Watermelon & mint", "International", "snack", "Watermelon; mint", 90, 2, 22, 0, 1, "2 slices", "Slice and serve chilled.", "None", "vegan,vegetarian,daniel,gf,raw,fruit", 2, "£"),
        f("banana-mango", "Banana, mango & passion fruit", "International", "lunch", "Banana; mango; passion fruit", 250, 3, 62, 1, 7, "1 large bowl", "Slice and combine.", "None", "vegan,vegetarian,daniel,gf,raw,fruit", 5, "£"),
        f("berries-apple", "Berries & apple", "British", "dinner", "Strawberries; blueberries; apple; pear", 200, 2, 50, 1, 10, "1 large bowl", "Wash and slice.", "None", "vegan,vegetarian,daniel,gf,raw,fruit,british", 5, "££"),
        f("dates-figs", "Dates & figs", "International", "snack", "Dates; dried figs", 200, 2, 52, 0, 6, "3 dates + 2 figs", "Ready to eat.", "None", "vegan,vegetarian,daniel,gf,raw,fruit", 1, "££"),
        f("avocado-fruit", "Avocado & orange salad", "International", "lunch", "Avocado; oranges; lime", 300, 4, 30, 21, 12, "1 bowl", "Slice and combine. (Avocado is botanically a fruit.)", "None", "vegan,vegetarian,daniel,gf,raw,fruit", 5, "£"),
        // ---- Drinks / hydration ----
        f("sobolo", "Sobolo (unsweetened hibiscus drink)", "Ghanaian", "snack", "Dried hibiscus; ginger; cloves; pineapple peel; water", 20, 0, 5, 0, 0, "1 glass", "Boil hibiscus with ginger, cloves and pineapple peel; cool and strain. Flavour with fruit instead of sugar.", "None", "vegan,vegetarian,daniel,gf,ghanaian,diabetic,budget", 30, "£"),
        f("fruit-water", "Fruit-infused water", "International", "snack", "Water; lemon; cucumber; mint", 5, 0, 1, 0, 0, "1 litre", "Slice fruit into water and chill.", "None", "vegan,vegetarian,daniel,gf,raw,fruit,diabetic,budget", 2, "£"),
    )

    fun byId(id: String) = foods.firstOrNull { it.id == id }

    fun forDiet(dietId: String): List<Food> {
        val d = diets.firstOrNull { it.id == dietId } ?: return foods
        if (d.requires.isEmpty()) return foods
        return foods.filter { food -> d.requires.all { it in food.tags } }
    }

    /** Builds a 7-day plan (breakfast, lunch, dinner, snack) for the chosen diet, rotating options. */
    fun generateWeek(dietId: String, seed: Int = 0): Map<String, String> {
        val pool = forDiet(dietId)
        val out = HashMap<String, String>()
        for (meal in listOf("breakfast", "lunch", "dinner", "snack")) {
            var opts = pool.filter { it.meal == meal }
            if (opts.isEmpty()) opts = pool.filter { it.meal != "snack" || meal == "snack" }
            if (opts.isEmpty()) continue
            for (day in 0 until 7) out["$day-$meal"] = opts[(day + seed) % opts.size].id
        }
        return out
    }

    val mealTypes = listOf("breakfast", "lunch", "dinner", "snack")
    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    val hydration = listOf(
        "Most adults need about 6–8 glasses (1.5–2 litres) of fluid a day – more in hot weather, when active or when fasting.",
        "Water, unsweetened tea, sobolo without sugar and fruit-infused water all count.",
        "Pale-straw urine usually means you're well hydrated; dark urine means drink more.",
        "Limit sugary drinks, energy drinks and alcohol.",
        "During a water fast, sip steadily rather than drinking large amounts at once.",
    )

    val danielAcademy = listOf(
        "Lesson 1 – The story" to "Read Daniel 1. Daniel 'purposed in his heart' not to defile himself with the king's food and wine. After ten days of vegetables (pulse) and water, he and his friends looked healthier, and God gave them knowledge, skill, wisdom and understanding (Daniel 1:17).",
        "Lesson 2 – The 21-day fast" to "Read Daniel 10:2-3. Daniel mourned three weeks, eating no 'pleasant bread', meat or wine. Many churches follow a 21-day Daniel fast in January.",
        "Lesson 3 – What to eat" to "Fruits, vegetables, legumes (beans, lentils, peas, groundnuts), whole grains (brown rice, oats, millet, maize, whole-wheat), nuts, seeds, plant oils, herbs and spices. Water to drink.",
        "Lesson 4 – What to avoid" to "Meat, fish, eggs, dairy, sugar and sweeteners, white flour and refined grains, yeast bread, fried and processed foods, additives, caffeine, alcohol and fizzy drinks. (Interpretations vary – choose what honours God for you.)",
        "Lesson 5 – Protein" to "Plan beans, lentils, groundnuts, chickpeas, tofu and seeds at every meal to keep up protein and energy.",
        "Lesson 6 – Ghanaian Daniel meals" to "Tom brown or koko with groundnuts; kontomire stew (no fish) with yam; red-red with boiled plantain; light vegetable soup; brown-rice jollof; moi moi; roasted plantain and groundnuts; fresh fruit.",
        "Lesson 7 – Shopping & batch cooking" to "Cook a big pot of beans and a pot of tomato-onion base on day 1 and use them across the week. Use the meal planner to build a shopping list.",
        "Lesson 8 – Spiritual focus" to "The fast is about consecration, not the menu. Pair it with daily reading in Daniel and prayer for wisdom and understanding.",
    )
}
