package com.example.todo.view_models

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.data.PostItRepository
import com.example.todo.data.database.Table
import com.example.todo.ui.main_scaffold.Args
import com.example.todo.view_models.states.DayState
import com.example.todo.view_models.states.PostItRow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class DayViewModel @Inject constructor(
    private val repository: PostItRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val date = LocalDate.parse(checkNotNull(savedStateHandle.get<String>(Args.DATE)))

    val state: StateFlow<DayState> = repository.postItsOfDay(date)
        .map { postIts ->
            DayState(
                date = date,
                items = postIts.map { postIt ->
                    PostItRow(
                        id = postIt.id,
                        title = postIt.title,
                        time = postIt.alarmTime?.let {
                            Instant.ofEpochMilli(it)
                                .atZone(ZoneId.systemDefault())
                                .toLocalTime()
                        },
                        completed = postIt.completed
                    )
                },
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DayState(date = date)
        )
}