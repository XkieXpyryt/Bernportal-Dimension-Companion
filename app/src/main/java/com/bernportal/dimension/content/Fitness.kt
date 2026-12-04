package com.bernportal.dimension.content

data class Exercise(
    val id: String,
    val name: String,
    val place: String,          // home, gym, both
    val level: Int,             // 1 beginner, 2 intermediate, 3 advanced
    val muscles: String,
    val steps: List<String>,
    val dose: String,
    val seconds: Int,           // work time used by the workout player
    val rest: Int,
    val safety: String,
    val modification: String,
    val equipment: String,
    val lowImpact: Boolean,
    val kind: String,           // strength, cardio, mobility, core, warmup, cooldown
)

data class Workout(val id: String, val title: String, val place: String, val level: Int, val description: String, val exercises: List<String>, val rounds: Int = 1)

object FitnessLib {
    const val disclaimer = "Check with your GP before starting a new exercise programme if you have a medical condition, are pregnant, or haven't exercised for a long time. Stop if you feel pain, dizziness, chest pain or unusual breathlessness."

    private fun e(id: String, name: String, place: String, level: Int, muscles: String, steps: String, dose: String, sec: Int, rest: Int, safety: String, mod: String, eq: String, low: Boolean, kind: String) =
        Exercise(id, name, place, level, muscles, steps.split("|").map { it.trim() }, dose, sec, rest, safety, mod, eq, low, kind)

