package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MicNone
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.TransactionEntity
import com.example.ui.components.AddTransactionBottomSheet
import com.example.ui.components.AlcanciaIconButton
import com.example.ui.components.AlcanciaModalBottomSheet
import com.example.ui.components.BalanceHeroSection
import com.example.ui.components.CurrencyUtils
import com.example.ui.components.ExpressiveCornerShapes
import com.example.ui.components.ExpressiveMotion
import com.example.ui.components.ExpressiveOriginDialog
import com.example.ui.components.GoalShapeProgress
import com.example.ui.components.IconGesture
import com.example.ui.components.InteractiveEmptyShape
import com.example.ui.components.OneShotLiquidWave
import com.example.ui.components.RollingCounterText
import com.example.ui.components.YearStepperPill
import com.example.ui.components.expressiveBump
import com.example.ui.components.expressiveContrastTextColor
import com.example.ui.components.expressivePress
import com.example.ui.components.expressiveStaggeredEntrance
import com.example.ui.components.iconGesture
import com.example.ui.components.rememberSystemAnimationsEnabled
import com.example.ui.theme.ColorblindExpenseColor
import com.example.ui.theme.ColorblindIncomeColor
import com.example.ui.viewmodel.AlcanciaViewModel
import kotlinx.coroutines.launch
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.YearMonthSummary
import com.example.util.LocalAlcanciaHaptics
import com.example.util.LocaleDateHelper
import com.example.util.rememberVoiceDictationLauncher
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

/**
 * Paleta fija solo para Inicio (Regla 3).
 * No usa ningún Color(0x...) fuera de este objeto.
 */
object InicioPalette {
    data class Colors(
        val bg: Color,
        val s1: Color,
        val s2: Color,
        val s3: Color,
        val brand: Color,
        val onBrand: Color,
        val accent: Color,
        val ingreso: Color,
        val gasto: Color,
        val ahorro: Color,
        val t1: Color,
        val t2: Color,
        val chipBg: Color = Color(0xFF2A3647),
        val chipLight: Color = Color(0xFFB4C3D8),
        val ringTrack: Color = Color(0xFF1A2331),
        val navPillActive: Color = Color(0xFF1A2331),
        val inactiveBlueGray: Color = Color(0xFF6B7C93)
    )

    val Dark = Colors(
        bg = Color(0xFF05070B),
        s1 = Color(0xFF0B1118),
        s2 = Color(0xFF111A24),
        s3 = Color(0xFF172230),
        brand = Color(0xFF5B708B),
        onBrand = Color(0xFFEEF2F8),
        accent = Color(0xFF8FA4BF),
        ingreso = Color(0xFF5BD18A),
        gasto = Color(0xFFFF6B6B),
        ahorro = Color(0xFF8FA4BF),
        t1 = Color(0xFFE8EDF5),
        t2 = Color(0xFF93A1B5),
        chipBg = Color(0xFF2A3647),
        chipLight = Color(0xFFB4C3D8),
        ringTrack = Color(0xFF1A2331),
        navPillActive = Color(0xFF1A2331),
        inactiveBlueGray = Color(0xFF6B7C93)
    )

    val Light = Colors(
        bg = Color(0xFFF6F8FC),
        s1 = Color(0xFFFFFFFF),
        s2 = Color(0xFFEEF2F8),
        s3 = Color(0xFFE3E9F2),
        brand = Color(0xFF5B708B),
        onBrand = Color(0xFFEEF2F8),
        accent = Color(0xFF5B708B),
        ingreso = Color(0xFF1E8E4E),
        gasto = Color(0xFFD64545),
        ahorro = Color(0xFF5B708B),
        t1 = Color(0xFF0B1118),
        t2 = Color(0xFF5B6778),
        chipBg = Color(0xFFE3E9F2),
        chipLight = Color(0xFF5B708B),
        ringTrack = Color(0xFFE3E9F2),
        navPillActive = Color(0xFFE3E9F2),
        inactiveBlueGray = Color(0xFF5B6778)
    )

    val AssistantDark = Colors(
        bg = Color(0xFF05070B),
        s1 = Color(0xFF0B1118),
        s2 = Color(0xFF111A24),
        s3 = Color(0xFF172230),
        brand = Color(0xFF5D7396),
        onBrand = Color(0xFFFFFFFF),
        accent = Color(0xFFA9BFE0),
        ingreso = Color(0xFF5BD18A),
        gasto = Color(0xFFFF6B6B),
        ahorro = Color(0xFFB9A6FF),
        t1 = Color(0xFFE8EDF5),
        t2 = Color(0xFF93A1B5),
        chipBg = Color(0xFF172230),
        chipLight = Color(0xFFB9A6FF),
        ringTrack = Color(0xFF172230),
        navPillActive = Color(0xFF172230),
        inactiveBlueGray = Color(0xFF93A1B5)
    )

    val AssistantLight = Colors(
        bg = Color(0xFFF6F8FC),
        s1 = Color(0xFFFFFFFF),
        s2 = Color(0xFFEEF2F8),
        s3 = Color(0xFFE3E9F2),
        brand = Color(0xFF3F5A82),
        onBrand = Color(0xFFFFFFFF),
        accent = Color(0xFF3F5A82),
        ingreso = Color(0xFF1E8E4E),
        gasto = Color(0xFFD64545),
        ahorro = Color(0xFF6B4FD1),
        t1 = Color(0xFF0B1118),
        t2 = Color(0xFF5B6778),
        chipBg = Color(0xFFE3E9F2),
        chipLight = Color(0xFF6B4FD1),
        ringTrack = Color(0xFFE3E9F2),
        navPillActive = Color(0xFFE3E9F2),
        inactiveBlueGray = Color(0xFF5B6778)
    )

    val AiSparkle = Color(0xFFB9A6FF)

    val AiGradient = listOf(
        Color(0xFF5D8BFF),
        Color(0xFFB9A6FF),
        Color(0xFF6FE3FF)
    )
}

private fun formatCurrencyNoDecimals(amount: Double, symbol: String, languageCode: String): String {
    val formatter = NumberFormat.getNumberInstance(LocaleDateHelper.localeFor(languageCode)).apply {
        maximumFractionDigits = 0
    }
    return "$symbol${formatter.format(amount)}"
}

private data class SuggestionItem(
    val note: String,
    val amount: Double,
    val displayText: String
)

@Composable
internal fun AiVoiceMicButton(
    palette: InicioPalette.Colors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val haptics = LocalAlcanciaHaptics.current

    AlcanciaIconButton(
        onClick = {
            haptics.press()
            onClick()
        },
        enabled = enabled,
        visualSize = 40.dp,
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
        disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        modifier = modifier
    ) { iconModifier ->
        Icon(
            imageVector = Icons.Default.MicNone,
            contentDescription = stringResource(R.string.label_voice_dictate),
            modifier = iconModifier.size(20.dp)
        )
    }
}

