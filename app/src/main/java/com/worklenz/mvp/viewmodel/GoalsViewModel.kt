package com.worklenz.mvp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.worklenz.mvp.data.Goal
import com.worklenz.mvp.data.GoalRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val activeGoals: List<Goal> = emptyList(),
    val completedToday: Int = 0,
    val completionRate: Int = 0,
    val quote: String = ""
)

class GoalsViewModel(
    private val repository: GoalRepository,
    quote: String
) : ViewModel() {

    val goals: StateFlow<List<Goal>> = repository.observeGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dashboard: StateFlow<DashboardUiState> = repository.observeActiveGoals()
        .map { active ->
            DashboardUiState(
                activeGoals = active,
                completedToday = goals.value.count { it.isCompleted },
                completionRate = ((goals.value.count { it.isCompleted }.toFloat() / (goals.value.size.coerceAtLeast(1))) * 100).toInt(),
                quote = quote
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState(quote = quote))

    fun addGoal(title: String, description: String, category: String, priority: Int) {
        viewModelScope.launch {
            repository.saveGoal(
                Goal(
                    title = title,
                    description = description,
                    category = category,
                    priority = priority
                )
            )
        }
    }

    fun complete(goal: Goal) {
        viewModelScope.launch { repository.completeGoal(goal) }
    }
}

class GoalsViewModelFactory(
    private val repository: GoalRepository,
    private val quote: String
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GoalsViewModel(repository, quote) as T
    }
}
