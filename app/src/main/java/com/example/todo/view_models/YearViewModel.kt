package com.example.todo.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.data.PostItRepository
import com.example.todo.view_models.states.YearState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.Year
import javax.inject.Inject

@HiltViewModel
class YearViewModel @Inject constructor(
    private val repository: PostItRepository
) : ViewModel() {

    private val currentYear = MutableStateFlow(Year.now())

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<YearState> = currentYear
        .flatMapLatest { year ->
            repository.countsBetween(
                from = year.atDay(1),
                to = year.atDay(year.length())
            ).map { counts ->
                YearState(
                    year = year,
                    isLeapYear = year.isLeap,
                    countsByDay = counts.associate { LocalDate.parse(it.date) to it.count },
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = YearState(year = Year.now())
        )

    fun selectYear(year: Int) = currentYear.update { Year.of(year) }
}