    val exercises: List<Exercise> = listOf(
        // Warm-up / cool-down
        e("march", "Marching on the spot", "both", 1, "Legs, heart", "Stand tall|Lift knees alternately to hip height if comfortable|Swing arms naturally", "1–2 minutes", 60, 10, "Keep breathing steadily.", "Hold a chair; lift knees lower.", "None", true, "warmup"),
        e("arm-circles", "Arm circles", "both", 1, "Shoulders", "Arms out to the sides|Small circles forward 15 seconds|Then backwards", "30 seconds", 30, 10, "Keep shoulders relaxed.", "Do one arm at a time.", "None", true, "warmup"),
        e("hip-circles", "Hip circles", "both", 1, "Hips, lower back", "Hands on hips, feet apart|Circle hips slowly one way, then the other", "30 seconds", 30, 10, "Move gently.", "Smaller circles.", "None", true, "warmup"),
        e("hamstring-stretch", "Standing hamstring stretch", "both", 1, "Hamstrings", "Place one heel forward, toes up|Hinge forward at the hips with a straight back|Hold, then switch", "30 seconds each side", 60, 10, "No bouncing.", "Do it seated on a chair edge.", "None", true, "cooldown"),
        e("quad-stretch", "Quad stretch", "both", 1, "Thighs", "Hold a wall|Bend one knee and hold the ankle behind you|Knees together, hold, switch", "30 seconds each side", 60, 10, "Don't pull hard on the knee.", "Lie on your side to do it.", "Wall or chair", true, "cooldown"),
        e("child-pose", "Child's pose with prayer", "home", 1, "Back, hips", "Kneel, sit back on heels|Stretch arms forward on the floor|Breathe and pray quietly", "45 seconds", 45, 10, "Avoid if knees hurt.", "Sit on a chair and lean forward onto your thighs.", "Mat", true, "cooldown"),
        // Strength – home
        e("wall-push", "Wall press-up", "home", 1, "Chest, arms, shoulders", "Stand arm's length from a wall|Hands on wall at shoulder height|Bend elbows to bring chest towards the wall|Push back", "10–15 reps", 40, 20, "Keep body straight.", "Stand closer to the wall.", "Wall", true, "strength"),
        e("knee-push", "Knee press-up", "home", 2, "Chest, arms, core", "Kneel, hands under shoulders|Lower chest towards floor|Push up, body straight from knees to head", "8–12 reps", 40, 20, "Don't let hips sag.", "Use a wall or table edge.", "Mat", true, "strength"),
        e("push-up", "Press-up", "home", 3, "Chest, arms, core", "Plank position, hands under shoulders|Lower chest to just above floor|Push back up", "10–20 reps", 45, 20, "Keep a straight line from head to heels.", "Knee press-up.", "None", false, "strength"),
        e("chair-squat", "Sit-to-stand (chair squat)", "home", 1, "Legs, glutes", "Sit at the front of a chair|Feet hip-width apart|Stand up without using hands if you can|Sit back down slowly", "10–15 reps", 40, 20, "Knees follow toes.", "Use hands on thighs to help.", "Chair", true, "strength"),
        e("squat", "Bodyweight squat", "both", 2, "Legs, glutes, core", "Feet shoulder-width apart|Sit back and down as if into a chair|Chest up, knees over toes|Stand up", "12–20 reps", 45, 20, "Keep heels down.", "Chair squat.", "None", true, "strength"),
        e("lunge", "Reverse lunge", "both", 2, "Legs, glutes, balance", "Step one foot back|Lower back knee towards floor|Push through the front heel to return|Alternate legs", "8–12 each leg", 45, 20, "Front knee stays over ankle.", "Hold a chair; take smaller steps.", "None", true, "strength"),
        e("glute-bridge", "Glute bridge", "home", 1, "Glutes, lower back, hamstrings", "Lie on back, knees bent, feet flat|Squeeze glutes and lift hips|Hold 2 seconds, lower", "12–15 reps", 40, 20, "Don't arch your lower back.", "Smaller lift.", "Mat", true, "strength"),
        e("calf-raise", "Calf raises", "both", 1, "Calves, balance", "Hold a wall|Rise onto your toes|Lower slowly", "15–20 reps", 40, 15, "Move slowly.", "Seated calf raises.", "Wall", true, "strength"),
        e("chair-dip", "Chair tricep dip", "home", 2, "Arms (triceps), shoulders", "Sit on edge of a sturdy chair, hands beside hips|Slide off and bend elbows to lower|Push back up", "8–12 reps", 40, 20, "Keep shoulders down; stop if they hurt.", "Keep feet closer, bend knees.", "Sturdy chair", true, "strength"),
        e("water-bottle-row", "Bottle or bag row", "home", 1, "Back, arms", "Hold water bottles or a bag|Hinge forward slightly, back straight|Pull elbows back, squeeze shoulder blades|Lower slowly", "12 reps", 40, 20, "Keep back flat.", "Seated version, leaning forward.", "Water bottles / bag", true, "strength"),
        // Core
        e("dead-bug", "Dead bug", "home", 1, "Core", "Lie on back, arms up, knees bent at 90°|Lower opposite arm and leg slowly|Return and switch", "8 each side", 40, 20, "Keep lower back pressed down.", "Move only the legs.", "Mat", true, "core"),
        e("plank", "Plank", "both", 2, "Core, shoulders", "Forearms on floor, elbows under shoulders|Body in a straight line|Hold", "20–45 seconds", 30, 20, "Don't hold your breath.", "Plank on knees or against a table.", "Mat", true, "core"),
        e("bird-dog", "Bird dog", "home", 1, "Core, back", "On hands and knees|Extend opposite arm and leg|Hold 2 seconds, switch", "8 each side", 40, 20, "Keep hips level.", "Lift only arms or only legs.", "Mat", true, "core"),
        e("seated-twist", "Seated knee lifts", "home", 1, "Core, hip flexors", "Sit tall on a chair|Lift one knee, lower, then the other", "10 each side", 40, 15, "Sit upright.", "Smaller lifts.", "Chair", true, "core"),
        e("mountain-climber", "Mountain climbers", "home", 3, "Core, cardio", "High plank position|Drive knees towards chest alternately, quickly", "20–30 seconds", 30, 30, "Keep hips low.", "Slow, stepping version.", "None", false, "cardio"),
        // Cardio
        e("step-touch", "Step touch", "home", 1, "Cardio, legs", "Step to the side and bring feet together|Repeat to the other side|Add arm swings", "1 minute", 60, 15, "Light on your feet.", "Smaller steps.", "None", true, "cardio"),
        e("jumping-jack", "Jumping jacks", "home", 2, "Cardio, full body", "Jump feet out while raising arms|Jump back in", "30–45 seconds", 40, 20, "Land softly.", "Low-impact: step one foot out at a time.", "None", false, "cardio"),
        e("high-knees", "High knees", "home", 3, "Cardio, legs", "Run on the spot lifting knees high", "30 seconds", 30, 30, "Land on the balls of your feet.", "Marching.", "None", false, "cardio"),
        e("brisk-walk", "Brisk walk", "both", 1, "Heart, legs", "Walk fast enough to raise your breathing but still talk", "10–30 minutes", 600, 0, "Wear supportive shoes.", "Slower pace, shorter time.", "None / treadmill", true, "cardio"),
        e("treadmill", "Treadmill intervals", "gym", 2, "Heart, legs", "Warm up 5 minutes walking|Alternate 1 minute brisk / 1 minute easy|Cool down 5 minutes", "20 minutes", 1200, 0, "Use the safety clip.", "Walking only, gentle incline.", "Treadmill", true, "cardio"),
        e("bike", "Stationary bike", "gym", 1, "Heart, legs", "Adjust seat to hip height|Pedal at steady pace|Add resistance gradually", "15–30 minutes", 900, 0, "Keep knees slightly bent at the bottom.", "Lower resistance.", "Exercise bike", true, "cardio"),
        e("elliptical", "Cross-trainer (elliptical)", "gym", 1, "Heart, full body", "Hold handles, stand tall|Steady rhythm|Increase resistance gradually", "15–20 minutes", 900, 0, "Low impact on joints.", "Shorter session.", "Cross-trainer", true, "cardio"),
        // Gym strength
        e("goblet-squat", "Goblet squat", "gym", 2, "Legs, glutes, core", "Hold a dumbbell at your chest|Squat down between your knees|Stand up", "3 × 10", 45, 60, "Keep chest up.", "Bodyweight squat.", "Dumbbell", true, "strength"),
        e("leg-press", "Leg press machine", "gym", 1, "Legs, glutes", "Feet hip-width on platform|Lower until knees at about 90°|Press up without locking knees", "3 × 12", 45, 60, "Don't lock out knees.", "Lighter weight, smaller range.", "Leg press", true, "strength"),
        e("chest-press", "Chest press machine", "gym", 1, "Chest, arms", "Adjust seat so handles are at chest height|Press forward|Return slowly", "3 × 12", 45, 60, "Control the return.", "Lighter weight.", "Chest press machine", true, "strength"),
        e("lat-pulldown", "Lat pulldown", "gym", 1, "Back, arms", "Grip bar wider than shoulders|Pull to upper chest|Return slowly", "3 × 12", 45, 60, "Don't pull behind your neck.", "Lighter weight.", "Lat pulldown", true, "strength"),
        e("db-row", "Single-arm dumbbell row", "gym", 2, "Back, arms", "One knee and hand on bench|Pull dumbbell to hip|Lower slowly", "3 × 10 each", 45, 60, "Keep back flat.", "Lighter weight.", "Dumbbell, bench", true, "strength"),
        e("db-press", "Dumbbell shoulder press", "gym", 2, "Shoulders, arms", "Sit tall holding dumbbells at shoulders|Press overhead|Lower slowly", "3 × 10", 45, 60, "Don't arch your back.", "Lighter weights or one arm at a time.", "Dumbbells", true, "strength"),
        e("rdl", "Romanian deadlift (dumbbells)", "gym", 3, "Hamstrings, glutes, back", "Hold dumbbells in front of thighs|Hinge at hips, soft knees, back flat|Lower to mid-shin, stand up", "3 × 10", 45, 75, "Never round your back. Learn with light weights.", "Glute bridge.", "Dumbbells", true, "strength"),
        e("cable-woodchop", "Cable wood-chop", "gym", 2, "Core, obliques", "Set cable high|Pull diagonally across your body to the opposite hip|Return slowly", "3 × 10 each side", 45, 45, "Rotate from your torso, not your lower back.", "Use a resistance band.", "Cable machine", true, "core"),
        // Chair / limited mobility
        e("seated-march", "Seated marching", "home", 1, "Legs, heart", "Sit tall on a chair|March feet alternately|Swing arms", "1–2 minutes", 60, 15, "Keep back supported.", "Lift heels only.", "Chair", true, "cardio"),
        e("seated-punch", "Seated arm punches", "home", 1, "Arms, shoulders, heart", "Sit tall|Punch forward alternately|Then punch upward", "1 minute", 60, 15, "Don't lock elbows.", "Slower pace.", "Chair", true, "cardio"),
        e("seated-leg-ext", "Seated leg extension", "home", 1, "Thighs", "Sit tall|Straighten one leg, hold 2 seconds|Lower; switch", "10 each leg", 40, 15, "Move slowly.", "Smaller range.", "Chair", true, "strength"),
        e("neck-shoulder", "Neck & shoulder release", "home", 1, "Neck, shoulders", "Sit tall|Roll shoulders back 5 times|Gently tilt ear towards shoulder, hold, switch", "1 minute", 60, 10, "Never force the neck.", "Shoulder rolls only.", "Chair", true, "mobility"),
        e("cat-cow", "Cat-cow", "home", 1, "Spine", "On hands and knees|Round your back up, then let it dip gently|Move with your breath", "8 slow reps", 40, 10, "Move gently.", "Seated version with hands on knees.", "Mat", true, "mobility"),
    )

