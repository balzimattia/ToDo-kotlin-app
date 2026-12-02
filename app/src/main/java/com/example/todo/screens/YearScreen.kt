package com.example.todo.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todo.ui.components.clickableWithOrigin
import com.example.todo.ui.components.readableOn
import com.example.todo.ui.components.shortName
import com.example.todo.ui.theme.paletteColor
import com.example.todo.ui.theme.paletteGradient
import com.example.todo.view_models.YearViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import java.time.Year
import java.time.YearMonth
import kotlin.math.abs

private const val YEAR_RANGE = 50          // anni disponibili prima e dopo l'anno corrente
private val YEAR_ITEM_WIDTH = 104.dp
private val YEAR_ITEM_SPACING = 10.dp

@Composable
fun YearScreen(
    onMonthClick: (YearMonth, TransformOrigin) -> Unit,
    viewModel: YearViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val years = remember { (Year.now().value - YEAR_RANGE..Year.now().value + YEAR_RANGE).toList() }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = years.indexOf(state.year.value).coerceAtLeast(0)
    )

    val centerIndex by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo
                .minByOrNull { abs(it.offset + it.size / 2 - center) }
                ?.index ?: -1
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { if (listState.isScrollInProgress) null else centerIndex }
            .filterNotNull()
            .filter { it >= 0 }
            .distinctUntilChanged()
            .collect { viewModel.selectYear(years[it]) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {

        YearBar(
            years = years,
            listState = listState,
            centerIndex = centerIndex,
            modifier = Modifier.fillMaxWidth()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 12.dp)
        ) {
            (1..12).chunked(3).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    row.forEach { monthNumber ->
                        val yearMonth = YearMonth.of(state.year.value, monthNumber)
                        val count = state.countsByDay
                            .filterKeys { it.monthValue == monthNumber }
                            .values.sum()
                        MonthBubble(
                            yearMonth = yearMonth,
                            count = count,
                            modifier = Modifier.weight(1f),
                            onClick = onMonthClick
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun YearBar(
    years: List<Int>,
    listState: LazyListState,
    centerIndex: Int,
    modifier: Modifier = Modifier
) {
    val itemStepPx = with(LocalDensity.current) { (YEAR_ITEM_WIDTH + YEAR_ITEM_SPACING).toPx() }

    Box(modifier = modifier.height(72.dp)) {
        // Sfondo con bolle che scorrono insieme alla barra
        BubblesBackground(
            listState = listState,
            stepPx = itemStepPx,
            modifier = Modifier.matchParentSize()
        )

        BoxWithConstraints(modifier = Modifier.matchParentSize()) {
            val sidePadding = (maxWidth - YEAR_ITEM_WIDTH) / 2
            LazyRow(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = sidePadding),
                horizontalArrangement = Arrangement.spacedBy(YEAR_ITEM_SPACING),
                verticalAlignment = Alignment.CenterVertically,
                flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
            ) {
                itemsIndexed(years) { index, year ->
                    YearBubble(
                        year = year,
                        index = index,
                        selected = index == centerIndex,
                        listState = listState
                    )
                }
            }
        }
    }
}

@Composable
private fun YearBubble(
    year: Int,
    index: Int,
    selected: Boolean,
    listState: LazyListState
) {
    val ovalColor by animateColorAsState(
        targetValue = if (selected) paletteColor(year) else Color.Transparent,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "yearOval"
    )

    Box(
        modifier = Modifier
            .width(YEAR_ITEM_WIDTH)
            .height(52.dp)
            .graphicsLayer {
                val info = listState.layoutInfo
                val item = info.visibleItemsInfo.firstOrNull { it.index == index }
                if (item != null) {
                    val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                    val itemCenter = item.offset + item.size / 2f
                    val distance = (abs(itemCenter - viewportCenter) / item.size).coerceIn(0f, 1f)
                    val scale = 1f + 0.2f * (1f - distance)
                    scaleX = scale
                    scaleY = scale
                    alpha = 0.4f + 0.6f * (1f - distance)
                }
            }
            .clip(RoundedCornerShape(50))
            .background(ovalColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = year.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (selected) readableOn(paletteColor(year)) else MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun BubblesBackground(
    listState: LazyListState,
    stepPx: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val shift = listState.firstVisibleItemIndex * stepPx + listState.firstVisibleItemScrollOffset
        repeat(10) { i ->
            val x = ((i * 127f - shift * 0.5f) % size.width + size.width) % size.width
            val y = size.height * (0.15f + 0.7f * ((i * 37) % 10) / 10f)
            val radius = dpToPx(6 + (i % 4) * 4)
            drawCircle(
                color = paletteColor(i).copy(alpha = 0.2f),
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}

private fun DrawScope.dpToPx(value: Int): Float = value.dp.toPx()

@Composable
private fun MonthBubble(
    yearMonth: YearMonth,
    count: Int,
    modifier: Modifier = Modifier,
    onClick: (YearMonth, TransformOrigin) -> Unit
) {
    val colors = paletteGradient(yearMonth.monthValue - 1)
    val textColor = readableOn(colors.first())

    Box(
        modifier = modifier
            .padding(6.dp)
            .height(76.dp)
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(colors))
            .clickableWithOrigin { origin -> onClick(yearMonth, origin) },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = yearMonth.shortName(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            if (count > 0) {
                Text(
                    text = "$count post-it",
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.9f)
                )
            }
        }
    }
}
