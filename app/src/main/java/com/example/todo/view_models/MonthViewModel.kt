package com.example.todo.view_models

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.data.PostItRepository
import com.example.todo.ui.main_scaffold.Args
import com.example.todo.view_models.states.MonthState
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
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class MonthViewModel @Inject constructor(
    private val repository: PostItRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Il mese arriva dalla navigazione (yyyy-MM), altrimenti è il mese corrente
    private val currentMonth = MutableStateFlow(
        savedStateHandle.get<String>(Args.YEAR_MONTH)
            ?.let { YearMonth.parse(it) }
            ?: YearMonth.now()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<MonthState> = currentMonth
        .flatMapLatest { month ->
            repository.countsForMonth(month).map { counts ->
                MonthState(
                    yearMonth = month,
                    daysInMonth = month.lengthOfMonth(),
                    isLeapYear = month.isLeapYear,
                    firstDayOffset = month.atDay(1).dayOfWeek.value - 1,
                    countsByDay = counts.associate { LocalDate.parse(it.date) to it.count },
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MonthState(yearMonth = YearMonth.now())
        )

    fun nextMonth() = currentMonth.update { it.plusMonths(1) }

    fun previousMonth() = currentMonth.update { it.minusMonths(1) }

    fun goTo(month: YearMonth) = currentMonth.update { month }
}