    fun ex(id: String) = exercises.firstOrNull { it.id == id }

    val workouts: List<Workout> = listOf(
        Workout("home-beg", "Home beginner full body", "home", 1, "A gentle 15-minute routine with warm-up and cool-down.",
            listOf("march", "arm-circles", "wall-push", "chair-squat", "glute-bridge", "water-bottle-row", "dead-bug", "calf-raise", "hamstring-stretch", "child-pose")),
        Workout("home-int", "Home intermediate strength", "home", 2, "Bodyweight circuit, 2 rounds.",
            listOf("march", "hip-circles", "knee-push", "squat", "lunge", "chair-dip", "plank", "bird-dog", "jumping-jack", "quad-stretch", "child-pose"), 2),
        Workout("home-adv", "Home advanced HIIT", "home", 3, "High-intensity circuit, 3 rounds. Not during restrictive fasting.",
            listOf("march", "arm-circles", "push-up", "squat", "mountain-climber", "lunge", "high-knees", "plank", "hamstring-stretch"), 3),
        Workout("low-impact", "Low-impact cardio", "home", 1, "Joint-friendly movement to raise your heart rate.",
            listOf("march", "step-touch", "seated-punch", "step-touch", "calf-raise", "step-touch", "hamstring-stretch")),
        Workout("chair", "Chair workout", "home", 1, "For limited mobility or older adults – everything is seated or supported.",
            listOf("seated-march", "neck-shoulder", "seated-punch", "seated-leg-ext", "seated-twist", "chair-squat", "seated-march")),
        Workout("core", "Core strengthening", "home", 1, "10 minutes for a stronger core and back.",
            listOf("cat-cow", "dead-bug", "bird-dog", "glute-bridge", "plank", "child-pose")),
        Workout("mobility", "Mobility & stretching", "home", 1, "Gentle stretching – suitable during a fast.",
            listOf("neck-shoulder", "arm-circles", "hip-circles", "cat-cow", "hamstring-stretch", "quad-stretch", "child-pose")),
        Workout("gym-full", "Gym full-body machines", "gym", 1, "Machine-based full body for beginners.",
            listOf("bike", "leg-press", "chest-press", "lat-pulldown", "cable-woodchop", "hamstring-stretch")),
        Workout("gym-strength", "Gym strength (free weights)", "gym", 2, "Dumbbell strength session.",
            listOf("elliptical", "goblet-squat", "db-row", "db-press", "rdl", "plank", "quad-stretch")),
        Workout("gym-cardio", "Gym cardio", "gym", 1, "Steady cardio on treadmill, bike or cross-trainer.",
            listOf("treadmill", "bike", "hamstring-stretch")),
        Workout("walk", "Walking programme session", "both", 1, "A brisk walk – or a prayer walk (see Meditation).",
            listOf("march", "brisk-walk", "hamstring-stretch", "calf-raise")),
    )

