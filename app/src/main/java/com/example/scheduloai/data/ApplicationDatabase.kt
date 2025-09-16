package com.example.scheduloai.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.scheduloai.data.dao.GoalDao
import com.example.scheduloai.data.dao.GoalStepDao
import com.example.scheduloai.data.dao.HabitDao
import com.example.scheduloai.data.dao.HabitStatusDao
import com.example.scheduloai.data.dao.ReminderDao
import com.example.scheduloai.data.dao.WeeklyScheduleDao
import com.example.scheduloai.data.entity.Goal
import com.example.scheduloai.data.entity.Step
import com.example.scheduloai.data.entity.Habit
import com.example.scheduloai.data.entity.HabitStatus
import com.example.scheduloai.data.entity.Reminder
import com.example.scheduloai.data.entity.WeeklyTask
import com.example.scheduloai.utils.ListConverter
import com.example.scheduloai.utils.ReminderTypeConverter

@Database(entities = [Habit::class,
    HabitStatus::class,
    Goal::class,
    Step::class,
    WeeklyTask::class,
    Reminder::class], version = 42)
@TypeConverters(ListConverter::class, ReminderTypeConverter::class)
abstract class ApplicationDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitStatusDao(): HabitStatusDao
    abstract fun goalDao(): GoalDao
    abstract fun goalStepDao(): GoalStepDao
    abstract fun weeklyScheduleDao(): WeeklyScheduleDao
    abstract fun reminderDao(): ReminderDao

    companion object {

        @Volatile
        private var INSTANCE: ApplicationDatabase? = null

        fun getInstance(context: Context): ApplicationDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                                context.applicationContext,
                                ApplicationDatabase::class.java,
                                "application_database"
                            ).fallbackToDestructiveMigration(false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

}