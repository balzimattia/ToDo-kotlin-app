package com.example.todo.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.offset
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

private val BIN_MARGIN = 40f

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
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }

    // per trascinamento
    var draggingId by remember { mutableStateOf<Long?>(null) }
    var dragCenter by remember { mutableStateOf<Offset?>(null) }
    var binBounds by remember { mutableStateOf(Rect.Zero) }

    //card resta dov'è dopo il rilascio
    val offsets = remember { mutableStateMapOf<Long, Offset>() }

    //card trascinata per ultima resta sopra a tutte le altre
    val zOrders = remember { mutableStateMapOf<Long, Float>() }
    var topZ by remember { mutableFloatStateOf(0f) }

    fun isOverBin(center: Offset) =
        binBounds.width > 0f && binBounds.inflate(BIN_MARGIN).contains(center)

    val overBin = dragCenter?.let { isOverBin(it) } ?: false
    val binColor by animateColorAsState(
        targetValue = if (overBin) Color(0xFFE03131) else Color(0xFFFF6B6B),
        label = "binColor"
    )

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
                            draggingId = row.id
                            dragCenter = null
                            topZ += 1f
                            zOrders[row.id] = topZ
                        },
                        onDragMove = { dragCenter = it },
                        onDragEnd = { center ->
                            draggingId = null
                            dragCenter = null
                            if (isOverBin(center)) pendingDeleteId = row.id
                        },
                        onDragCancel = {
                            draggingId = null
                            dragCenter = null
                        }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = draggingId != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .size(if (overBin) 96.dp else 80.dp)
                    .onGloballyPositioned { binBounds = it.boundsInWindow() }
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(binColor, Color(0xFFE64980)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Elimina post-it",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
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

    pendingDeleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text("Eliminare il post-it?") },
            text = { Text("L'operazione non può essere annullata.") },
            confirmButton = {
                TextButton(onClick = {
                    detailViewModel.delete(id)
                    offsets.remove(id)
                    zOrders.remove(id)
                    pendingDeleteId = null
                }) {
                    Text("Elimina", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) { Text("Annulla") }
            }
        )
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
    onDragMove: (Offset) -> Unit,
    onDragEnd: (Offset) -> Unit,
    onDragCancel: () -> Unit
) {
    var dragOffset by remember { mutableStateOf(initialOffset) }
    var bounds by remember { mutableStateOf(Rect.Zero) }

    val color = paletteColor(row.id.toInt())
    val textColor = readableOn(color)

    Card(
        modifier = Modifier
            .fillMaxWidth(0.62f)
            .zIndex(zIndex)
            .onGloballyPositioned { bounds = it.boundsInWindow() }
            .offset { IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) }
            .pointerInput(row.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { onDragStart() },
                    onDrag = { change, amount ->
                        change.consume()
                        dragOffset += amount
                        onOffsetChange(dragOffset)
                        onDragMove(bounds.center + dragOffset)
                    },
                    onDragEnd = { onDragEnd(bounds.center + dragOffset) },
                    onDragCancel = { onDragCancel() }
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
