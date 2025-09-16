package com.example.scheduloai.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.time.LocalDate

object UserPreferences {

    private const val PREF_NAME = "user_settings"

    // weekly reset day / Start of the week
    private const val RESET_DAY_KEY = "weekly_reset_day"
    private const val LAST_RESET_DATE_KEY = "last_reset_date"

    // theme
    private const val THEME_KEY = "app_theme"

    // Default Time Format
    private const val TIME_FORMAT_KEY = "default_time_format"

    // Habit Reminder
    private const val HABIT_REMINDER_KEY = "habit_reminder_state"

    // Goal Reminder
    private const val GOAL_REMINDER_KEY = "goal_reminder_state"

    // Schedule Reminder
    private const val SCHEDULE_REMINDER_KEY = "schedule_reminder_state"

    // Auto reset Weekly Tasks
    private const val AUTO_RESET_WEEKLY_TASKS_KEY = "auto_reset_weekly_tasks"

    // Onboarding State
    private const val ONBOARDING_STATE = "onboarding_state"


    // Schedule Reset functions / Start of the week ---------------------------------

    fun saveResetDay(context: Context, day: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(RESET_DAY_KEY, day) }
    }

    fun getResetDay(context: Context): Flow<String> = callbackFlow {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if(key == RESET_DAY_KEY){
                trySend(prefs.getString(RESET_DAY_KEY, "Sunday") ?: "Sunday")
            }
        }

        prefs.registerOnSharedPreferenceChangeListener(listener)

        // Emit current value immediately
        trySend(prefs.getString(RESET_DAY_KEY, "Sunday") ?: "Sunday")

        awaitClose{
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }


    fun getLastResetDate(context: Context): LocalDate {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val savedDate = prefs.getString(LAST_RESET_DATE_KEY, null)
        return savedDate?.let { LocalDate.parse(it) } ?: LocalDate.MIN
    }

    fun saveLastResetDate(context: Context, date: LocalDate) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(LAST_RESET_DATE_KEY, date.toString()) }
    }


    // Theme functions ---------------------------------------------------------------

    fun getTheme(context: Context): Flow<String> = callbackFlow {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == THEME_KEY) {
                trySend(prefs.getString(THEME_KEY, "Automatic") ?: "Automatic")
            }
        }

        prefs.registerOnSharedPreferenceChangeListener(listener)

        // Emit current value immediately
        trySend(prefs.getString(THEME_KEY, "Automatic") ?: "Automatic")

        awaitClose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    fun saveTheme(context: Context, theme: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(THEME_KEY, theme) }
    }



    // Default Time Format functions ------------------------------------------------

    fun getTimeFormat(context: Context): Flow<String> = callbackFlow {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if(key == TIME_FORMAT_KEY){
                trySend(prefs.getString(TIME_FORMAT_KEY, "12 Hour") ?: "12 Hour")
            }
        }

        prefs.registerOnSharedPreferenceChangeListener(listener)

        // Emit current value immediately
        trySend(prefs.getString(TIME_FORMAT_KEY, "12 Hour") ?: "12 Hour")

        awaitClose{
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }



    fun getTimeFormatOnce(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(TIME_FORMAT_KEY, "12 Hour").toString()
    }

    fun saveTimeFormat(context: Context, newFormat: String){
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(TIME_FORMAT_KEY, newFormat)}
    }


    // Habit Reminder functions ------------------------------------------------

    fun getHabitReminderState(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(HABIT_REMINDER_KEY, true)

    }

    fun saveHabitReminderState(context: Context, newState: Boolean){
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(HABIT_REMINDER_KEY, newState)}

        Log.d("SharedPreferences", "saveHabitReminderState: new habit state is set to $newState")
    }



    // Goal Reminder functions ------------------------------------------------

    fun getGoalReminderState(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(GOAL_REMINDER_KEY, true)
    }

    fun saveGoalReminderState(context: Context, newState: Boolean){
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(GOAL_REMINDER_KEY, newState)}
    }


    // Schedule Reminder functions ------------------------------------------------

    fun getScheduleReminderState(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(SCHEDULE_REMINDER_KEY, true)
    }

    fun saveScheduleReminderState(context: Context, newState: Boolean){
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(SCHEDULE_REMINDER_KEY, newState)}
    }


    // Auto Reset Weekly Tasks

    fun getAutoResetWeeklyTasksState(context: Context): Boolean{
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(AUTO_RESET_WEEKLY_TASKS_KEY, true)
    }

    fun saveAutoResetWeeklyTasksState(context: Context, newState: Boolean){
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(AUTO_RESET_WEEKLY_TASKS_KEY, newState) }
    }


    // Onboarding screen State
    fun getOnboardingScreenState(context: Context): Boolean{
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(ONBOARDING_STATE, true)
    }

    fun saveOnboardingScreenState(context: Context, newState: Boolean){
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(ONBOARDING_STATE, newState) }
    }

}