@Composable
internal fun AiAddActionButton(
    palette: InicioPalette.Colors,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalAlcanciaHaptics.current

    AlcanciaIconButton(
        onClick = {
            haptics.press()
            onClick()
        },
        gesture = IconGesture.Rotate90,
        visualSize = 40.dp,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = modifier
    ) { iconModifier ->
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = contentDescription,
            modifier = iconModifier.size(22.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    viewModel: AlcanciaViewModel,
    modifier: Modifier = Modifier
) {
    val alcanciaHaptics = LocalAlcanciaHaptics.current
    val summary by viewModel.financialSummaryState.collectAsStateWithLifecycle()
    val categories by viewModel.categoriesState.collectAsStateWithLifecycle()
    val goals by viewModel.goalsState.collectAsStateWithLifecycle()
    val goalsWithProgress by viewModel.goalsWithProgressState.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactionsState.collectAsStateWithLifecycle()
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val selectedCalendar by viewModel.selectedCalendar.collectAsStateWithLifecycle()
    val isGridView by viewModel.isMovementsGridView.collectAsStateWithLifecycle()
    val pinnedGoalId by viewModel.pinnedGoalId.collectAsStateWithLifecycle()
    val yearlyMonthSummaries by viewModel.yearlyMonthSummariesState.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val isOfflineMode by viewModel.isOfflineMode.collectAsStateWithLifecycle()

    // Resuelve paleta adaptativa (Material You o estilo nativo azul oscuro)
    val palette = resolveInicioPalette(settings)

    // Sheet y diálogos
    var showAddSheet by remember { mutableStateOf(false) }
    var showMonthPickerSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var isEditFutureMode by remember { mutableStateOf(false) }
    var preselectedType by remember { mutableStateOf("EXPENSE") }
    var suggestedAmount by remember { mutableStateOf<Double?>(null) }
    var suggestedNote by remember { mutableStateOf<String?>(null) }

    var transactionToDelete by remember { mutableStateOf<TransactionEntity?>(null) }
    var contextMenuTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var contextMenuOriginBounds by remember { mutableStateOf<Rect?>(null) }
    var deleteDialogOriginBounds by remember { mutableStateOf<Rect?>(null) }
    var repeatedEditChoiceTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var repeatedDeleteChoiceTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var isBalanceHidden by rememberSaveable { mutableStateOf(false) }

    // Mes localizado (ej. "Nov 2026")
    val monthText = remember(selectedCalendar, appLanguage) {
        LocaleDateHelper.formatShortMonthYear(selectedCalendar, appLanguage)
    }

    // Regla de meta mostrada (Bloque B): meta FIJADA si existe (aunque esté completada 100%).
    // Si no hay o ya no existe: meta activa con aporte más reciente; si ninguna tiene, la primera; si no hay, null.
    val activeGoals = remember(goalsWithProgress) {
        goalsWithProgress.filter { it.savedAmount < it.goal.targetAmount }
    }
    val chosenGoal = remember(goalsWithProgress, activeGoals, allTransactions, pinnedGoalId) {
        val pinned = if (pinnedGoalId != -1L) goalsWithProgress.find { it.goal.id == pinnedGoalId } else null
        if (pinned != null) {
            pinned
        } else if (activeGoals.isNotEmpty()) {
            activeGoals.maxByOrNull { g ->
                allTransactions
                    .filter { it.goalId == g.goal.id && it.type == "SAVING_DEPOSIT" }
                    .maxOfOrNull { it.dateMillis } ?: Long.MIN_VALUE
            } ?: activeGoals.first()
        } else {
            null
        }
    }

    // Sugeridos (6.2): últimos 90 días, Gasto con nota no vacía, >= 2 ocurrencias, top 3
    val suggestedItems = remember(allTransactions, appLanguage) {
        val cutoff = System.currentTimeMillis() - 90L * 24 * 60 * 60 * 1000
        val eligible = allTransactions.filter { tx ->
            tx.type == "EXPENSE" &&
            tx.note.isNotBlank() &&
            tx.dateMillis >= cutoff
        }
        val grouped = eligible.groupBy { Pair(it.note.trim().lowercase(Locale.ROOT), it.amount) }
        val repeated = grouped.filter { it.value.size >= 2 }
        val sorted = repeated.entries.sortedWith(
            compareByDescending<Map.Entry<Pair<String, Double>, List<TransactionEntity>>> { it.value.size }
                .thenByDescending { entry -> entry.value.maxOf { it.dateMillis } }
        ).take(3)

        val loc = LocaleDateHelper.localeFor(appLanguage)
        sorted.map { entry ->
            val rawNote = entry.value.first().note.trim()
            val capNote = rawNote.replaceFirstChar { if (it.isLowerCase()) it.titlecase(loc) else it.toString() }
            val amount = entry.key.second
            val amountStr = if (amount % 1.0 == 0.0) {
                amount.toLong().toString()
            } else {
                String.format(loc, "%.2f", amount)
            }
            val text = "$capNote $$amountStr"
            SuggestionItem(note = capNote, amount = amount, displayText = text)
        }
    }

    val voicePrompt = stringResource(R.string.inicio_voice_prompt)
    val launchVoiceInput = rememberVoiceDictationLauncher(
        prompt = voicePrompt,
        onResult = { transcript -> viewModel.openAssistantChatWithVoice(transcript) },
        onUnavailable = { viewModel.openAssistantChatWithVoice(null) }
    )

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val listState = rememberLazyListState()
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val scope = rememberCoroutineScope()
    var monthSlideDirection by remember { mutableIntStateOf(1) }
    val movementsScrollTargetIndex = if (suggestedItems.isNotEmpty()) 5 else 4
    val itemPlacementSpring = remember {
        spring<IntOffset>(
            dampingRatio = 0.72f,
            stiffness = 300f
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = statusBarTop + 8.dp,
                bottom = 136.dp
            ),
            verticalArrangement = Arrangement.Top
        ) {
            // 4.1 Encabezado expresivo (una sola fila, 48.dp)
            item(key = "header_row") {
                val monthPillInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .height(48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = palette.t1,
                        maxLines = 1,
                        softWrap = false
                    )

                    // Cápsula de mes: apariencia 40.dp con áreas táctiles reales de 48.dp
                    Box(
                        modifier = Modifier.height(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(vertical = 4.dp),
                            shape = CircleShape,
                            color = palette.s2,
                            border = BorderStroke(1.dp, palette.s3)
                        ) {}
                        Row(
                            modifier = Modifier.height(48.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AlcanciaIconButton(
                                onClick = {
                                    monthSlideDirection = -1
                                    alcanciaHaptics.tick()
                                    viewModel.previousMonth()
                                },
                                gesture = IconGesture.NudgeLeft,
                                visualSize = 40.dp,
                                enforceMinTouchTarget = true,
                                modifier = Modifier.testTag("prev_month_btn")
                            ) { iconModifier ->
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.inicio_prev_month),
                                    tint = palette.t1,
                                    modifier = iconModifier.size(16.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .expressivePress(monthPillInteraction, pressedScale = 0.92f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(
                                        interactionSource = monthPillInteraction,
                                        indication = null
                                    ) {
                                        alcanciaHaptics.tick()
                                        showMonthPickerSheet = true
                                    }
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                                    .testTag("open_month_picker_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedContent(
                                    targetState = monthText,
                                    transitionSpec = {
                                        if (!animationsEnabled) {
                                            EnterTransition.None togetherWith ExitTransition.None
                                        } else {
                                            val dir = monthSlideDirection
                                            (slideInVertically(
                                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
                                                initialOffsetY = { (it * 0.65f * dir).toInt() }
                                            ) + fadeIn(animationSpec = ExpressiveMotion.EffectsFast)) togetherWith
                                                (slideOutVertically(
                                                    animationSpec = spring(dampingRatio = 1f, stiffness = 420f),
                                                    targetOffsetY = { (-it * 0.65f * dir).toInt() }
                                                ) + fadeOut(animationSpec = ExpressiveMotion.EffectsFast))
                                        }
                                    },
                                    label = "month_label_slide"
                                ) { animatedMonth ->
                                    Text(
                                        text = animatedMonth,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.t1,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            AlcanciaIconButton(
                                onClick = {
                                    monthSlideDirection = 1
                                    alcanciaHaptics.tick()
                                    viewModel.nextMonth()
                                },
                                gesture = IconGesture.NudgeRight,
                                visualSize = 40.dp,
                                enforceMinTouchTarget = true,
                                modifier = Modifier.testTag("next_month_btn")
                            ) { iconModifier ->
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = stringResource(R.string.inicio_next_month),
                                    tint = palette.t1,
                                    modifier = iconModifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4.2 Galleta evolutiva con ranura exclusiva + etiqueta inclinada "Ahorrado este mes"
            item(key = "saldo_section") {
                val isSaldoVisible by remember(listState) {
                    derivedStateOf {
                        listState.layoutInfo.visibleItemsInfo.any { it.key == "saldo_section" }
                    }
                }
                val balanceFormatted = CurrencyUtils.formatAmount(summary.balance, settings.currencySymbol)
                val hasMovements = summary.groupedTransactions.isNotEmpty() ||
                    summary.totalIncome > 0.0 ||
                    summary.totalExpense > 0.0 ||
                    summary.totalSavingsMonth > 0.0
                val isGoalCompleted = chosenGoal != null &&
                    chosenGoal.goal.targetAmount > 0.0 &&
                    (chosenGoal.savedAmount / chosenGoal.goal.targetAmount) >= 1.0
                val availableLabel = stringResource(R.string.inicio_available_balance)
                    .lowercase(LocaleDateHelper.localeFor(appLanguage))
                    .replaceFirstChar { it.titlecase(LocaleDateHelper.localeFor(appLanguage)) }

                val savingsBadgeColor = MaterialTheme.colorScheme.tertiary
                val savingsBadgeTextColor = expressiveContrastTextColor(
                    background = savingsBadgeColor,
                    preferred = MaterialTheme.colorScheme.onTertiary
                )
                val savingsLabelRaw = stringResource(R.string.inicio_saved_month_fmt, "")
                    .substringBefore(":")
                    .trim()
                val savingsAmountStr = CurrencyUtils.formatAmount(summary.totalSavingsMonth, settings.currencySymbol)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = if (summary.totalSavingsMonth > 0.0) 22.dp else 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BalanceHeroSection(
                        label = availableLabel,
                        balance = summary.balance,
                        formattedBalance = balanceFormatted,
                        isVisible = isSaldoVisible,
                        hasMovements = hasMovements,
                        isGoalCompleted = isGoalCompleted,
                        isBalanceHidden = isBalanceHidden,
                        onToggleHidden = { isBalanceHidden = !isBalanceHidden },
                        positiveContainerColor = palette.brand,
                        positiveContentColor = palette.onBrand,
                        negativeContainerColor = palette.gasto,
                        goalCompletedContainerColor = MaterialTheme.colorScheme.tertiary,
                        noMovementsContainerColor = palette.s3,
                        noMovementsContentColor = palette.t1,
                        hiddenContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        hiddenContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        slotCutoutColor = palette.bg,
                        overlayBadge = if (summary.totalSavingsMonth > 0.0) {
                            {
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 2.dp, bottom = 2.dp)
                                        .expressiveBump(summary.totalSavingsMonth, peakScale = 1.08f)
                                        .graphicsLayer {
                                            rotationZ = -6f
                                            translationY = 10.dp.toPx()
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = savingsBadgeColor,
                                    shadowElevation = 6.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.Start
                                    ) {
                                        Text(
                                            text = savingsLabelRaw,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = savingsBadgeTextColor.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Text(
                                            text = savingsAmountStr,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = savingsBadgeTextColor,
                                            maxLines = 1,
                                            softWrap = false,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFeatureSettings = "tnum"
                                            )
                                        )
                                    }
                                }
                            }
                        } else null
                    )
                }
            }

            // 4.3 Fila bento asimétrica (meta con onda líquida one-shot + Ingresos / Gastos interactivos con RollingCounterText)
            item(key = "tiles_row") {
                val goalInteraction = remember { MutableInteractionSource() }
                val incomeInteraction = remember { MutableInteractionSource() }
                val expenseInteraction = remember { MutableInteractionSource() }
                val waveColor = MaterialTheme.colorScheme.tertiaryContainer.let {
                    if (it == palette.s1) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.85f) else it
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .height(IntrinsicSize.Min)
                        .heightIn(min = 178.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Izquierda (weight 1.08f): tarjeta alta de meta con onda líquida spring + % animado
                    Box(
                        modifier = Modifier
                            .weight(1.08f)
                            .fillMaxHeight()
                            .expressiveStaggeredEntrance(stepIndex = 0)
                            .expressivePress(goalInteraction, pressedScale = 0.95f)
                            .clip(RoundedCornerShape(28.dp))
                            .background(palette.s1)
                            .clickable(
                                interactionSource = goalInteraction,
                                indication = null
                            ) {
                                alcanciaHaptics.tick()
                                viewModel.selectTab(AppTab.METAS)
                            }
                    ) {
                        if (chosenGoal != null) {
                            val targetAmt = chosenGoal.goal.targetAmount
                            val targetProgress = if (targetAmt > 0.0) {
                                (chosenGoal.savedAmount / targetAmt).toFloat().coerceIn(0f, 1f)
                            } else 0f
                            val rawPct = (targetProgress * 100).toInt()
                            val animatedPct by animateIntAsState(
                                targetValue = rawPct,
                                animationSpec = if (!animationsEnabled) {
                                    snap()
                                } else {
                                    spring(dampingRatio = 0.82f, stiffness = 220f)
                                },
                                label = "goal_pct_spring"
                            )
                            val savedNoDec = formatCurrencyNoDecimals(chosenGoal.savedAmount, settings.currencySymbol, appLanguage)
                            val targetNoDec = formatCurrencyNoDecimals(chosenGoal.goal.targetAmount, settings.currencySymbol, appLanguage)

                            // Onda líquida one-shot con física de resorte y burbujas en Canvas
                            OneShotLiquidWave(
                                progress = targetProgress,
                                color = if (targetProgress >= 1f) palette.ahorro else waveColor,
                                minVisibleFraction = 0.28f,
                                maxFillFraction = 0.88f,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .fillMaxHeight(0.40f)
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .padding(horizontal = 14.dp, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = chosenGoal.goal.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.t1,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "$animatedPct%",
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-1).sp,
                                    color = palette.t1,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    modifier = Modifier.expressiveBump(rawPct, peakScale = 1.08f)
                                )
                                Text(
                                    text = stringResource(R.string.inicio_progress_of_fmt, savedNoDec, targetNoDec),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.t2,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.inicio_create_first_goal),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.t2,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Derecha (weight 1f): dos tarjetas tintadas interactivas con RollingCounterText y esquinas desiguales
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val incomeText = CurrencyUtils.formatAmount(summary.totalIncome, settings.currencySymbol)
                        val incomeFontSize = when {
                            incomeText.length <= 9 -> 24f
                            incomeText.length <= 12 -> 19f
                            else -> 15f
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .expressiveStaggeredEntrance(stepIndex = 1)
                                .expressiveBump(summary.totalIncome, peakScale = 1.045f)
                                .expressivePress(incomeInteraction, pressedScale = 0.95f)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 28.dp,
                                        topEnd = 28.dp,
                                        bottomStart = 16.dp,
                                        bottomEnd = 16.dp
                                    )
                                )
                                .background(palette.ingreso.copy(alpha = 0.14f))
                                .clickable(
                                    interactionSource = incomeInteraction,
                                    indication = null
                                ) {
                                    alcanciaHaptics.tick()
                                    scope.launch {
                                        if (animationsEnabled) {
                                            listState.animateScrollToItem(movementsScrollTargetIndex)
                                        } else {
                                            listState.scrollToItem(movementsScrollTargetIndex)
                                        }
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowUpward,
                                        contentDescription = null,
                                        tint = palette.ingreso,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.inicio_income_label),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.ingreso,
                                        maxLines = 1
                                    )
                                }
                                RollingCounterText(
                                    formattedText = incomeText,
                                    style = TextStyle(
                                        fontSize = incomeFontSize.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Start,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = palette.ingreso,
                                    numericValue = summary.totalIncome,
                                    animationsEnabled = animationsEnabled,
                                    minFontSizeSp = 13f,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        val expenseText = CurrencyUtils.formatAmount(summary.totalExpense, settings.currencySymbol)
                        val expenseFontSize = when {
                            expenseText.length <= 9 -> 24f
                            expenseText.length <= 12 -> 19f
                            else -> 15f
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .expressiveStaggeredEntrance(stepIndex = 2)
                                .expressiveBump(summary.totalExpense, peakScale = 1.045f)
                                .expressivePress(expenseInteraction, pressedScale = 0.95f)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = 28.dp,
                                        bottomEnd = 28.dp
                                    )
                                )
                                .background(palette.gasto.copy(alpha = 0.14f))
                                .clickable(
                                    interactionSource = expenseInteraction,
                                    indication = null
                                ) {
                                    alcanciaHaptics.tick()
                                    scope.launch {
                                        if (animationsEnabled) {
                                            listState.animateScrollToItem(movementsScrollTargetIndex)
                                        } else {
                                            listState.scrollToItem(movementsScrollTargetIndex)
                                        }
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDownward,
                                        contentDescription = null,
                                        tint = palette.gasto,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.inicio_expense_label),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.gasto,
                                        maxLines = 1
                                    )
                                }
                                RollingCounterText(
                                    formattedText = expenseText,
                                    style = TextStyle(
                                        fontSize = expenseFontSize.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Start,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = palette.gasto,
                                    numericValue = summary.totalExpense,
                                    animationsEnabled = animationsEnabled,
                                    minFontSizeSp = 13f,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // 4.4 Barra de IA delineada con cápsula de Voz y botón + circular
            item(key = "ai_bar") {
                val aiBarInteraction = remember { MutableInteractionSource() }
                if (isOfflineMode) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .heightIn(min = 60.dp)
                            .expressiveStaggeredEntrance(stepIndex = 3)
                            .testTag("offline_bar_inicio"),
                        shape = RoundedCornerShape(40.dp),
                        color = palette.s1,
                        border = BorderStroke(1.dp, palette.s3)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudOff,
                                contentDescription = stringResource(R.string.offline_mode_title),
                                tint = palette.t2,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.offline_mode_bar_label),
                                fontSize = 14.sp,
                                color = palette.t2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            AiAddActionButton(
                                palette = palette,
                                contentDescription = stringResource(R.string.inicio_new_movement),
                                onClick = {
                                    editingTransaction = null
                                    isEditFutureMode = false
                                    preselectedType = "EXPENSE"
                                    suggestedAmount = null
                                    suggestedNote = null
                                    showAddSheet = true
                                },
                                modifier = Modifier.testTag("add_movement_btn")
                            )
                        }
                    }
                } else {
                    val voicePillLabel = if (appLanguage.startsWith("en", ignoreCase = true)) "Voice" else "Voz"
                    val voiceInteraction = remember { MutableInteractionSource() }
                    val isAiPressed by aiBarInteraction.collectIsPressedAsState()
                    val sparkleScale by animateFloatAsState(
                        targetValue = if (isAiPressed && animationsEnabled) 1.28f else 1f,
                        animationSpec = if (!animationsEnabled) snap() else ExpressiveMotion.SpatialBouncy,
                        label = "ai_sparkle_scale"
                    )
                    val sparkleRotation by animateFloatAsState(
                        targetValue = if (isAiPressed && animationsEnabled) 18f else 0f,
                        animationSpec = if (!animationsEnabled) snap() else ExpressiveMotion.SpatialFast,
                        label = "ai_sparkle_rotation"
                    )
                    val aiBorderWidth by animateDpAsState(
                        targetValue = if (isAiPressed && animationsEnabled) 2.2.dp else 1.5.dp,
                        animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 1f, stiffness = 520f),
                        label = "ai_border_width"
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .heightIn(min = 64.dp)
                            .expressiveStaggeredEntrance(stepIndex = 3)
                            .expressivePress(aiBarInteraction, pressedScale = 0.975f)
                            .testTag("ai_bar_inicio"),
                        shape = RoundedCornerShape(40.dp),
                        color = palette.bg,
                        border = BorderStroke(
                            width = aiBorderWidth,
                            brush = Brush.horizontalGradient(InicioPalette.AiGradient)
                        ),
                        interactionSource = aiBarInteraction,
                        onClick = { viewModel.openAssistantChat() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = stringResource(R.string.label_ai_assistant),
                                        tint = palette.accent,
                                        modifier = Modifier
                                            .size(13.dp)
                                            .graphicsLayer {
                                                scaleX = sparkleScale
                                                scaleY = sparkleScale
                                                rotationZ = sparkleRotation
                                            }
                                    )
                                    Text(
                                        text = stringResource(R.string.label_ai_assistant),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.t1,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.inicio_voice_prompt),
                                    fontSize = 14.sp,
                                    color = palette.t2,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            AiAddActionButton(
                                palette = palette,
                                contentDescription = stringResource(R.string.inicio_new_movement),
                                onClick = {
                                    editingTransaction = null
                                    isEditFutureMode = false
                                    preselectedType = "EXPENSE"
                                    suggestedAmount = null
                                    suggestedNote = null
                                    showAddSheet = true
                                },
                                modifier = Modifier.testTag("add_movement_btn")
                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            // Cápsula expresiva "Voz" (touch target mínimo 48.dp)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .expressivePress(voiceInteraction, pressedScale = 0.90f)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                                    .clickable(
                                        interactionSource = voiceInteraction,
                                        indication = null,
                                        onClick = {
                                            alcanciaHaptics.press()
                                            launchVoiceInput()
                                        }
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("mic_bar_inicio_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MicNone,
                                        contentDescription = stringResource(R.string.label_voice_dictate),
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = voicePillLabel,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4.5 Sugeridos (6.2)
            if (suggestedItems.isNotEmpty()) {
                item(key = "sugeridos_section") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .expressiveStaggeredEntrance(stepIndex = 4),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.inicio_suggested),
                            fontSize = 11.sp,
                            color = palette.t2
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (sug in suggestedItems) {
                                val chipInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .expressivePress(chipInteraction, pressedScale = 0.92f),
                                    shape = CircleShape,
                                    color = palette.s2,
                                    interactionSource = chipInteraction,
                                    onClick = {
                                        alcanciaHaptics.tick()
                                        editingTransaction = null
                                        isEditFutureMode = false
                                        preselectedType = "EXPENSE"
                                        suggestedAmount = sug.amount
                                        suggestedNote = sug.note
                                        showAddSheet = true
                                    }
                                ) {
                                    Text(
                                        text = sug.displayText,
                                        fontSize = 12.sp,
                                        color = palette.t1,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4.6 Movimientos: título y selector animado Lista / Mosaico
            item(key = "movements_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.inicio_movements),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.t1
                    )

                    AlcanciaIconButton(
                        onClick = { viewModel.toggleMovementsViewMode() },
                        visualSize = 40.dp
                    ) { iconModifier ->
                        AnimatedContent(
                            targetState = isGridView,
                            transitionSpec = {
                                if (!animationsEnabled) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    (scaleIn(initialScale = 0.72f, animationSpec = ExpressiveMotion.SpatialBouncy) +
                                        fadeIn(animationSpec = ExpressiveMotion.EffectsFast)) togetherWith
                                        (scaleOut(targetScale = 0.72f, animationSpec = ExpressiveMotion.EffectsFast) +
                                            fadeOut(animationSpec = ExpressiveMotion.EffectsFast))
                                }
                            },
                            label = "view_mode_icon_morph"
                        ) { gridMode ->
                            Icon(
                                imageVector = if (gridMode) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                                contentDescription = stringResource(
                                    if (gridMode) R.string.inicio_view_list else R.string.inicio_view_grid
                                ),
                                tint = palette.accent,
                                modifier = iconModifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Estado vacío o lista/mosaico bento por día con animateItem() + entrada en cascada
            if (summary.groupedTransactions.isEmpty()) {
                item(key = "empty_movements") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem(
                                fadeInSpec = if (animationsEnabled) ExpressiveMotion.EffectsDefault else null,
                                placementSpec = if (animationsEnabled) itemPlacementSpring else null,
                                fadeOutSpec = if (animationsEnabled) ExpressiveMotion.EffectsFast else null
                            )
                            .expressiveStaggeredEntrance(stepIndex = 4)
                            .clip(RoundedCornerShape(28.dp))
                            .background(palette.s1)
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            InteractiveEmptyShape(
                                containerColor = palette.s3,
                                initialShapeIndex = 1,
                                size = 68.dp
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Savings,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.inicio_empty_title),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.t1
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.inicio_empty_body),
                                fontSize = 12.sp,
                                color = palette.t2,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                var globalCardStep = 4
                var isFirstGroup = true
                for (group in summary.groupedTransactions) {
                    val firstGroup = isFirstGroup
                    isFirstGroup = false
                    if (isGridView) {
                        val groupStep = globalCardStep
                        globalCardStep += 1
                        item(key = "day_group_grid_${group.dateMillis}") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .animateItem(
                                        fadeInSpec = if (animationsEnabled) ExpressiveMotion.EffectsDefault else null,
                                        placementSpec = if (animationsEnabled) itemPlacementSpring else null,
                                        fadeOutSpec = if (animationsEnabled) ExpressiveMotion.EffectsFast else null
                                    )
                                    .expressiveStaggeredEntrance(stepIndex = groupStep),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = LocaleDateHelper.formatDayGroupHeader(group.dateMillis, appLanguage),
                                    fontSize = 16.sp,
                                    color = palette.t1,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                                )
                                val chunks = group.transactions.chunked(3)
                                for (chunk in chunks) {
                                    when (chunk.size) {
                                        3 -> {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(IntrinsicSize.Min)
                                                    .heightIn(min = 132.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                InicioGridTransactionTile(
                                                    transaction = chunk[0],
                                                    currencySymbol = settings.currencySymbol,
                                                    palette = palette,
                                                    isHeroTile = true,
                                                    shape = RoundedCornerShape(
                                                        topStart = 28.dp,
                                                        topEnd = 16.dp,
                                                        bottomStart = 28.dp,
                                                        bottomEnd = 16.dp
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1.12f)
                                                        .fillMaxHeight(),
                                                    onClick = { bounds ->
                                                        contextMenuOriginBounds = bounds
                                                        contextMenuTransaction = chunk[0]
                                                    },
                                                    onLongClick = { bounds ->
                                                        alcanciaHaptics.longPress()
                                                        contextMenuOriginBounds = bounds
                                                        contextMenuTransaction = chunk[0]
                                                    }
                                                )
                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight(),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    InicioGridTransactionTile(
                                                        transaction = chunk[1],
                                                        currencySymbol = settings.currencySymbol,
                                                        palette = palette,
                                                        isHeroTile = false,
                                                        shape = RoundedCornerShape(
                                                            topStart = 16.dp,
                                                            topEnd = 28.dp,
                                                            bottomStart = 16.dp,
                                                            bottomEnd = 16.dp
                                                        ),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .weight(1f),
                                                        onClick = { bounds ->
                                                            contextMenuOriginBounds = bounds
                                                            contextMenuTransaction = chunk[1]
                                                        },
                                                        onLongClick = { bounds ->
                                                            alcanciaHaptics.longPress()
                                                            contextMenuOriginBounds = bounds
                                                            contextMenuTransaction = chunk[1]
                                                        }
                                                    )
                                                    InicioGridTransactionTile(
                                                        transaction = chunk[2],
                                                        currencySymbol = settings.currencySymbol,
                                                        palette = palette,
                                                        isHeroTile = false,
                                                        shape = RoundedCornerShape(
                                                            topStart = 16.dp,
                                                            topEnd = 16.dp,
                                                            bottomStart = 16.dp,
                                                            bottomEnd = 28.dp
                                                        ),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .weight(1f),
                                                        onClick = { bounds ->
                                                            contextMenuOriginBounds = bounds
                                                            contextMenuTransaction = chunk[2]
                                                        },
                                                        onLongClick = { bounds ->
                                                            alcanciaHaptics.longPress()
                                                            contextMenuOriginBounds = bounds
                                                            contextMenuTransaction = chunk[2]
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                        2 -> {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(IntrinsicSize.Min)
                                                    .heightIn(min = 104.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                InicioGridTransactionTile(
                                                    transaction = chunk[0],
                                                    currencySymbol = settings.currencySymbol,
                                                    palette = palette,
                                                    isHeroTile = false,
                                                    shape = RoundedCornerShape(
                                                        topStart = 28.dp,
                                                        topEnd = 16.dp,
                                                        bottomStart = 28.dp,
                                                        bottomEnd = 16.dp
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight(),
                                                    onClick = { bounds ->
                                                        contextMenuOriginBounds = bounds
                                                        contextMenuTransaction = chunk[0]
                                                    },
                                                    onLongClick = { bounds ->
                                                        alcanciaHaptics.longPress()
                                                        contextMenuOriginBounds = bounds
                                                        contextMenuTransaction = chunk[0]
                                                    }
                                                )
                                                InicioGridTransactionTile(
                                                    transaction = chunk[1],
                                                    currencySymbol = settings.currencySymbol,
                                                    palette = palette,
                                                    isHeroTile = false,
                                                    shape = RoundedCornerShape(
                                                        topStart = 16.dp,
                                                        topEnd = 28.dp,
                                                        bottomStart = 16.dp,
                                                        bottomEnd = 28.dp
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight(),
                                                    onClick = { bounds ->
                                                        contextMenuOriginBounds = bounds
                                                        contextMenuTransaction = chunk[1]
                                                    },
                                                    onLongClick = { bounds ->
                                                        alcanciaHaptics.longPress()
                                                        contextMenuOriginBounds = bounds
                                                        contextMenuTransaction = chunk[1]
                                                    }
                                                )
                                            }
                                        }
                                        else -> {
                                            InicioGridTransactionTile(
                                                transaction = chunk[0],
                                                currencySymbol = settings.currencySymbol,
                                                palette = palette,
                                                isHeroTile = true,
                                                shape = RoundedCornerShape(28.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 84.dp),
                                                onClick = { bounds ->
                                                    contextMenuOriginBounds = bounds
                                                    contextMenuTransaction = chunk[0]
                                                },
                                                onLongClick = { bounds ->
                                                    alcanciaHaptics.longPress()
                                                    contextMenuOriginBounds = bounds
                                                    contextMenuTransaction = chunk[0]
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val groupStartStep = globalCardStep
                        globalCardStep += 1
                        item(key = "day_header_list_${group.dateMillis}") {
                            Text(
                                text = LocaleDateHelper.formatDayGroupHeader(group.dateMillis, appLanguage),
                                fontSize = 16.sp,
                                color = palette.t1,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem(
                                        fadeInSpec = if (animationsEnabled) ExpressiveMotion.EffectsDefault else null,
                                        placementSpec = if (animationsEnabled) itemPlacementSpring else null,
                                        fadeOutSpec = if (animationsEnabled) ExpressiveMotion.EffectsFast else null
                                    )
                                    .padding(top = if (firstGroup) 4.dp else 16.dp, bottom = 8.dp)
                            )
                        }
                        val transactions = group.transactions
                        transactions.forEachIndexed { index, tx ->
                            val shape = when {
                                transactions.size == 1 -> RoundedCornerShape(28.dp)
                                index == 0 -> RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                                index == transactions.size - 1 -> RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 28.dp, bottomEnd = 28.dp)
                                else -> RoundedCornerShape(8.dp)
                            }
                            item(key = "tx_list_${tx.id}") {
                                InicioListTransactionRow(
                                    transaction = tx,
                                    currencySymbol = settings.currencySymbol,
                                    palette = palette,
                                    shape = shape,
                                    modifier = Modifier
                                        .padding(bottom = if (index < transactions.lastIndex) 4.dp else 0.dp)
                                        .animateItem(
                                            fadeInSpec = if (animationsEnabled) ExpressiveMotion.EffectsDefault else null,
                                            placementSpec = if (animationsEnabled) itemPlacementSpring else null,
                                            fadeOutSpec = if (animationsEnabled) ExpressiveMotion.EffectsFast else null
                                        )
                                        .expressiveStaggeredEntrance(stepIndex = groupStartStep + index),
                                    onClick = { bounds ->
                                        contextMenuOriginBounds = bounds
                                        contextMenuTransaction = tx
                                    },
                                    onLongClick = { bounds ->
                                        alcanciaHaptics.longPress()
                                        contextMenuOriginBounds = bounds
                                        contextMenuTransaction = tx
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Context Menu (Edit / Delete) — Plate 1 Container Transform from transaction card
    if (contextMenuTransaction != null) {
        val tx = contextMenuTransaction!!
        val isIncome = tx.type == "INCOME"
        val isSavings = tx.type.startsWith("SAVING")
        val isWithdraw = tx.type == "SAVING_WITHDRAW"
        val isRepeated = tx.repeatInterval != "NONE" || !tx.repeatGroupId.isNullOrBlank()

        val typeColor = when {
            isIncome -> palette.ingreso
            isSavings && isWithdraw -> MaterialTheme.colorScheme.tertiary
            isSavings -> palette.ahorro
            else -> palette.gasto
        }
        val badgeContentColor = expressiveContrastTextColor(
            background = typeColor,
            preferred = palette.bg
        )
        val typeIcon = when {
            isIncome -> Icons.Default.ArrowUpward
            isSavings && isWithdraw -> Icons.AutoMirrored.Filled.ArrowBack
            isSavings -> Icons.AutoMirrored.Filled.ArrowForward
            else -> Icons.Default.ArrowDownward
        }
        val neutralTitle = when {
            isIncome -> stringResource(R.string.inicio_type_income)
            isSavings -> if (isWithdraw) stringResource(R.string.inicio_type_saving_withdraw) else stringResource(R.string.inicio_type_saving_deposit)
            else -> stringResource(R.string.inicio_type_expense)
        }
        val displayTitle = if (tx.note.isNotBlank()) tx.note else neutralTitle
        val sign = if (isIncome || isWithdraw) "+" else "-"
        val signedAmount = "$sign${CurrencyUtils.formatAmount(tx.amount, settings.currencySymbol)}"

        val timeInfo = if (!tx.timeString.isNullOrBlank()) stringResource(R.string.inicio_ctx_time_fmt, tx.timeString) else ""
        val repeatInfo = when (tx.repeatInterval) {
            "DAILY" -> stringResource(R.string.inicio_ctx_repeat_daily)
            "WEEKLY" -> stringResource(R.string.inicio_ctx_repeat_weekly)
            "MONTHLY" -> stringResource(R.string.inicio_ctx_repeat_monthly)
            "CUSTOM" -> stringResource(R.string.inicio_ctx_repeat_custom_fmt, tx.customRepeatDays)
            else -> ""
        }
        val subtitleDetails = listOfNotNull(
            neutralTitle,
            timeInfo.ifBlank { null },
            repeatInfo.ifBlank { null }
        ).joinToString(" · ")

        var pendingContextAction by remember(tx.id) { mutableStateOf<(() -> Unit)?>(null) }
        val animationsEnabled = rememberSystemAnimationsEnabled()

        ExpressiveOriginDialog(
            visible = true,
            originBounds = contextMenuOriginBounds,
            scrimColor = palette.bg.copy(alpha = 0.68f),
            onDismissRequest = { pendingContextAction = null },
            onDismissFinished = {
                val action = pendingContextAction
                pendingContextAction = null
                contextMenuTransaction = null
                action?.invoke()
            },
            contentAlignment = Alignment.BottomCenter,
            contentPadding = 16.dp
        ) { progress, requestClose ->
            val borderAlpha = (0.22f * progress).coerceIn(0f, 0.24f)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(32.dp),
                color = palette.s1,
                border = BorderStroke(1.dp, typeColor.copy(alpha = borderAlpha)),
                shadowElevation = (12f * progress).dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Transaction preview row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.s2)
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(ExpressiveCornerShapes.AsymmetricBadge)
                                    .background(typeColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = typeIcon,
                                    contentDescription = null,
                                    tint = badgeContentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayTitle,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.t1,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = subtitleDetails,
                                    fontSize = 12.sp,
                                    color = palette.t2,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = signedAmount,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = typeColor,
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }

                    // Staggered Edit action pill
                    val editProgress = if (!animationsEnabled) 1f else ((progress - 0.18f) / 0.62f).coerceIn(0f, 1f)
                    val editTxInteraction = remember { MutableInteractionSource() }
                    val editContentColor = expressiveContrastTextColor(
                        background = palette.brand,
                        preferred = palette.onBrand
                    )
                    Button(
                        onClick = {
                            alcanciaHaptics.press()
                            val target = tx
                            pendingContextAction = {
                                if (isRepeated) {
                                    repeatedEditChoiceTransaction = target
                                } else {
                                    editingTransaction = target
                                    isEditFutureMode = false
                                    preselectedType = target.type
                                    suggestedAmount = null
                                    suggestedNote = null
                                    showAddSheet = true
                                }
                            }
                            requestClose()
                        },
                        interactionSource = editTxInteraction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.brand,
                            contentColor = editContentColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .graphicsLayer {
                                alpha = editProgress
                                translationY = (1f - editProgress) * 18f
                            }
                            .expressivePress(editTxInteraction, pressedScale = 0.95f)
                            .testTag("ctx_edit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier
                                .size(18.dp)
                                .iconGesture(editTxInteraction, IconGesture.Tilt)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_edit),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    // Staggered Delete action pill (captures bounds so Plate 5 expands directly from it)
                    val deleteProgress = if (!animationsEnabled) 1f else ((progress - 0.28f) / 0.62f).coerceIn(0f, 1f)
                    val deleteTxInteraction = remember { MutableInteractionSource() }
                    val deleteContentColor = expressiveContrastTextColor(
                        background = palette.gasto,
                        preferred = palette.bg
                    )
                    Button(
                        onClick = {
                            alcanciaHaptics.press()
                            val target = tx
                            pendingContextAction = {
                                if (isRepeated) {
                                    repeatedDeleteChoiceTransaction = target
                                } else {
                                    transactionToDelete = target
                                }
                            }
                            requestClose()
                        },
                        interactionSource = deleteTxInteraction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.gasto,
                            contentColor = deleteContentColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .onGloballyPositioned { coords ->
                                deleteDialogOriginBounds = coords.boundsInRoot()
                            }
                            .graphicsLayer {
                                alpha = deleteProgress
                                translationY = (1f - deleteProgress) * 22f
                            }
                            .expressivePress(deleteTxInteraction, pressedScale = 0.95f)
                            .testTag("ctx_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = deleteContentColor,
                            modifier = Modifier
                                .size(18.dp)
                                .iconGesture(deleteTxInteraction, IconGesture.Shake)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_delete),
                            color = deleteContentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    // Cancel button
                    val cancelProgress = if (!animationsEnabled) 1f else ((progress - 0.36f) / 0.64f).coerceIn(0f, 1f)
                    TextButton(
                        onClick = {
                            alcanciaHaptics.tick()
                            pendingContextAction = null
                            requestClose()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .graphicsLayer {
                                alpha = cancelProgress
                                translationY = (1f - cancelProgress) * 14f
                            }
                            .testTag("ctx_cancel_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_cancel),
                            color = palette.t1,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }

    // Diálogo de edición para movimientos repetidos
    if (repeatedEditChoiceTransaction != null) {
        val target = repeatedEditChoiceTransaction!!
        AlertDialog(
            onDismissRequest = { repeatedEditChoiceTransaction = null },
            title = { Text(stringResource(R.string.inicio_repeat_edit_title)) },
            text = {
                Text(stringResource(R.string.inicio_repeat_edit_body))
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            editingTransaction = target
                            isEditFutureMode = false
                            preselectedType = target.type
                            suggestedAmount = null
                            suggestedNote = null
                            showAddSheet = true
                            repeatedEditChoiceTransaction = null
                        }
                    ) {
                        Text(stringResource(R.string.inicio_repeat_only_this))
                    }
                    Button(
                        onClick = {
                            editingTransaction = target
                            isEditFutureMode = true
                            preselectedType = target.type
                            suggestedAmount = null
                            suggestedNote = null
                            showAddSheet = true
                            repeatedEditChoiceTransaction = null
                        }
                    ) {
                        Text(stringResource(R.string.inicio_repeat_this_and_future))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { repeatedEditChoiceTransaction = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    // Diálogo de borrado para movimientos repetidos (Plate 5 Expressive styling)
    if (repeatedDeleteChoiceTransaction != null) {
        val target = repeatedDeleteChoiceTransaction!!
        val deleteContentColor = expressiveContrastTextColor(
            background = palette.gasto,
            preferred = palette.bg
        )
        var pendingRepeatDeleteAction by remember(target.id) { mutableStateOf<(() -> Unit)?>(null) }

        ExpressiveOriginDialog(
            visible = true,
            originBounds = deleteDialogOriginBounds,
            scrimColor = palette.bg.copy(alpha = 0.70f),
            onDismissRequest = { pendingRepeatDeleteAction = null },
            onDismissFinished = {
                val action = pendingRepeatDeleteAction
                pendingRepeatDeleteAction = null
                repeatedDeleteChoiceTransaction = null
                action?.invoke()
            },
            contentAlignment = Alignment.Center,
            contentPadding = 20.dp
        ) { progress, requestClose ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = palette.s1,
                border = BorderStroke(1.5.dp, palette.gasto.copy(alpha = 0.72f * progress)),
                shadowElevation = (12f * progress).dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(ExpressiveCornerShapes.AsymmetricBadge)
                            .background(palette.gasto),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "!",
                            color = deleteContentColor,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = stringResource(R.string.inicio_repeat_delete_title),
                        fontSize = 24.sp,
                        lineHeight = 29.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.t1
                    )
                    Text(
                        text = stringResource(R.string.inicio_repeat_delete_body),
                        fontSize = 14.sp,
                        color = palette.t2
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            alcanciaHaptics.confirm()
                            pendingRepeatDeleteAction = { viewModel.deleteTransactionAndFuture(target) }
                            requestClose()
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.gasto,
                            contentColor = deleteContentColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.inicio_repeat_this_and_future),
                            color = deleteContentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = {
                            alcanciaHaptics.confirm()
                            pendingRepeatDeleteAction = { viewModel.deleteTransaction(target) }
                            requestClose()
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.s2,
                            contentColor = palette.t1
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.inicio_repeat_only_this),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    TextButton(
                        onClick = {
                            alcanciaHaptics.tick()
                            pendingRepeatDeleteAction = null
                            requestClose()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_cancel),
                            color = palette.t1,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    // Diálogo de confirmación para borrado simple — Plate 5 expanding from Borrar button
    if (transactionToDelete != null) {
        val tx = transactionToDelete!!
        val isIncome = tx.type == "INCOME"
        val isSavings = tx.type.startsWith("SAVING")
        val isWithdraw = tx.type == "SAVING_WITHDRAW"
        val typeColor = when {
            isIncome -> palette.ingreso
            isSavings && isWithdraw -> MaterialTheme.colorScheme.tertiary
            isSavings -> palette.ahorro
            else -> palette.gasto
        }
        val badgeContentColor = expressiveContrastTextColor(
            background = typeColor,
            preferred = palette.bg
        )
        val deleteContentColor = expressiveContrastTextColor(
            background = palette.gasto,
            preferred = palette.bg
        )
        val typeIcon = when {
            isIncome -> Icons.Default.ArrowUpward
            isSavings && isWithdraw -> Icons.AutoMirrored.Filled.ArrowBack
            isSavings -> Icons.AutoMirrored.Filled.ArrowForward
            else -> Icons.Default.ArrowDownward
        }
        val typeLabel = when {
            isIncome -> stringResource(R.string.inicio_type_income)
            isSavings -> if (isWithdraw) stringResource(R.string.inicio_type_saving_withdraw) else stringResource(R.string.inicio_type_saving_deposit)
            else -> stringResource(R.string.inicio_type_expense)
        }
        val descStr = if (tx.note.isNotBlank()) tx.note else typeLabel
        val sign = if (isIncome || isWithdraw) "+" else "-"
        val signedAmount = "$sign${CurrencyUtils.formatAmount(tx.amount, settings.currencySymbol)}"

        var pendingDeleteConfirm by remember(tx.id) { mutableStateOf(false) }

        ExpressiveOriginDialog(
            visible = true,
            originBounds = deleteDialogOriginBounds,
            scrimColor = palette.bg.copy(alpha = 0.72f),
            onDismissRequest = { pendingDeleteConfirm = false },
            onDismissFinished = {
                val shouldDelete = pendingDeleteConfirm
                pendingDeleteConfirm = false
                transactionToDelete = null
                if (shouldDelete) {
                    viewModel.deleteTransaction(tx)
                }
            },
            contentAlignment = Alignment.Center,
            contentPadding = 20.dp
        ) { progress, requestClose ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = palette.s1,
                border = BorderStroke(1.5.dp, palette.gasto.copy(alpha = 0.72f * progress)),
                shadowElevation = (12f * progress).dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(ExpressiveCornerShapes.AsymmetricBadge)
                            .background(palette.gasto),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "!",
                            color = deleteContentColor,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Text(
                        text = stringResource(R.string.inicio_delete_tx_title),
                        fontSize = 26.sp,
                        lineHeight = 31.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.t1
                    )

                    Text(
                        text = stringResource(R.string.chat_proposal_irreversible),
                        fontSize = 14.sp,
                        color = palette.t2
                    )

                    // Embedded summary card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.s2)
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(ExpressiveCornerShapes.AsymmetricBadge)
                                    .background(typeColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = typeIcon,
                                    contentDescription = null,
                                    tint = badgeContentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = descStr,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.t1,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = typeLabel,
                                    fontSize = 12.sp,
                                    color = palette.t2,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = signedAmount,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = typeColor,
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    val confirmInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            alcanciaHaptics.confirm()
                            pendingDeleteConfirm = true
                            requestClose()
                        },
                        interactionSource = confirmInteraction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.gasto,
                            contentColor = deleteContentColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .expressivePress(confirmInteraction, pressedScale = 0.95f)
                            .testTag("confirm_delete_tx_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = deleteContentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_delete),
                            color = deleteContentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    TextButton(
                        onClick = {
                            alcanciaHaptics.tick()
                            pendingDeleteConfirm = false
                            requestClose()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("cancel_delete_tx_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_cancel),
                            color = palette.t1,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }

    // Selector rápido de Mes y Año con resumen precalculado
    if (showMonthPickerSheet) {
        QuickMonthPickerSheet(
            selectedYear = selectedCalendar.get(Calendar.YEAR),
            selectedMonth = selectedCalendar.get(Calendar.MONTH),
            currencySymbol = settings.currencySymbol,
            languageCode = appLanguage,
            yearlyMonthSummaries = yearlyMonthSummaries,
            palette = palette,
            onSelectMonthYear = { year, month ->
                viewModel.setMonthYear(year, month)
                showMonthPickerSheet = false
            },
            onDismiss = { showMonthPickerSheet = false }
        )
    }

    // Hoja "Nuevo movimiento" (AddTransactionBottomSheet)
    if (showAddSheet) {
        AddTransactionBottomSheet(
            categories = categories,
            goals = goals,
            currencySymbol = settings.currencySymbol,
            initialTransaction = editingTransaction,
            initialType = preselectedType,
            initialAmount = suggestedAmount,
            initialNote = suggestedNote,
            onDismiss = {
                showAddSheet = false
                editingTransaction = null
                isEditFutureMode = false
                suggestedAmount = null
                suggestedNote = null
            },
            onCreateGoal = {
                showAddSheet = false
                viewModel.selectTab(AppTab.METAS)
            },
            onSave = { type, amount, category, note, dateMillis, repeat, goal, timeString, customRepeatDays ->
                val editing = editingTransaction
                if (editing != null) {
                    if (isEditFutureMode) {
                        viewModel.updateTransactionAndFuture(
                            transaction = editing,
                            amount = amount,
                            category = category,
                            note = note,
                            timeString = timeString
                        )
                    } else {
                        viewModel.updateTransaction(
                            id = editing.id,
                            type = type,
                            amount = amount,
                            category = category,
                            note = note,
                            dateMillis = dateMillis,
                            repeatInterval = repeat,
                            goal = goal,
                            timeString = timeString,
                            customRepeatDays = customRepeatDays,
                            repeatGroupId = editing.repeatGroupId
                        )
                    }
                } else {
                    viewModel.addTransaction(
                        type = type,
                        amount = amount,
                        category = category,
                        note = note,
                        dateMillis = dateMillis,
                        repeatInterval = repeat,
                        goal = goal,
                        timeString = timeString,
                        customRepeatDays = customRepeatDays
                    )
                }
                showAddSheet = false
                editingTransaction = null
                isEditFutureMode = false
                suggestedAmount = null
                suggestedNote = null
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun InicioListTransactionRow(
    transaction: TransactionEntity,
    currencySymbol: String,
    palette: InicioPalette.Colors,
    shape: Shape,
    modifier: Modifier = Modifier,
    onClick: (Rect?) -> Unit,
    onLongClick: (Rect?) -> Unit
) {
    val isIncome = transaction.type == "INCOME"
    val isSaving = transaction.type.startsWith("SAVING")
    val isWithdraw = transaction.type == "SAVING_WITHDRAW"

    val typeColor = when {
        isIncome -> palette.ingreso
        isSaving && isWithdraw -> MaterialTheme.colorScheme.tertiary
        isSaving -> palette.ahorro
        else -> palette.gasto
    }
    val badgeContentColor = expressiveContrastTextColor(
        background = typeColor,
        preferred = palette.bg
    )

    val typeIcon = when {
        isIncome -> Icons.Default.ArrowUpward
        isSaving && isWithdraw -> Icons.AutoMirrored.Filled.ArrowBack
        isSaving -> Icons.AutoMirrored.Filled.ArrowForward
        else -> Icons.Default.ArrowDownward
    }

    val rawNote = transaction.note.trim()
    val typeLabel = when {
        isIncome -> stringResource(R.string.inicio_type_income)
        isSaving -> if (isWithdraw) stringResource(R.string.inicio_type_saving_withdraw) else stringResource(R.string.inicio_type_saving_deposit)
        else -> stringResource(R.string.inicio_type_expense)
    }
    val title = if (rawNote.isNotBlank()) rawNote else typeLabel

    val sign = when {
        isIncome || isWithdraw -> "+"
        else -> "-"
    }
    val amountText = "$sign${CurrencyUtils.formatAmount(transaction.amount, currencySymbol)}"
    val timeStr = transaction.timeString?.trim().orEmpty()
    val subtitle = when {
        rawNote.isNotBlank() && timeStr.isNotBlank() -> "$typeLabel · $timeStr"
        rawNote.isNotBlank() -> typeLabel
        timeStr.isNotBlank() -> timeStr
        else -> ""
    }

    val rowInteraction = remember { MutableInteractionSource() }
    var rowBounds by remember { mutableStateOf<Rect?>(null) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                rowBounds = coords.boundsInRoot()
            }
            .expressivePress(rowInteraction, pressedScale = 0.97f)
            .clip(shape)
            .background(palette.s1)
            .combinedClickable(
                interactionSource = rowInteraction,
                indication = androidx.compose.foundation.LocalIndication.current,
                hapticFeedbackEnabled = false,
                onClick = { onClick(rowBounds) },
                onLongClick = { onLongClick(rowBounds) }
            )
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("tx_item_${transaction.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Círculo de 42.dp sólido expresivo con flecha de contraste WCAG
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(typeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = typeIcon,
                        contentDescription = null,
                        tint = badgeContentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.t1,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = palette.t2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = amountText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = typeColor,
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFeatureSettings = "tnum"
                )
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun InicioGridTransactionTile(
    transaction: TransactionEntity,
    currencySymbol: String,
    palette: InicioPalette.Colors,
    isHeroTile: Boolean = false,
    shape: Shape = RoundedCornerShape(24.dp),
    modifier: Modifier = Modifier,
    onClick: (Rect?) -> Unit,
    onLongClick: (Rect?) -> Unit
) {
    val isIncome = transaction.type == "INCOME"
    val isSaving = transaction.type.startsWith("SAVING")
    val isWithdraw = transaction.type == "SAVING_WITHDRAW"

    val typeColor = when {
        isIncome -> palette.ingreso
        isSaving && isWithdraw -> MaterialTheme.colorScheme.tertiary
        isSaving -> palette.ahorro
        else -> palette.gasto
    }
    val tileSurface = typeColor.copy(alpha = 0.22f).compositeOver(palette.bg)
    val contentColor = expressiveContrastTextColor(
        background = tileSurface,
        preferred = palette.t1,
        lightFallback = MaterialTheme.colorScheme.onBackground,
        darkFallback = MaterialTheme.colorScheme.background
    )

    val typeIcon = when {
        isIncome -> Icons.Default.ArrowUpward
        isSaving && isWithdraw -> Icons.AutoMirrored.Filled.ArrowBack
        isSaving -> Icons.AutoMirrored.Filled.ArrowForward
        else -> Icons.Default.ArrowDownward
    }

    val sign = when {
        isIncome || isWithdraw -> "+"
        else -> "-"
    }
    val amountText = "$sign${CurrencyUtils.formatCompact(transaction.amount, currencySymbol)}"

    val rawNote = transaction.note.trim()
    val defaultTitle = when {
        isIncome -> stringResource(R.string.inicio_type_income)
        isSaving -> if (isWithdraw) stringResource(R.string.inicio_type_goal_withdraw) else stringResource(R.string.inicio_type_saving)
        else -> stringResource(R.string.inicio_type_expense)
    }
    val title = if (rawNote.isNotBlank()) rawNote else defaultTitle

    val tileInteraction = remember { MutableInteractionSource() }
    var tileBounds by remember { mutableStateOf<Rect?>(null) }
    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                tileBounds = coords.boundsInRoot()
            }
            .expressivePress(tileInteraction, pressedScale = 0.97f)
            .clip(shape)
            .background(tileSurface)
            .combinedClickable(
                interactionSource = tileInteraction,
                indication = androidx.compose.foundation.LocalIndication.current,
                hapticFeedbackEnabled = false,
                onClick = { onClick(tileBounds) },
                onLongClick = { onLongClick(tileBounds) }
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("grid_tx_${transaction.id}"),
        contentAlignment = Alignment.CenterStart
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    fontSize = if (isHeroTile) 13.sp else 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = contentColor.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(
                    imageVector = typeIcon,
                    contentDescription = null,
                    tint = typeColor,
                    modifier = Modifier.size(if (isHeroTile) 16.dp else 14.dp)
                )
            }

            Spacer(modifier = Modifier.height(if (isHeroTile) 6.dp else 2.dp))

            Text(
                text = amountText,
                fontSize = if (isHeroTile) 24.sp else 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFeatureSettings = "tnum"
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickMonthPickerSheet(
    selectedYear: Int,
    selectedMonth: Int,
    currencySymbol: String,
    languageCode: String,
    yearlyMonthSummaries: Map<Int, List<YearMonthSummary>>,
    palette: InicioPalette.Colors,
    onSelectMonthYear: (year: Int, month: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val alcanciaHaptics = LocalAlcanciaHaptics.current
    var displayedYear by remember(selectedYear) { mutableIntStateOf(selectedYear) }
    val monthNames = remember(languageCode) {
        (0..11).map { LocaleDateHelper.formatMonthShort(it, languageCode) }
    }
    val summariesForYear = yearlyMonthSummaries[displayedYear]

    AlcanciaModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.s1,
        contentColor = palette.t1,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.inicio_quick_month_title),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.t1
                )
                YearStepperPill(
                    year = displayedYear,
                    palette = palette,
                    onYearChange = { displayedYear = it }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (rowIdx in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (colIdx in 0 until 3) {
                            val monthIdx = rowIdx * 3 + colIdx
                            val isSelected = displayedYear == selectedYear && monthIdx == selectedMonth
                            val summary = summariesForYear?.getOrNull(monthIdx)
                            val hasMovements = summary?.hasMovements == true

                            Surface(
                                onClick = {
                                    alcanciaHaptics.tick()
                                    onSelectMonthYear(displayedYear, monthIdx)
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) palette.brand.copy(alpha = 0.22f) else palette.s2,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 0.5.dp,
                                    color = if (isSelected) palette.accent else palette.s3
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 76.dp)
                                    .testTag("month_picker_item_${displayedYear}_${monthIdx}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = monthNames[monthIdx],
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) palette.accent else palette.t1,
                                        maxLines = 1
                                    )
                                    if (summary != null && summary.hasMovements) {
                                        Text(
                                            text = "+${CurrencyUtils.formatCompact(summary.income, currencySymbol)}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = palette.ingreso,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "-${CurrencyUtils.formatCompact(summary.expense, currencySymbol)}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = palette.gasto,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "—",
                                            fontSize = 12.sp,
                                            color = palette.t2,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

