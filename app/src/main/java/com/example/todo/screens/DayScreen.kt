package com.example.todo.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todo.ui.components.readableOn
import com.example.todo.ui.theme.paletteColor
import com.example.todo.ui.theme.paletteGradient
import com.example.todo.view_models.DayViewModel
import com.example.todo.view_models.PostItViewModel
import com.example.todo.view_models.states.PostItRow
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun DayScreen(
    onEditPostIt: (Long) -> Unit,
    openPostItId: Long? = null, // post-it da aprire se arrivo da notifica
    viewModel: DayViewModel = hiltViewModel(),
    detailViewModel: PostItViewModel = hiltViewModel()
) {
    val dayState by viewModel.state.collectAsStateWithLifecycle()
    val detailState by detailViewModel.state.collectAsStateWithLifecycle()

    var openedId by remember { mutableStateOf<Long?>(null) }

    // card resta dov'è dopo il rilascio
    val offsets = remember { mutableStateMapOf<Long, Offset>() }

    //card trascinata per ultima resta sopra a tutte le altre
    val zOrders = remember { mutableStateMapOf<Long, Float>() }
    var topZ by remember { mutableFloatStateOf(0f) }

    // posizione del bidone e del dito durante il trascinamento (coordinate root)
    var trashBounds by remember { mutableStateOf<Rect?>(null) }
    var dragPointer by remember { mutableStateOf<Offset?>(null) }
    var isDragging by remember { mutableStateOf(false) }

    // post-it in attesa di conferma per l'eliminazione
    var pendingDelete by remember { mutableStateOf<PostItRow?>(null) }
    val isOverTrash = dragPointer?.let { p -> trashBounds?.contains(p) == true } ?: false

    fun open(id: Long) {
        detailViewModel.open(id)
        openedId = id
    }

    // Apre il post-it della notifica una sola volta per ogni richiesta
    var openRequestHandled by rememberSaveable(openPostItId) { mutableStateOf(false) }
    LaunchedEffect(openPostItId) {
        if (openPostItId != null && !openRequestHandled) {
            openRequestHandled = true
            open(openPostItId)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        paletteColor(dayState.date.dayOfMonth).copy(alpha = 0.22f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        if (!dayState.isLoading && dayState.items.isEmpty()) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Nessun post-it",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = paletteColor(dayState.date.dayOfMonth)
                )
                Text(
                    text = "Premi + per aggiungerne uno",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        } else {
            // Post-it impilati a sinistra, già ordinati per ora di allarme dal database
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, top = 12.dp, end = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {
                items(dayState.items, key = { it.id }) { row ->
                    PostItStackCard(
                        row = row,
                        initialOffset = offsets[row.id] ?: Offset.Zero,
                        zIndex = zOrders[row.id] ?: 0f,
                        onTap = { open(row.id) },
                        onOffsetChange = { offsets[row.id] = it },
                        onDragStart = {
                            isDragging = true
                            topZ += 1f
                            zOrders[row.id] = topZ
                        },
                        onDragMoved = { dragPointer = it },
                        onDropped = { pos ->
                            dragPointer = null
                            isDragging = false
                            if (trashBounds?.contains(pos) == true) {
                                pendingDelete = row
                            }
                        }
                    )
                }
            }
        }

        // Bidone: appare dal basso solo mentre si trascina un post-it
        AnimatedVisibility(
            visible = isDragging,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
                .zIndex(10f),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .onGloballyPositioned { trashBounds = it.boundsInRoot() }
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        if (isOverTrash) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.errorContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Elimina",
                    tint = if (isOverTrash) MaterialTheme.colorScheme.onError
                    else MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }

    // Conferma eliminazione
    pendingDelete?.let { row ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Eliminare il post-it?") },
            text = {
                Text("\"${row.title}\" verrà eliminato definitivamente.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        offsets.remove(row.id)
                        zOrders.remove(row.id)
                        detailViewModel.delete(row.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Elimina", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Annulla")
                }
            }
        )
    }

    openedId?.let {
        Dialog(
            onDismissRequest = { openedId = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                PostItDetail(
                    state = detailState,
                    onClose = { openedId = null },
                    onEdit = {
                        openedId = null
                        onEditPostIt(detailState.id)
                    },
                    onToggleCompleted = detailViewModel::toggleCompleted
                )
            }
        }
    }
}


@Composable
private fun PostItStackCard(
    row: PostItRow,
    initialOffset: Offset,
    zIndex: Float,
    onTap: () -> Unit,
    onOffsetChange: (Offset) -> Unit,
    onDragStart: () -> Unit,
    onDragMoved: (Offset) -> Unit,
    onDropped: (Offset) -> Unit
) {
    var dragOffset by remember { mutableStateOf(initialOffset) }
    var layoutCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val color = paletteColor(row.id.toInt())
    val textColor = readableOn(color)

    Card(
        modifier = Modifier
            .fillMaxWidth(0.62f)
            .zIndex(zIndex)
            .offset { IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) }
            .onGloballyPositioned { layoutCoords = it }
            .pointerInput(row.id) {
                var lastRoot = Offset.Zero
                detectDragGestures(
                    onDragStart = { onDragStart() },
                    onDrag = { change, amount ->
                        change.consume()
                        dragOffset += amount
                        onOffsetChange(dragOffset)
                        layoutCoords?.let { lastRoot = it.localToRoot(change.position) }
                        onDragMoved(lastRoot)
                    },
                    onDragEnd = { onDropped(lastRoot) },
                    onDragCancel = { onDropped(lastRoot) }
                )
            }
            .clickable { onTap() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (row.completed) color.copy(alpha = 0.55f) else color
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            row.time?.let { time ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.3f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = time.format(DateTimeFormatter.ofPattern("HH:mm")),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
                Spacer(modifier = Modifier.size(10.dp))
            }

            Text(
                text = row.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (row.completed) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Completato",
                    tint = textColor,
                    modifier = Modifier.padding(start = 8.dp).size(22.dp)
                )
            }
        }
    }
}
