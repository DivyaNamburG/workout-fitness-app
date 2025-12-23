package com.example.project

import com.example.project.entities.ExerciseEntity
import com.example.project.model.CategoryResponse
import com.example.project.model.Exercise
import com.example.project.network.PagedResponse
import com.example.project.Dao.CategoryDao
import com.example.project.Dao.ExerciseDao
import com.example.project.entities.CategoryEntity
import com.example.project.network.ApiService
import com.example.project.repository.WorkoutRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Test

import com.example.project.network.ExerciseImageDto



private val fakeCategories = listOf(
    CategoryEntity(1, "Arms"),
    CategoryEntity(2, "Legs")
)


class FakeCategoryDao : CategoryDao {

    var data: List<CategoryEntity> = fakeCategories

    override suspend fun getAllCategories(): List<CategoryEntity> = data

    override suspend fun insertAll(categories: List<CategoryEntity>) {
        data = categories
    }

}

class FakeApiService : ApiService {

    override suspend fun getCategory(
        language: Int,
        limit: Int,
    ): CategoryResponse {
        return CategoryResponse(
            results = emptyList(),
            count = 0,
            next = null,
            previous =null
        )
    }

    override suspend fun getExercises(
        categoryId: List<Int>,
        language: Int,
        limit: Int,
    ): PagedResponse<Exercise> {
        return PagedResponse(
            results = emptyList(),
            count = 0,
            next = null,
            previous =null
        )
    }
    override suspend fun getExerciseImages(
        exerciseId: Int,
        limit: Int
    ): PagedResponse<ExerciseImageDto> {
        return PagedResponse(
            count = 0,
            next = null,
            previous = null,
            results = emptyList()
        )
    }



}


class FakeExerciseDao : ExerciseDao {

    private var data: List<ExerciseEntity> = emptyList()

    override suspend fun getExercisesByCategory(catId: Int): List<ExerciseEntity> {
        return data.filter { it.categoryId == catId }
    }

    override suspend fun insertAll(exercises: List<ExerciseEntity>) {
        data = exercises
    }
}


class DetailViewmodelTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun refreshWorkout_setsListToWhatDaoReturns() = runTest {


        val repo = WorkoutRepository(
            api = FakeApiService(),
            categoryDao = FakeCategoryDao(),
            exerciseDao = FakeExerciseDao()
        )
        val viewModel = DetailViewmodel(repo)


        viewModel.refreshWorkout()
        advanceUntilIdle()


        val state = viewModel.categories.value as UiState.Success
        val result = state.data

        assertEquals(2, result.size)
        assertEquals("Arms", result[0].name)
        assertEquals("Legs", result[1].name)
    }
}
