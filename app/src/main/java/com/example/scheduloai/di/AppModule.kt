package com.example.scheduloai.di

import android.content.Context
import androidx.room.Room
import com.example.scheduloai.data.ApplicationDatabase
import com.example.scheduloai.data.dao.GoalDao
import com.example.scheduloai.data.dao.GoalStepDao
import com.example.scheduloai.data.dao.HabitDao
import com.example.scheduloai.data.dao.HabitStatusDao
import com.example.scheduloai.data.dao.ReminderDao
import com.example.scheduloai.data.dao.WeeklyScheduleDao
import com.example.scheduloai.repository.AppRepository
import com.example.scheduloai.reminderWorkSpace.ReminderRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideHabitDatabase(@ApplicationContext context: Context): ApplicationDatabase
    = Room.databaseBuilder(context,
        ApplicationDatabase::class.java,
        name = "application_database")
        .fallbackToDestructiveMigration(false)
        .build()

    @Provides
    @Singleton
    fun providesHabitDao (habitDatabase: ApplicationDatabase) = habitDatabase.habitDao()

    @Provides
    @Singleton
    fun providesHabitStatusDao (habitDatabase: ApplicationDatabase) = habitDatabase.habitStatusDao()

    @Provides
    @Singleton
    fun providesGoalDao (habitDatabase: ApplicationDatabase) = habitDatabase.goalDao()

    @Provides
    @Singleton
    fun providesGoalStepDao (habitDatabase: ApplicationDatabase) = habitDatabase.goalStepDao()

    @Provides
    @Singleton
    fun providesWeeklyScheduleDao (habitDatabase: ApplicationDatabase) = habitDatabase.weeklyScheduleDao()

    @Provides
    @Singleton
    fun provideReminderDao (habitDatabase: ApplicationDatabase) = habitDatabase.reminderDao()


    @Provides
    fun provideAppRepository( habitDao: HabitDao,
                                habitStatusDao: HabitStatusDao,
                                goalDao: GoalDao,
                                goalStepDao: GoalStepDao,
                                weeklyScheduleDao: WeeklyScheduleDao ): AppRepository {
        return AppRepository(
            habitDao = habitDao,
            habitStatusDao = habitStatusDao,
            goalDao = goalDao,
            goalStepDao = goalStepDao,
            weeklyScheduleDao = weeklyScheduleDao
        )
    }

    @Provides
    fun provideReminderManager( reminderDao: ReminderDao): ReminderRepository{
        return ReminderRepository(reminderDao)
    }
}