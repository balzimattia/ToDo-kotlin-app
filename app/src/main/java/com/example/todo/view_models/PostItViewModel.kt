package com.example.todo.view_models

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.data.PostItRepository
import com.example.todo.data.model.PostIt
import com.example.todo.ui.main_scaffold.Args
import com.example.todo.view_models.states.PostItState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class PostItViewModel @Inject constructor(
    private val repository: PostItRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Post-it selezionato (aperto o in modifica). null = nuovo post-it
    private val selectedId = MutableStateFlow(
        savedStateHandle.get<Long>(Args.POST_IT_ID)?.takeIf { it > 0 }
    )

    // Osserva il database: le modifiche (es. completamento) si riflettono subito
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<PostItState> = selectedId
        .flatMapLatest { id ->
            if (id == null) {
                flowOf(PostItState(isLoading = false))
            } else {
                repository.observeById(id).map { postIt ->
                    postIt?.toState() ?: PostItState(isLoading = false, notFound = true)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PostItState()
        )

    fun open(id: Long) = selectedId.update { id }

    fun toggleCompleted() {
        val id = selectedId.value ?: return
        viewModelScope.launch {
            repository.getById(id)?.let { repository.update(it.copy(completed = !it.completed)) }
        }
    }

    // Crea un nuovo post-it oppure aggiorna quello selezionato, poi chiama onSaved
    fun save(
        title: String,
        content: String,
        date: LocalDate,
        alarm: LocalDateTime?,
        onSaved: () -> Unit
    ) {
        val currentId = selectedId.value
        viewModelScope.launch {
            val alarmMillis = alarm?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
            if (currentId == null) {
                repository.add(
                    PostIt(
                        date = date.toString(),
                        title = title,
                        content = content,
                        alarmTime = alarmMillis
                    )
                )
            } else {
                repository.getById(currentId)?.let { existing ->
                    repository.update(
                        existing.copy(
                            date = date.toString(),
                            title = title,
                            content = content,
                            alarmTime = alarmMillis
                        )
                    )
                }
            }
            onSaved()
        }
    }

    fun delete(id: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.delete(id)
            onDeleted()
        }
    }

    private fun PostIt.toState() = PostItState(
        isLoading = false,
        id = id,
        date = LocalDate.parse(date),
        title = title,
        content = content,
        completed = completed,
        alarm = alarmTime?.let {
            Instant.ofEpochMilli(it)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
        }
    )
}