    fun workout(id: String) = workouts.firstOrNull { it.id == id }

    data class Programme(val id: String, val title: String, val days: Int, val description: String)

    val programmes = listOf(
        Programme("p7", "7-day movement challenge", 7, "Move a little every day: walks, gentle workouts and stretching."),
        Programme("p14", "14-day activity challenge", 14, "Build a habit with alternating walks and home workouts."),
        Programme("p30", "30-day fitness programme", 30, "Progress from beginner to intermediate with rest days built in."),
        Programme("p60", "60-day fitness programme", 60, "Strength, cardio and mobility with gradual progression."),
        Programme("p90", "90-day sustainable lifestyle", 90, "A balanced routine you can keep for life – no crash approaches."),
        Programme("pwm", "Beginner weight-management", 28, "Walking, strength and nutrition habits. Results vary and are not promised."),
    )

    /** Workout for day n (1-based) of a programme. Every 4th and 7th day is rest or gentle mobility. */
    fun programmeDay(p: Programme, day: Int, level: String): String {
        if (day % 7 == 0) return "rest"
        if (day % 4 == 0) return "mobility"
        val phase = day * 3 / maxOf(p.days, 1)  // 0,1,2
        val base = when (level) { "advanced" -> 2; "intermediate" -> 1; else -> 0 } + if (p.days >= 30) phase else 0
        val rotation = listOf(
            listOf("home-beg", "walk", "low-impact", "core"),
            listOf("home-int", "walk", "low-impact", "core", "gym-full"),
            listOf("home-int", "gym-strength", "walk", "core", "gym-cardio"),
            listOf("home-adv", "gym-strength", "walk", "core", "gym-cardio"),
            listOf("home-adv", "gym-strength", "home-int", "gym-cardio"),
        )
        val r = rotation[base.coerceIn(0, rotation.size - 1)]
        return r[day % r.size]
    }

    val fastingGuidance = listOf(
        "During food-free or restrictive fasts, choose gentle activity: walking, stretching, mobility or a prayer walk.",
        "Avoid HIIT, heavy weights and long runs while fasting from food.",
        "Drink water before, during and after exercise.",
        "Schedule harder workouts for eating days, ideally after a meal.",
        "Stop and rest if you feel dizzy, faint, weak, shaky or unwell. Do not exercise again that day.",
        "If you have diabetes, a heart condition or take regular medication, speak to your GP about exercise and fasting.",
    )
}
