package com.example.project.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.project.Dao.CategoryDao
import com.example.project.Dao.ExerciseDao
import com.example.project.entities.ExerciseEntity
import com.example.project.entities.CategoryEntity

@Database(
    entities = [CategoryEntity::class, ExerciseEntity::class],
    version = 1,
    exportSchema = false

)
abstract class WorkoutDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun exerciseDao(): ExerciseDao

    companion object {
        @Volatile
        private var INSTANCE: WorkoutDatabase? = null

        fun getDatabase(context: Context): WorkoutDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WorkoutDatabase::class.java,
                    "workout.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}