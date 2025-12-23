package com.example.project.repository

import com.example.project.Dao.CategoryDao
import com.example.project.Dao.ExerciseDao
import com.example.project.entities.CategoryEntity
import com.example.project.entities.ExerciseEntity
import com.example.project.model.Category
import com.example.project.network.ApiService


open class WorkoutRepository(
    private val api: ApiService,
    private val categoryDao: CategoryDao,
    private val exerciseDao: ExerciseDao
) {

    suspend fun getCategory(): List<CategoryEntity> {

        val local = categoryDao.getAllCategories()
        if (local.isNotEmpty()) return local

        val remote = api.getCategory().results

        val entities = remote.map { CategoryEntity(it.id, it.name) }
        categoryDao.insertAll(entities)

        return entities
    }

    suspend fun getExerciseImages(exerciseId: Int): List<String> {
        return api.getExerciseImages(exerciseId).results
            .mapNotNull { dto ->
                val url = dto.image.trim()
                if (url.isBlank()) null
                else if (url.startsWith("http")) url
                else "https://wger.de$url" // ✅ convert /media/... to absolute
            }
    }

    suspend fun getExercisesById(ids: List<Int>): List<ExerciseEntity> {
        val catId = ids.first()

        val local = exerciseDao.getExercisesByCategory(catId)
        if (local.isNotEmpty()) return local

        val remote = api.getExercises(ids).results

        val entities = remote.map { dto ->
            val english = dto.translations.firstOrNull { it.language == 2 }
            val fallback = dto.translations.firstOrNull()

            ExerciseEntity(
                id = dto.id,
                categoryId = catId,
                name = english?.name ?: fallback?.name,
                description = english?.description ?: fallback?.description
            )
        }

        exerciseDao.insertAll(entities)
        return entities
    }
}