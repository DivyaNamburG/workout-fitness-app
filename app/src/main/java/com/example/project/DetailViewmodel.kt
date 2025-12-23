package com.example.project

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.project.model.Category
import com.example.project.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.project.mvi.WorkoutAction
import com.example.project.mvi.WorkoutReducer
import com.example.project.mvi.WorkoutState

data class ExerciseUi(
    val id: Int,
    val name: String,
    val description: String?,
    val imageUrl: String?,
    val reps: String
)

class DetailViewmodel(private val repo: WorkoutRepository) : ViewModel() {

    private val _mviState = MutableStateFlow(WorkoutState())
    val mviState: StateFlow<WorkoutState> = _mviState

    private val _categories = MutableStateFlow<UiState<List<Category>>>(UiState.Loading)
    val categories: StateFlow<UiState<List<Category>>> = _categories

    private val _exercises = MutableStateFlow<UiState<List<ExerciseUi>>>(UiState.Loading)
    val exercises: StateFlow<UiState<List<ExerciseUi>>> = _exercises

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory

    private val _selectedExercise = MutableStateFlow<ExerciseUi?>(null)
    val selectedExercise: StateFlow<ExerciseUi?> = _selectedExercise

    var isLoading by mutableStateOf(false)
        private set

    private val _exerciseImages = MutableStateFlow<UiState<List<String>>>(UiState.Empty)
    val exerciseImages: StateFlow<UiState<List<String>>> = _exerciseImages

    fun selectExercise(exercise: ExerciseUi) {
        _selectedExercise.value = exercise
        fetchExerciseImages(exercise.id)
    }


    private fun fetchExerciseImages(exerciseId: Int) = viewModelScope.launch {
        _exerciseImages.value = UiState.Loading
        try {
            val imgs = repo.getExerciseImages(exerciseId)
                .distinctBy { it.substringBefore("?") }
            android.util.Log.d("WGER_IMAGES", "exerciseId=$exerciseId images=${imgs.size} first=${imgs.firstOrNull()}")
            _exerciseImages.value = if (imgs.isEmpty()) UiState.Empty else UiState.Success(imgs)
        } catch (e: Exception) {
            android.util.Log.e("WGER_IMAGES", "error loading images", e)
            _exerciseImages.value = UiState.Error(e.message ?: "Failed to load images")
        }
    }



    fun dispatch(action: WorkoutAction) {
        _mviState.value = WorkoutReducer(_mviState.value, action)
        when (action) {
            is WorkoutAction.FetchListOfExercises -> refreshDetail()
            is WorkoutAction.SelectCategory -> selectCategory(action.category)
            else -> Unit
        }
    }

    fun refreshWorkout() = viewModelScope.launch {
        _categories.value = UiState.Loading
        val result = repo.getCategory().map { Category(it.id, it.name) }
        _categories.value = if (result.isEmpty()) UiState.Empty else UiState.Success(result)
    }

    fun refreshDetail() = viewModelScope.launch {
        _exercises.value = UiState.Loading
        val cat = selectedCategory.value ?: return@launch

        val list = repo.getExercisesById(listOf(cat.id)).map { ex ->
            val exId = ex.id
            ExerciseUi(
                id = exId,
                name = ex.name ?: "Unnamed",
                description = ex.description,
                // ✅ placeholder images (works immediately)
                imageUrl = "https://picsum.photos/seed/ex_$exId/900/520",
                // ✅ simple reps logic (you can improve later)
                reps = recommendedRepsForCategory(cat.id)
            )
        }

        _exercises.value = if (list.isEmpty()) UiState.Empty else UiState.Success(list)
    }

    init {
        refreshWorkout()
    }

    fun selectCategory(category: Category) {
        _selectedCategory.value = category
        refreshDetail()
    }


    private fun recommendedRepsForCategory(categoryId: Int): String {

        return when (categoryId) {
            10, 8, 12 -> "3–4 sets • 8–12 reps"
            else -> "3 sets • 10–15 reps"
        }
    }

    class DetailViewmodelFactory(private val repo: WorkoutRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DetailViewmodel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return DetailViewmodel(repo) as T
            }
            throw IllegalArgumentException("Unknown viewmodel class")
        }
    }
}

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    object Empty : UiState<Nothing>()
    data class Error(val message: String) : UiState<Nothing>()
}
