package com.example.todo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todo.ui.theme.paletteColor
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

fun YearMonth.displayName(): String =
    month.getDisplayName(TextStyle.FULL, Locale.ITALIAN)
        .replaceFirstChar { it.titlecase(Locale.ITALIAN) }

// Nome breve del mese: gen, feb, mar...
fun YearMonth.shortName(): String =
    month.getDisplayName(TextStyle.FULL, Locale.ITALIAN).take(3).lowercase(Locale.ITALIAN)

// Come clickable, ma passa il punto di origine del tocco (centro dell'elemento)
// normalizzato rispetto alla finestra: serve alle animazioni di zoom.
fun Modifier.clickableWithOrigin(onClick: (TransformOrigin) -> Unit): Modifier = composed {
    val windowSize = LocalWindowInfo.current.containerSize
    var center by remember { mutableStateOf(Offset.Zero) }

    this
        .onGloballyPositioned { center = it.boundsInWindow().center }
        .clickable {
            onClick(
                TransformOrigin(
                    pivotFractionX = center.x / windowSize.width,
                    pivotFractionY = center.y / windowSize.height
                )
            )
        }
}

// Testo leggibile su qualsiasi colore di sfondo
fun readableOn(background: Color): Color =
    if (background.luminance() > 0.5f) Color(0xFF1E1E2C) else Color.White

@Composable
fun ColorfulWeekdayHeader(modifier: Modifier = Modifier) {
    val labels = listOf("Lun", "Mar", "Mer", "Gio", "Ven", "Sab", "Dom")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        labels.forEachIndexed { index, label ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = paletteColor(index)
                )
            }
        }
    }
}

// Altezza fissa uguale per tutti i giorni, indipendente da quante settimane ha il mese
private val CELL_HEIGHT = 72.dp

// Griglia a schermo intero: ogni giorno ha il proprio colore e un badge con i post-it
@Composable
fun FullMonthGrid(
    yearMonth: YearMonth,
    countsByDay: Map<LocalDate, Int>,
    today: LocalDate,
    onDayClick: (LocalDate, TransformOrigin) -> Unit,
    modifier: Modifier = Modifier
) {
    val offset = yearMonth.atDay(1).dayOfWeek.value - 1      // lunedì = 0
    val days = (1..yearMonth.lengthOfMonth()).map { yearMonth.atDay(it) }
    val cells: List<LocalDate?> = List(offset) { null } + days
    val padded: List<LocalDate?> = cells + List((7 - cells.size % 7) % 7) { null }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        padded.chunked(7).forEach { week ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                week.forEachIndexed { column, date ->
                    DayCell(
                        date = date,
                        color = paletteColor(column + (date?.dayOfMonth ?: 0)),
                        count = if (date != null) countsByDay[date] ?: 0 else 0,
                        isToday = date == today,
                        onClick = onDayClick,
                        modifier = Modifier.weight(1f).height(CELL_HEIGHT)
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate?,
    color: Color,
    count: Int,
    isToday: Boolean,
    onClick: (LocalDate, TransformOrigin) -> Unit,
    modifier: Modifier
) {
    if (date == null) {
        Spacer(modifier = modifier)
        return
    }
    val textColor = readableOn(color)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(color, color.copy(alpha = 0.55f))
                )
            )
            .then(if (isToday) Modifier.border(3.dp, Color.White, RoundedCornerShape(16.dp)) else Modifier)
            .clickableWithOrigin { origin -> onClick(date, origin) }
            .padding(8.dp)
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.align(Alignment.TopStart)
        )
        if (count > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = count.toString(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
