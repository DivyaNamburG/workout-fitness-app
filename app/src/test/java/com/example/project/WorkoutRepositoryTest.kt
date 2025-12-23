package com.example.project

import com.example.project.entities.CategoryEntity
import com.example.project.entities.ExerciseEntity
import com.example.project.model.Category
import com.example.project.model.CategoryResponse
import com.example.project.repository.WorkoutRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutRepositoryTest {

    @Test
    fun getCategories_returnsFromDao() = runTest {
        val repo = WorkoutRepository(
            api = FakeApiService(),
            categoryDao = FakeCategoryDao(),
            exerciseDao = FakeExerciseDao()
        )

        val result = repo.getCategory()

        assertEquals(2, result.size)
    }


    @Test
    fun getExercisesByCategory_returnsFilteredExercises() = runTest {
        val dao = FakeExerciseDao()
        dao.insertAll(
            listOf(
                ExerciseEntity(1, 1, "Pushup", "Chest exercise"),
                ExerciseEntity(2, 2, "Squat", "Leg exercise")
            )
        )

        val repo = WorkoutRepository(
            api = FakeApiService(),
            categoryDao = FakeCategoryDao(),
            exerciseDao = dao
        )

        val result = repo.getExercisesById(ids = listOf(1))
        assertEquals(1, result.size)

    }

}
