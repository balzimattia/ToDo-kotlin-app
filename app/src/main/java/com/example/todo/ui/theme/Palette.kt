package com.example.todo.ui.theme

import androidx.compose.ui.graphics.Color

// Colori vivaci usati per anni, mesi, giorni e post-it
val CalendarPalette = listOf(
    Color(0xFFFF6B6B), // corallo
    Color(0xFFFFA94D), // arancio
    Color(0xFFFFD43B), // giallo
    Color(0xFF69DB7C), // verde
    Color(0xFF38D9A9), // menta
    Color(0xFF3BC9DB), // turchese
    Color(0xFF4DABF7), // azzurro
    Color(0xFF5C7CFA), // blu
    Color(0xFF9775FA), // viola
    Color(0xFFF06595), // rosa
    Color(0xFFE64980), // fucsia
    Color(0xFF20C997)  // smeraldo
)

fun paletteColor(index: Int): Color =
    CalendarPalette[Math.floorMod(index, CalendarPalette.size)]

// Gradiente morbido a partire da un colore della palette
fun paletteGradient(index: Int): List<Color> {
    val base = paletteColor(index)
    return listOf(base, base.copy(alpha = 0.6f))
}
