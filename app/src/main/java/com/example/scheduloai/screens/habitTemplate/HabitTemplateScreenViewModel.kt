package com.example.scheduloai.screens.habitTemplate

import androidx.lifecycle.ViewModel
import com.example.scheduloai.model.habitModel.GroupedHabit
import com.example.scheduloai.model.habitModel.HabitDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HabitTemplateScreenViewModel @Inject constructor()  : ViewModel() {

    fun getAllHabitSection(): List<GroupedHabit> {
        return listOf(
            GroupedHabit(
                title = "Recommended for you",
                listOf(
                    HabitDetails(
                        title = "Wake Up on Time",
                        emoji = "🌞",
                        description = "Start your day early and build a consistent morning routine.",
                        goalNumber = 7,
                        goalUnit = "am",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Plan Tomorrow",
                        emoji = "🗒️",
                        description = "Prepare your schedule to stay organized and productive.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Take Breaks",
                        emoji = "⏳",
                        description = "Pause regularly to rest your mind and improve focus.",
                        goalNumber = 30,
                        goalUnit = "min",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Deep Work",
                        emoji = "🧑‍💻",
                        description = "Engage in uninterrupted, focused work sessions.",
                        goalNumber = 3,
                        goalUnit = "hr",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Clean up Email",
                        emoji = "✉️",
                        description = "Keep your inbox tidy for better communication.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    )
                )
            ),

            GroupedHabit(
                title = "Most Popular",
                listOf(
                    HabitDetails(
                        title = "Read a Book",
                        emoji = "📖",
                        description = "Expand your knowledge and relax by reading daily.",
                        goalNumber = 30,
                        goalUnit = "min",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Take a Cold Shower",
                        emoji = "🚿",
                        description = "Boost alertness and circulation with cold showers.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Take Vitamins",
                        emoji = "️💊️",
                        description = "Support your health by remembering your vitamins.",
                        goalNumber = 3,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Go For a Walk",
                        emoji = "🚶",
                        description = "Improve your mood and fitness with daily walks.",
                        goalNumber = 30,
                        goalUnit = "min",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Pray",
                        emoji = "🙏",
                        description = "Connect spiritually and find inner peace.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Self study",
                        emoji = "📚",
                        description = "Dedicate time for personal learning and growth.",
                        goalNumber = 1,
                        goalUnit = "hr",
                        notificationTime = ""
                    )
                )
            ),

            GroupedHabit(
                title = "Mental Wellbeing",
                habits = listOf(
                    HabitDetails(
                        title = "Meditate",
                        emoji = "🧘",
                        description = "Calm your mind and reduce stress through meditation.",
                        goalNumber = 30,
                        goalUnit = "min",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Gratitude Journal",
                        emoji = "📓",
                        description = "Write down things you’re thankful for each day.",
                        goalNumber = 1,
                        goalUnit = "entry",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Breathing Exercises",
                        emoji = "🌬️",
                        description = "Practice mindful breathing to relax and focus.",
                        goalNumber = 10,
                        goalUnit = "min",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Digital Detox",
                        emoji = "📵",
                        description = "Take breaks from screens to recharge and refresh.",
                        goalNumber = 2,
                        goalUnit = "hr",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Listen to Music",
                        emoji = "🎧",
                        description = "Boost mood and relax with your favorite tunes.",
                        goalNumber = 30,
                        goalUnit = "min",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Spend Time in Nature",
                        emoji = "🌿",
                        description = "Connect with nature to reduce stress and improve wellbeing.",
                        goalNumber = 30,
                        goalUnit = "min",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Do Yoga",
                        emoji = "🧘‍♂️",
                        description = "Enhance flexibility and mental clarity with yoga.",
                        goalNumber = 1,
                        goalUnit = "hr",
                        notificationTime = ""
                    )
                )
            ),

            GroupedHabit(
                title = "Productivity",
                habits = listOf(
                    HabitDetails(
                        title = "Plan Your Day",
                        emoji = "🗓️",
                        description = "Organize tasks and priorities for a productive day.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Clean Workspace",
                        emoji = "🧹",
                        description = "Keep your workspace tidy to improve focus.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Focus Sessions (Pomodoro)",
                        emoji = "🍅",
                        description = "Use timed focus sessions to boost productivity.",
                        goalNumber = 4,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Set Daily Goals",
                        emoji = "✅",
                        description = "Define clear goals to guide your daily efforts.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Review Your Goals",
                        emoji = "📊",
                        description = "Reflect on your progress and adjust your plans.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    )
                )
            ),

            GroupedHabit(
                title = "Social",
                habits = listOf(
                    HabitDetails(
                        title = "Call a Friend",
                        emoji = "📞",
                        description = "Stay connected by reaching out to friends.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Spend Time with Family",
                        emoji = "👨‍👩‍👧‍👦",
                        description = "Build strong bonds by spending quality time.",
                        goalNumber = 30,
                        goalUnit = "min",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Meet Someone New",
                        emoji = "🤝",
                        description = "Expand your social circle by meeting new people.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Send a Thank You Message",
                        emoji = "💌",
                        description = "Express gratitude through thoughtful messages.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Compliment Someone",
                        emoji = "😊",
                        description = "Brighten someone’s day with a genuine compliment.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Help Someone",
                        emoji = "🤗",
                        description = "Make a positive impact by offering support.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Join a Community Activity",
                        emoji = "🏘️",
                        description = "Engage and connect with your local community.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    )
                )
            ),

            GroupedHabit(
                title = "Body Care",
                habits = listOf(
                    HabitDetails(
                        title = "Take a Shower",
                        emoji = "🚿",
                        description = "Maintain personal hygiene with daily showers.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Skincare Routine",
                        emoji = "🧴",
                        description = "Care for your skin to keep it healthy.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Brush Teeth",
                        emoji = "🪥",
                        description = "Practice good oral hygiene twice a day.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Floss",
                        emoji = "🦷",
                        description = "Clean between teeth to prevent plaque buildup.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Stretch Muscles",
                        emoji = "🤸",
                        description = "Improve flexibility and reduce tension.",
                        goalNumber = 30,
                        goalUnit = "min",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Apply Sunscreen",
                        emoji = "🌞",
                        description = "Protect your skin from harmful UV rays.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Drink Water",
                        emoji = "💧",
                        description = "Stay hydrated by drinking enough water daily.",
                        goalNumber = 3,
                        goalUnit = "liter",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Clip Nails",
                        emoji = "💅",
                        description = "Keep nails clean and trimmed.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Use Deodorant",
                        emoji = "🧼",
                        description = "Stay fresh and odor-free throughout the day.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    )
                )
            ),

            GroupedHabit(
                title = "Other",
                habits = listOf(
                    HabitDetails(
                        title = "Track Expenses",
                        emoji = "💰",
                        description = "Manage your budget by monitoring spending.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Practice a Hobby",
                        emoji = "🎨",
                        description = "Dedicate time to activities you enjoy.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Limit Sugar Intake",
                        emoji = "🍬",
                        description = "Reduce sugar for better health.",
                        goalNumber = 1,
                        goalUnit = "count",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Sleep Early",
                        emoji = "🛌",
                        description = "Improve rest by going to bed on time.",
                        goalNumber = 10,
                        goalUnit = "pm",
                        notificationTime = ""
                    ),
                    HabitDetails(
                        title = "Avoid Screen Before Bed",
                        emoji = "📴",
                        description = "Reduce screen time before sleep for better rest.",
                        goalNumber = 1,
                        goalUnit = "hr",
                        notificationTime = ""
                    )
                )
            )
        )
    }


}