// NT42 prototype - TEMPORARY DEMO CONTENT for the Dec 4 build.
//
// Everything the study team will replace lives in this one file. It is copied into Room
// the first time the app starts (DemoSeeder), and every screen reads it back from Room.
// To change content: edit it here, then uninstall the app (or clear its storage) so it is re-seeded.
package com.mycompany.ntwelcomeloginscreen.data.demo

data class DemoChannel(val name: String, val description: String, val welcomeMessage: String)
data class DemoTip(val releaseWeek: Int, val title: String, val content: String)
data class DemoTriviaQuestion(val text: String, val options: List<String>, val correctIndex: Int)
data class CheckInQuestion(val id: String, val text: String, val options: List<String>)

object DemoContent {

    /** Study week given to every newly registered participant in this prototype. */
    const val CURRENT_STUDY_WEEK = 10

    /** Seeded account that posts the study-team chat messages and owns tips/channels. It can't log in. */
    const val STUDY_TEAM_EMAIL = "studyteam@example.com"

    /** Demo delivery: this many days after registration, at this time. */
    const val DELIVERY_DAYS_AFTER_REGISTRATION = 3L
    const val DELIVERY_HOUR = 10
    const val DELIVERY_MINUTE = 0

    /** Fixed chat channels (participants can't create new ones in this version). */
    val CHAT_CHANNELS = listOf(
        DemoChannel(
            name = "Education",
            description = "Learning materials from the research team",
            welcomeMessage = "Welcome to Education! The study team will share learning materials here."
        ),
        DemoChannel(
            name = "Group Forum",
            description = "Talk with other participants",
            welcomeMessage = "Welcome! Feel free to introduce yourself and say hello."
        ),
        DemoChannel(
            name = "Study Notes",
            description = "Notes and updates from the study team",
            welcomeMessage = "Study notes and updates will be posted here."
        )
    )

    /**
     * Weekly tips. Existing team-written content, unchanged apart from spelling fixes.
     * The first paragraph is shown on the tip card; the whole text on the detail page.
     */
    val TIPS = listOf(
        DemoTip(
            releaseWeek = 7,
            title = "Ginger tea for nausea",
            content = "Steep fresh ginger in hot water for 5-10 minutes.\n\n" +
                "Ginger is a gentle, popular home remedy for an upset stomach. Slice a thumb-sized " +
                "piece of fresh ginger, pour hot water over it and let it steep for 5 to 10 minutes. " +
                "Sip slowly. Add a little lemon or honey if you like."
        ),
        DemoTip(
            releaseWeek = 8,
            title = "Overnight oats",
            content = "A no-cook breakfast you make the night before.\n\n" +
                "A creamy, filling breakfast that is ready when you wake up.\n\n" +
                "Ingredients\n" +
                "• 1/2 cup of rolled oats\n" +
                "• 1/2 cup milk or plant milk\n" +
                "• 1/4 cup of plain yogurt\n" +
                "• 1 tablespoon chia seeds\n" +
                "• Fresh fruit to top\n\n" +
                "Steps\n" +
                "1. Mix the oats, milk, yogurt and chia seeds in a jar.\n" +
                "2. Cover and put it in the fridge overnight.\n" +
                "3. In the morning, stir and add fresh fruit."
        ),
        DemoTip(
            releaseWeek = 9,
            title = "Read the unit price",
            content = "Compare the price per ounce, not the sticker price.\n\n" +
                "The small label under an item shows its unit price (price per ounce or per 100g). " +
                "Use it to compare different sizes and brands fairly; the bigger package is not " +
                "always the cheaper one."
        ),
        DemoTip(
            releaseWeek = 10,
            title = "What is fibre?",
            content = "Why fibre helps your digestion and keeps you full.\n\n" +
                "Fibre is the part of plant foods your body cannot fully digest. It helps digestion, " +
                "keeps you feeling full and supports steady energy. Good sources are beans, lentils, " +
                "oats, vegetables, fruits and whole grains. Increase fibre slowly and drink plenty of water."
        )
    )

    /** The five temporary trivia questions from the Dec 4 plan (Task 10). */
    val TRIVIA_QUESTIONS = listOf(
        DemoTriviaQuestion(
            "Which nutrient helps prevent neural tube defects?",
            listOf("Folate", "Vitamin C", "Sodium", "Fiber"), correctIndex = 0
        ),
        DemoTriviaQuestion(
            "Which nutrient helps build and repair body tissues?",
            listOf("Protein", "Sodium", "Sugar", "Water"), correctIndex = 0
        ),
        DemoTriviaQuestion(
            "Which mineral is commonly associated with healthy bones and teeth?",
            listOf("Calcium", "Sodium", "Iron", "Potassium"), correctIndex = 0
        ),
        DemoTriviaQuestion(
            "Which beverage is generally the basic choice for hydration?",
            listOf("Water", "Soda", "Energy drink", "Syrup"), correctIndex = 0
        ),
        DemoTriviaQuestion(
            "Which nutrient is a major source of energy for the body?",
            listOf("Carbohydrates", "Water", "Minerals", "Vitamins"), correctIndex = 0
        )
    )

    /** Temporary weekly check-in questions from the Dec 4 plan (Task 6A). Not research questions. */
    val CHECK_IN_QUESTIONS = listOf(
        CheckInQuestion(
            id = "experience",
            text = "How would you rate this week's check-in experience?",
            options = listOf("Easy", "Okay", "Difficult")
        ),
        CheckInQuestion(
            id = "follow_up",
            text = "Would you like the study team to follow up with you?",
            options = listOf("Yes", "No")
        )
    )
}

/** Values stored in reminders.reminderType for the three Reminders cards. */
object ReminderTypes {
    const val CHECK_IN = "check_in"
    const val VITAMIN = "vitamin"
    const val DELIVERY = "delivery"
}
