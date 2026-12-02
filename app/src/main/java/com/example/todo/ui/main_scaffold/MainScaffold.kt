package com.example.todo.ui.main_scaffold

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todo.data.notifications.PostItOpenRequest
import com.example.todo.screens.AddPostItScreen
import com.example.todo.screens.DayScreen
import com.example.todo.screens.MonthsScreen
import com.example.todo.screens.YearScreen
import com.example.todo.ui.theme.paletteColor
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

object Routes {

    const val YEAR = "year"


    const val MONTHS = "months/{${Args.YEAR_MONTH}}"
    fun monthsRoute(month: YearMonth) = "months/$month"


    // openPostItId: post-it da aprire subito all'ingresso nella giornata (es. da notifica)
    const val DAY = "day/{${Args.DATE}}?openPostItId={${Args.OPEN_POST_IT_ID}}"
    fun dayRoute(date: LocalDate, openPostItId: Long? = null) = if (openPostItId == null) "day/$date" else "day/$date?openPostItId=$openPostItId"


    // Senza id = nuovo post-it, con id = modifica
    const val POST_IT = "postit/{${Args.DATE}}?postItId={${Args.POST_IT_ID}}"
    fun postItRoute(date: LocalDate, id: Long? = null) = if (id == null) "postit/$date" else "postit/$date?${Args.POST_IT_ID}=$id"

}

object Args {
    const val YEAR_MONTH = "yearMonth"
    const val POST_IT_ID = "postItId"
    const val DATE = "date"
    const val OPEN_POST_IT_ID = "openPostItId"
}

// Origine dello zoom: viene impostata dal punto che l'utente ha toccato
class ZoomState {
    var origin: TransformOrigin by mutableStateOf(TransformOrigin.Center)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    openRequest: PostItOpenRequest? = null,
    onOpenRequestHandled: () -> Unit = {}
) {
    val navController = rememberNavController()

    // Tocco su una notifica: vai al giorno del post-it e aprilo
    LaunchedEffect(openRequest) {
        openRequest?.let { request ->
            navController.navigate(Routes.dayRoute(request.date, request.postItId))
            onOpenRequestHandled()
        }
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val canGoBack = navController.previousBackStackEntry != null
    val zoom = remember { ZoomState() }

    // Richiesta del permesso per le notifiche dei post-it
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    val route = backStackEntry?.destination?.route
    val dateArg = backStackEntry?.arguments?.getString(Args.DATE)?.let { LocalDate.parse(it) }

    // Il FAB crea un post-it nel giorno aperto, altrimenti per oggi
    val showFab = route == Routes.YEAR || route == Routes.MONTHS || route == Routes.DAY
    val fabDate = if (route == Routes.DAY) dateArg ?: LocalDate.now() else LocalDate.now()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    if (canGoBack) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Indietro"
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(
                    onClick = { navController.navigate(Routes.postItRoute(fabDate)) },
                    containerColor = paletteColor(8),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Nuovo post-it")
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.YEAR,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                scaleIn(initialScale = 0.5f, transformOrigin = zoom.origin) + fadeIn()
            },
            exitTransition = {
                scaleOut(targetScale = 1.5f, transformOrigin = zoom.origin) + fadeOut()
            },
            popEnterTransition = {
                scaleIn(initialScale = 1.5f, transformOrigin = zoom.origin) + fadeIn()
            },
            popExitTransition = {
                scaleOut(targetScale = 0.5f, transformOrigin = zoom.origin) + fadeOut()
            }
        ) {
            composable(Routes.YEAR) {
                YearScreen(
                    onMonthClick = { month, origin ->
                        zoom.origin = origin
                        navController.navigate(Routes.monthsRoute(month))
                    }
                )
            }
            composable(
                route = Routes.MONTHS,
                arguments = listOf(navArgument(Args.YEAR_MONTH) { type = NavType.StringType })
            ) {
                MonthsScreen(
                    onDayClick = { date, origin ->
                        zoom.origin = origin
                        navController.navigate(Routes.dayRoute(date))
                    }
                )
            }
            composable(
                route = Routes.DAY,
                arguments = listOf(
                    navArgument(Args.DATE) { type = NavType.StringType },
                    navArgument(Args.OPEN_POST_IT_ID) {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { entry ->
                val date = entry.arguments?.getString(Args.DATE)?.let { LocalDate.parse(it) }
                    ?: LocalDate.now()
                val openId = entry.arguments?.getLong(Args.OPEN_POST_IT_ID) ?: -1L
                DayScreen(
                    onEditPostIt = { id -> navController.navigate(Routes.postItRoute(date, id)) },
                    openPostItId = openId.takeIf { it > 0 }
                )
            }
            composable(
                route = Routes.POST_IT,
                arguments = listOf(
                    navArgument(Args.DATE) { type = NavType.StringType },
                    navArgument(Args.POST_IT_ID) {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { entry ->
                val date = entry.arguments?.getString(Args.DATE)?.let { LocalDate.parse(it) }
                    ?: LocalDate.now()
                val id = entry.arguments?.getLong(Args.POST_IT_ID) ?: -1L
                AddPostItScreen(
                    initialDate = date,
                    isEdit = id > 0,
                    onDone = { navController.popBackStack() }
                )
            }
        }
    }
}
