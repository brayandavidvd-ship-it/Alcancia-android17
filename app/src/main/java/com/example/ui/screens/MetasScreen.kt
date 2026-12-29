@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BottomNavMetrics
import com.example.R
import com.example.data.model.GoalEntity
import com.example.data.model.TransactionEntity
import com.example.ui.components.AlcanciaModalBottomSheet
import com.example.ui.components.CurrencyUtils
import com.example.ui.components.CustomDatePickerSheet
import com.example.ui.components.ExpressiveMotion
import com.example.ui.components.GoalCompletionCelebrationOverlay
import com.example.ui.components.IconGesture
import com.example.ui.components.InteractiveEmptyShape
import com.example.ui.components.RollingCounterText
import com.example.ui.components.expressiveContrastTextColor
import com.example.ui.components.expressivePress
import com.example.ui.components.iconGesture
import com.example.ui.components.rememberSystemAnimationsEnabled
import com.example.ui.theme.LocalExpenseColor
import com.example.ui.theme.LocalIncomeColor
import com.example.ui.theme.LocalNumberFontFamily
import com.example.ui.viewmodel.AlcanciaViewModel
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.GoalWithProgress
import com.example.util.LocalAlcanciaHaptics
import com.example.util.LocaleDateHelper
import androidx.compose.ui.zIndex
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin
import kotlinx.coroutines.launch

private const val AMOUNT_EPSILON = AlcanciaViewModel.GOAL_AMOUNT_EPSILON

private fun formatChipNumeric(value: Double): String {
    val safe = value.coerceAtLeast(0.0)
    val rounded = kotlin.math.round(safe * 100.0) / 100.0
    return if (abs(rounded - rounded.toLong().toDouble()) < AMOUNT_EPSILON) {
        rounded.toLong().toString()
    } else {
        String.format(Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
    }
}

private fun milestoneCount(progress: Float): Int {
    val pct = (progress.coerceIn(0f, 1f) * 100f)
    return when {
        pct >= 99.95f -> 4
        pct >= 75f -> 3
        pct >= 50f -> 2
        pct >= 25f -> 1
        else -> 0
    }
}

private fun metasCookieCatalog(): List<RoundedPolygon> = listOf(
    MaterialShapes.Cookie9Sided,
    MaterialShapes.Sunny,
    MaterialShapes.Flower,
    MaterialShapes.Clover4Leaf,
    MaterialShapes.Cookie9Sided
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetasScreen(
    viewModel: AlcanciaViewModel,
    modifier: Modifier = Modifier,
    onDetailVisibilityChanged: (Boolean) -> Unit = {}
) {
    val alcanciaHaptics = LocalAlcanciaHaptics.current
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val goalsWithProgress by viewModel.goalsWithProgressState.collectAsStateWithLifecycle()
    val financialSummary by viewModel.financialSummaryState.collectAsStateWithLifecycle()
    val isGridView by viewModel.isGoalsGridView.collectAsStateWithLifecycle()
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val pinnedGoalId by viewModel.pinnedGoalId.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()

    val palette = resolveInicioPalette(settings)
    val cs = MaterialTheme.colorScheme
    val incomeGreen = LocalIncomeColor.current
    val expenseColor = LocalExpenseColor.current
    val availableBalance = financialSummary.balance

    val togglePin: (Long) -> Unit = { goalId ->
        alcanciaHaptics.tick()
        viewModel.togglePinGoal(goalId)
    }

    LaunchedEffect(goalsWithProgress, pinnedGoalId) {
        if (pinnedGoalId != -1L && goalsWithProgress.isNotEmpty() && goalsWithProgress.none { it.goal.id == pinnedGoalId }) {
            viewModel.clearPinnedGoalIfMatches(pinnedGoalId)
        }
    }

    val pinnedGoal = remember(goalsWithProgress, pinnedGoalId) {
        if (goalsWithProgress.isEmpty()) null
        else {
            val found = if (pinnedGoalId != -1L) goalsWithProgress.find { it.goal.id == pinnedGoalId } else null
            found ?: goalsWithProgress.firstOrNull { !it.isCompleted } ?: goalsWithProgress.firstOrNull()
        }
    }

    val selectedGoalId by viewModel.selectedMetasGoalId.collectAsStateWithLifecycle()
    var originBounds by remember { mutableStateOf<Rect?>(null) }
    var containerRootBounds by remember { mutableStateOf<Rect?>(null) }

    var showCreateGoalDialog by remember { mutableStateOf(false) }
    var goalToEdit by remember { mutableStateOf<GoalEntity?>(null) }
    var goalToDelete by remember { mutableStateOf<GoalEntity?>(null) }

    var activeKeypadGoal by remember { mutableStateOf<GoalWithProgress?>(null) }
    var activeKeypadIsWithdrawal by remember { mutableStateOf(false) }

    var isCompletedExpanded by remember { mutableStateOf(false) }
    var celebratingGoal by remember { mutableStateOf<GoalEntity?>(null) }

    // Report detail visibility to MainActivity so bottom nav hides cleanly on Goal Detail
    LaunchedEffect(selectedGoalId) {
        onDetailVisibilityChanged(selectedGoalId != null)
    }
    DisposableEffect(Unit) {
        onDispose { onDetailVisibilityChanged(false) }
    }

    // Track last seen goal id while closing so container-transform exit animates smoothly with zero ghost frame
    var renderedDetailGoalId by remember { mutableStateOf(selectedGoalId) }
    val activeDetailId = selectedGoalId ?: renderedDetailGoalId
    val detailExpandProgress = remember { Animatable(if (selectedGoalId != null) 1f else 0f) }
    val detailExitAlpha = remember { Animatable(if (selectedGoalId != null) 1f else 0f) }

    LaunchedEffect(selectedGoalId, animationsEnabled) {
        if (selectedGoalId != null) {
            val isRestoring = (renderedDetailGoalId == selectedGoalId && originBounds == null && detailExitAlpha.value >= 0.99f)
            renderedDetailGoalId = selectedGoalId
            if (!animationsEnabled || isRestoring) {
                detailExpandProgress.snapTo(1f)
                detailExitAlpha.snapTo(1f)
            } else {
                detailExpandProgress.snapTo(0f)
                detailExitAlpha.snapTo(0f)
                // Fast clean opacity settle (no bounce) in parallel with bouncy spatial container expand
                launch {
                    detailExitAlpha.animateTo(1f, tween(durationMillis = 120))
                }
                launch {
                    detailExpandProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 340f)
                    )
                }
            }
        } else if (renderedDetailGoalId != null) {
            if (!animationsEnabled) {
                detailExpandProgress.snapTo(0f)
                detailExitAlpha.snapTo(0f)
                renderedDetailGoalId = null
                originBounds = null
            } else {
                // Fast fade-out coordinated in parallel with contraction so zero residual texture lingers
                launch {
                    detailExitAlpha.animateTo(0f, tween(durationMillis = 120))
                }
                detailExpandProgress.animateTo(0f, tween(durationMillis = 140))
                renderedDetailGoalId = null
                originBounds = null
            }
        }
    }

    val selectedGoalExists = remember(selectedGoalId, goalsWithProgress) {
        selectedGoalId == null || goalsWithProgress.any { it.goal.id == selectedGoalId }
    }
    LaunchedEffect(selectedGoalId, selectedGoalExists, goalsWithProgress) {
        if (selectedGoalId != null && goalsWithProgress.isNotEmpty() && !selectedGoalExists) {
            viewModel.selectMetasGoal(null)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.tabResetEvent.collect { tab ->
            if (tab == AppTab.METAS && selectedGoalId != null) {
                viewModel.selectMetasGoal(null)
            }
        }
    }

    val openGoalDetail: (Long, Rect?) -> Unit = { goalId, cardRect ->
        alcanciaHaptics.tick()
        originBounds = cardRect
        viewModel.selectMetasGoal(goalId)
    }

    val otherGoals = remember(goalsWithProgress, pinnedGoal) {
        goalsWithProgress.filter { it.goal.id != pinnedGoal?.goal?.id && !it.isCompleted }
    }
    val completedGoals = remember(goalsWithProgress) {
        goalsWithProgress.filter { it.isCompleted }
    }
    val totalSaved = remember(goalsWithProgress) { goalsWithProgress.sumOf { it.savedAmount } }
    val totalTarget = remember(goalsWithProgress) { goalsWithProgress.sumOf { it.goal.targetAmount } }
    val activeGoalsCount = remember(goalsWithProgress) { goalsWithProgress.count { !it.isCompleted } }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .onGloballyPositioned { containerRootBounds = it.boundsInRoot() }
    ) {
        // 1. LISTA DE METAS
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("metas_screen_list"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = navBarBottom + BottomNavMetrics.NavBarTotalOffset + 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header: Title + Grid/List view toggle (48dp touch target)
                item(key = "metas_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, start = 4.dp, end = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.goals_title),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.5).sp
                            ),
                            color = cs.onBackground
                        )

                        val toggleInteraction = remember { MutableInteractionSource() }
                        val togglePressed by toggleInteraction.collectIsPressedAsState()
                        val toggleCorner by animateDpAsState(
                            targetValue = if (togglePressed) 12.dp else 22.dp,
                            animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 0.55f, stiffness = 420f),
                            label = "metas_view_toggle_corner"
                        )
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .expressivePress(toggleInteraction, pressedScale = 0.90f)
                                .clip(RoundedCornerShape(toggleCorner))
                                .clickable(
                                    interactionSource = toggleInteraction,
                                    indication = null,
                                    role = Role.Button
                                ) {
                                    alcanciaHaptics.tick()
                                    viewModel.toggleGoalsViewMode()
                                },
                            shape = RoundedCornerShape(toggleCorner),
                            color = cs.surfaceContainerHigh
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                                    contentDescription = stringResource(R.string.goals_change_view),
                                    tint = cs.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Summary Hero Card: "Ahorrado en metas"
                item(key = "metas_summary_hero") {
                    MetasSummaryHeroCard(
                        totalSaved = totalSaved,
                        totalTarget = totalTarget,
                        activeCount = activeGoalsCount,
                        currencySymbol = settings.currencySymbol,
                        animationsEnabled = animationsEnabled
                    )
                }

                // Hero / Pinned Goal Card
                if (pinnedGoal != null) {
                    item(key = "hero_pinned_goal") {
                        var cardRect by remember(pinnedGoal.goal.id) { mutableStateOf<Rect?>(null) }
                        HeroGoalCard(
                            goalWithProgress = pinnedGoal,
                            isExplicitlyPinned = (pinnedGoalId == pinnedGoal.goal.id),
                            currencySymbol = settings.currencySymbol,
                            incomeColor = incomeGreen,
                            animationsEnabled = animationsEnabled,
                            modifier = Modifier.onGloballyPositioned { cardRect = it.boundsInRoot() },
                            onClick = { openGoalDetail(pinnedGoal.goal.id, cardRect) },
                            onAportar = {
                                alcanciaHaptics.tick()
                                activeKeypadGoal = pinnedGoal
                                activeKeypadIsWithdrawal = false
                            },
                            onRetirar = {
                                alcanciaHaptics.tick()
                                activeKeypadGoal = pinnedGoal
                                activeKeypadIsWithdrawal = true
                            }
                        )
                    }
                }

                // Empty state when no goals exist
                if (goalsWithProgress.isEmpty()) {
                    item(key = "metas_empty_state") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 16.dp, bottomStart = 28.dp, bottomEnd = 28.dp),
                            color = cs.surfaceContainerLow
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 28.dp, vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                InteractiveEmptyShape(
                                    containerColor = cs.secondaryContainer,
                                    initialShapeIndex = 0,
                                    size = 64.dp
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Flag,
                                        contentDescription = null,
                                        tint = cs.onSecondaryContainer,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.goals_empty_title),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = cs.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.goals_empty_body),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // OTRAS METAS
                if (otherGoals.isNotEmpty()) {
                    item(key = "otras_metas_header") {
                        Text(
                            text = stringResource(R.string.goals_other_header),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurfaceVariant,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                        )
                    }

                    if (isGridView) {
                        val pairs = otherGoals.chunked(2)
                        items(
                            items = pairs,
                            key = { "grid_${it.joinToString("_") { g -> g.goal.id.toString() }}" }
                        ) { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                for (item in rowItems) {
                                    var cardRect by remember(item.goal.id) { mutableStateOf<Rect?>(null) }
                                    OtherGoalGridCard(
                                        goalWithProgress = item,
                                        currencySymbol = settings.currencySymbol,
                                        incomeColor = incomeGreen,
                                        animationsEnabled = animationsEnabled,
                                        modifier = Modifier
                                            .weight(1f)
                                            .onGloballyPositioned { cardRect = it.boundsInRoot() },
                                        onClick = { openGoalDetail(item.goal.id, cardRect) },
                                        onPinClick = { togglePin(item.goal.id) }
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        items(otherGoals, key = { "list_${it.goal.id}" }) { item ->
                            var cardRect by remember(item.goal.id) { mutableStateOf<Rect?>(null) }
                            OtherGoalListCard(
                                goalWithProgress = item,
                                currencySymbol = settings.currencySymbol,
                                incomeColor = incomeGreen,
                                animationsEnabled = animationsEnabled,
                                modifier = Modifier.onGloballyPositioned { cardRect = it.boundsInRoot() },
                                onClick = { openGoalDetail(item.goal.id, cardRect) },
                                onPinClick = { togglePin(item.goal.id) },
                                onAportar = {
                                    alcanciaHaptics.tick()
                                    activeKeypadGoal = item
                                    activeKeypadIsWithdrawal = false
                                },
                                onRetirar = {
                                    alcanciaHaptics.tick()
                                    activeKeypadGoal = item
                                    activeKeypadIsWithdrawal = true
                                }
                            )
                        }
                    }
                }

                // COMPLETADAS Accordion
                if (completedGoals.isNotEmpty()) {
                    item(key = "completadas_accordion") {
                        val completedAccordionInteraction = remember { MutableInteractionSource() }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(
                                    interactionSource = completedAccordionInteraction,
                                    indication = null
                                ) {
                                    alcanciaHaptics.tick()
                                    isCompletedExpanded = !isCompletedExpanded
                                },
                            shape = RoundedCornerShape(24.dp),
                            color = cs.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 56.dp)
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.goals_completed_fmt, completedGoals.size),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = cs.onSurface
                                    )
                                    Icon(
                                        imageVector = if (isCompletedExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.ChevronRight,
                                        contentDescription = stringResource(R.string.goals_expand_completed),
                                        tint = cs.onSurfaceVariant,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .iconGesture(
                                                completedAccordionInteraction,
                                                if (isCompletedExpanded) IconGesture.NudgeDown else IconGesture.NudgeRight
                                            )
                                    )
                                }

                                AnimatedVisibility(
                                    visible = isCompletedExpanded,
                                    enter = if (!animationsEnabled) androidx.compose.animation.EnterTransition.None else expandVertically(spring(dampingRatio = 0.78f, stiffness = 360f)) + fadeIn(tween(140)),
                                    exit = if (!animationsEnabled) androidx.compose.animation.ExitTransition.None else shrinkVertically(tween(160)) + fadeOut(tween(100))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp)
                                            .padding(bottom = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        for (item in completedGoals) {
                                            var rowRect by remember(item.goal.id) { mutableStateOf<Rect?>(null) }
                                            Surface(
                                                onClick = { openGoalDetail(item.goal.id, rowRect) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .onGloballyPositioned { rowRect = it.boundsInRoot() },
                                                shape = RoundedCornerShape(16.dp),
                                                color = cs.surfaceContainer
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(30.dp)
                                                                .clip(CircleShape)
                                                                .background(incomeGreen.copy(alpha = 0.18f)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = incomeGreen,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                        Text(
                                                            text = item.goal.name,
                                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                            color = cs.onSurface
                                                        )
                                                    }

                                                    Text(
                                                        text = CurrencyUtils.formatCompact(item.goal.targetAmount, settings.currencySymbol),
                                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                        color = cs.onSurfaceVariant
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

            // Expressive "+ Nueva meta" morphing FAB
            if (activeDetailId == null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(
                            end = 20.dp,
                            bottom = BottomNavMetrics.NavBarTotalOffset + 16.dp
                        )
                ) {
                    val newGoalInteraction = remember { MutableInteractionSource() }
                    val fabPressed by newGoalInteraction.collectIsPressedAsState()
                    val fabCorner by animateDpAsState(
                        targetValue = if (fabPressed) 14.dp else 24.dp,
                        animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 0.50f, stiffness = 380f),
                        label = "metas_fab_corner"
                    )
                    Surface(
                        shape = RoundedCornerShape(fabCorner),
                        color = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer,
                        shadowElevation = if (fabPressed) 2.dp else 8.dp,
                        modifier = Modifier
                            .testTag("nueva_meta_button")
                            .defaultMinSize(minHeight = 56.dp)
                            .expressivePress(newGoalInteraction, pressedScale = 0.90f)
                            .clip(RoundedCornerShape(fabCorner))
                            .clickable(
                                interactionSource = newGoalInteraction,
                                indication = null,
                                role = Role.Button
                            ) {
                                alcanciaHaptics.tick()
                                showCreateGoalDialog = true
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = cs.onPrimaryContainer,
                                modifier = Modifier
                                    .size(20.dp)
                                    .iconGesture(newGoalInteraction, IconGesture.Rotate90)
                            )
                            Text(
                                text = stringResource(R.string.goals_new_goal),
                                color = cs.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }

        // 2. DETALLE DE META (Container-origin morph transition from tapped card)
        val detailGoalProgress = remember(activeDetailId, goalsWithProgress) {
            if (activeDetailId != null) goalsWithProgress.find { it.goal.id == activeDetailId } else null
        }

        if (activeDetailId != null && detailGoalProgress != null) {
            val containerWidth = containerRootBounds?.width?.coerceAtLeast(1f) ?: 1f
            val containerHeight = containerRootBounds?.height?.coerceAtLeast(1f) ?: 1f
            val localOrigin = originBounds?.let { rect ->
                val base = containerRootBounds
                if (base != null) rect.translate(-base.left, -base.top) else rect
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(2f)
                    .graphicsLayer {
                        val p = detailExpandProgress.value.coerceIn(0f, 1.08f)
                        val clampedAlpha = detailExitAlpha.value.coerceIn(0f, 1f)
                        alpha = clampedAlpha
                        if (localOrigin != null && animationsEnabled && p < 0.999f) {
                            val clampedP = p.coerceIn(0f, 1f)
                            val startScaleX = (localOrigin.width / containerWidth).coerceIn(0.35f, 1f)
                            val startScaleY = (localOrigin.height / containerHeight).coerceIn(0.18f, 1f)
                            val originCenterX = localOrigin.center.x - containerWidth / 2f
                            val originCenterY = localOrigin.center.y - containerHeight / 2f
                            scaleX = startScaleX + (1f - startScaleX) * p
                            scaleY = startScaleY + (1f - startScaleY) * p
                            translationX = originCenterX * (1f - clampedP)
                            translationY = originCenterY * (1f - clampedP)
                            shape = RoundedCornerShape(((1f - clampedP) * 28f).dp)
                            clip = true
                            transformOrigin = TransformOrigin.Center
                        } else {
                            clip = false
                        }
                    }
            ) {
                GoalDetailView(
                    goalWithProgress = detailGoalProgress,
                    isPinned = (pinnedGoalId == detailGoalProgress.goal.id),
                    currencySymbol = settings.currencySymbol,
                    languageCode = appLanguage,
                    palette = palette,
                    incomeColor = incomeGreen,
                    expenseColor = expenseColor,
                    animationsEnabled = animationsEnabled,
                    viewModel = viewModel,
                    onBack = { viewModel.selectMetasGoal(null) },
                    onTogglePin = { togglePin(detailGoalProgress.goal.id) },
                    onEditGoal = { goalToEdit = detailGoalProgress.goal },
                    onDeleteGoal = { goalToDelete = detailGoalProgress.goal },
                    onOpenKeypad = { isWithdrawal ->
                        alcanciaHaptics.tick()
                        activeKeypadGoal = detailGoalProgress
                        activeKeypadIsWithdrawal = isWithdrawal
                    },
                    onDeleteTransaction = { tx -> viewModel.deleteTransaction(tx) }
                )
            }
        }

        // Celebration overlay sits strictly above list and detail
        val activeCelebration = celebratingGoal
        if (activeCelebration != null) {
            GoalCompletionCelebrationOverlay(
                goalId = activeCelebration.id,
                goalName = activeCelebration.name,
                goalEmoji = activeCelebration.emoji,
                onDismiss = { celebratingGoal = null }
            )
        }
    }

    // 3. HOJA APORTAR / RETIRAR
    val keypadTarget = activeKeypadGoal
    if (keypadTarget != null) {
        val latestTarget = goalsWithProgress.find { it.goal.id == keypadTarget.goal.id } ?: keypadTarget
        GoalKeypadBottomSheet(
            goalWithProgress = latestTarget,
            initialIsWithdrawal = activeKeypadIsWithdrawal,
            availableBalance = availableBalance,
            currencySymbol = settings.currencySymbol,
            incomeColor = incomeGreen,
            expenseColor = expenseColor,
            animationsEnabled = animationsEnabled,
            onDismiss = { activeKeypadGoal = null },
            onConfirm = { isWithdrawal, amount, note ->
                val prevMilestones = milestoneCount(latestTarget.progress)
                val nextSaved = if (isWithdrawal) {
                    (latestTarget.savedAmount - amount).coerceAtLeast(0.0)
                } else {
                    latestTarget.savedAmount + amount
                }
                val nextProgress = if (latestTarget.goal.targetAmount > 0.0) {
                    (nextSaved / latestTarget.goal.targetAmount).toFloat().coerceIn(0f, 1f)
                } else 0f
                val nextMilestones = milestoneCount(nextProgress)
                val willCompleteGoal = !isWithdrawal &&
                    !latestTarget.isCompleted &&
                    (latestTarget.savedAmount + amount) >= (latestTarget.goal.targetAmount - AMOUNT_EPSILON)

                viewModel.addTransaction(
                    type = if (isWithdrawal) "SAVING_WITHDRAW" else "SAVING_DEPOSIT",
                    amount = amount,
                    category = null,
                    note = note,
                    dateMillis = System.currentTimeMillis(),
                    repeatInterval = "NONE",
                    goal = latestTarget.goal
                )

                when {
                    willCompleteGoal -> {
                        alcanciaHaptics.celebrate()
                        celebratingGoal = latestTarget.goal
                    }
                    !isWithdrawal && nextMilestones > prevMilestones -> {
                        alcanciaHaptics.confirm()
                        alcanciaHaptics.tick()
                    }
                    else -> {
                        alcanciaHaptics.confirm()
                    }
                }
                activeKeypadGoal = null
            }
        )
    }

    // Create / Edit Goal Dialog
    if (showCreateGoalDialog || goalToEdit != null) {
        GoalEditorDialog(
            goalToEdit = goalToEdit,
            currencySymbol = settings.currencySymbol,
            languageCode = appLanguage,
            palette = palette,
            onDismiss = {
                showCreateGoalDialog = false
                goalToEdit = null
            },
            onSave = { name, emoji, target, deadline ->
                if (goalToEdit != null) {
                    viewModel.updateGoal(
                        goalToEdit!!.copy(
                            name = name,
                            emoji = emoji,
                            targetAmount = target,
                            deadlineDateMillis = deadline
                        )
                    )
                } else {
                    viewModel.createGoal(name, emoji, target, deadline)
                }
                showCreateGoalDialog = false
                goalToEdit = null
            }
        )
    }

    // Delete Goal Confirmation Dialog
    val deleteTarget = goalToDelete
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { goalToDelete = null },
            containerColor = cs.surfaceContainerHigh,
            titleContentColor = cs.onSurface,
            textContentColor = cs.onSurfaceVariant,
            title = {
                Text(
                    text = stringResource(R.string.goals_delete_dialog_title_fmt, deleteTarget.name),
                    fontWeight = FontWeight.Bold
                )
            },
            text = { Text(stringResource(R.string.goals_delete_dialog_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        alcanciaHaptics.confirm()
                        viewModel.deleteGoal(deleteTarget)
                        if (selectedGoalId == deleteTarget.id) {
                            viewModel.selectMetasGoal(null)
                        }
                        goalToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.error,
                        contentColor = cs.onError
                    )
                ) {
                    Text(stringResource(R.string.action_remove), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { goalToDelete = null }) {
                    Text(stringResource(R.string.action_cancel), color = cs.onSurfaceVariant)
                }
            }
        )
    }
}

// =========================================================================
// SHARED EXPRESSIVE METAS PRIMITIVES
// =========================================================================

/**
 * Slowly rotating scalloped cookie polygon that morphs its silhouette across progress tiers.
 * Strictly has NO coin slot (coin slot lives exclusively on Inicio's balance cookie).
 * All rotation runs inside graphicsLayer; pauses completely when reduced motion is active.
 */
@Composable
private fun ExpressiveMetasCookie(
    progress: Float,
    size: Dp,
    containerColor: Color,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
    rotationDurationMs: Int = 26000,
    content: @Composable () -> Unit
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedMorphTarget by animateFloatAsState(
        targetValue = clamped * 3f,
        animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 0.62f, stiffness = 220f),
        label = "metas_cookie_morph"
    )
    val animatedColor by animateColorAsState(
        targetValue = containerColor,
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 220),
        label = "metas_cookie_color"
    )

    val rotationDeg = if (animationsEnabled) {
        val infiniteTransition = rememberInfiniteTransition(label = "metas_cookie_spin")
        val deg by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = rotationDurationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "metas_cookie_deg"
        )
        deg
    } else {
        0f
    }

    val morphs = remember {
        val catalog = metasCookieCatalog()
        List(catalog.size - 1) { i -> Morph(catalog[i], catalog[i + 1]) }
    }
    val reusablePath = remember { Path() }
    val reusableMatrix = remember { Matrix() }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationZ = rotationDeg
                }
        ) {
            val sidePx = this.size.minDimension
            val clampedIdx = animatedMorphTarget.coerceIn(0f, (morphs.size - 0.001f))
            val segIdx = floor(clampedIdx).toInt().coerceIn(0, morphs.lastIndex)
            val localT = (clampedIdx - segIdx).coerceIn(0f, 1f)

            reusablePath.reset()
            morphs[segIdx].toPath(progress = localT, path = reusablePath)
            reusableMatrix.reset()
            reusableMatrix.translate(
                x = (this.size.width - sidePx) / 2f,
                y = (this.size.height - sidePx) / 2f
            )
            reusableMatrix.scale(x = sidePx, y = sidePx)
            reusablePath.transform(reusableMatrix)
            drawPath(path = reusablePath, color = animatedColor)
        }
        // Inner content stays upright
        content()
    }
}

/**
 * 4-segment wavy progress indicator (25% / 50% / 75% / 100%).
 * Triggers a gentle haptic tick whenever progress crosses a segment boundary.
 * Phase animation is draw-only and respects system "remove animations".
 */
@Composable
private fun FourSegmentWavyProgress(
    progress: Float,
    activeColor: Color,
    trackColor: Color,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
    strokeHeight: Dp = 6.dp,
    milestoneLabels: List<String>? = null,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    activeLabelColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val haptics = LocalAlcanciaHaptics.current
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 0.68f, stiffness = 240f),
        label = "wavy_progress"
    )

    // Haptic tick when crossing a 25% / 50% / 75% / 100% threshold
    var lastBucket by remember { mutableIntStateOf(milestoneCount(clamped)) }
    LaunchedEffect(clamped) {
        val currentBucket = milestoneCount(clamped)
        if (currentBucket > lastBucket) {
            haptics.tick()
        }
        lastBucket = currentBucket
    }

    val freq = 2.2f * PI.toFloat()
    val wavePhase = if (animationsEnabled) {
        val inf = rememberInfiniteTransition(label = "wavy_phase_inf")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wavy_phase"
        )
        p
    } else {
        0f
    }

    val trackPath = remember { Path() }
    val wavePath = remember { Path() }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(strokeHeight + 10.dp)
        ) {
            val strokePx = strokeHeight.toPx()
            val gapPx = 8.dp.toPx().coerceAtLeast(strokePx * 0.9f)
            val segmentWidth = ((size.width - gapPx * 3f) / 4f).coerceAtLeast(4f)
            val centerY = size.height / 2f
            val ampPx = 2.6.dp.toPx()
            val steps = 28
            val strokeStyle = Stroke(
                width = strokePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            fun waveY(u: Float, seg: Int): Float {
                return if (animationsEnabled) {
                    centerY + sin(u * freq - wavePhase + seg * 0.9f) * ampPx
                } else {
                    centerY
                }
            }

            for (seg in 0 until 4) {
                val startX = seg * (segmentWidth + gapPx)
                val segStart = seg * 0.25f
                val segFill = ((animatedProgress - segStart) / 0.25f).coerceIn(0f, 1f)

                // Gray track segment: exact same wave (amplitude, wavelength, phase) as active fill
                trackPath.reset()
                for (i in 0..steps) {
                    val u = i.toFloat() / steps
                    val x = startX + segmentWidth * u
                    val y = waveY(u, seg)
                    if (i == 0) trackPath.moveTo(x, y) else trackPath.lineTo(x, y)
                }
                drawPath(
                    path = trackPath,
                    color = trackColor,
                    style = strokeStyle
                )

                // Active wavy segment overlaid strictly along the exact same wave curve
                if (segFill > 0.005f) {
                    wavePath.reset()
                    val fillSteps = (steps * segFill).toInt().coerceAtLeast(2)
                    for (i in 0..fillSteps) {
                        val u = (i.toFloat() / fillSteps) * segFill
                        val x = startX + segmentWidth * u
                        val y = waveY(u, seg)
                        if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                    }
                    drawPath(
                        path = wavePath,
                        color = activeColor,
                        style = strokeStyle
                    )
                }
            }
        }

        if (milestoneLabels != null && milestoneLabels.size == 4) {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val currentBucket = milestoneCount(clamped)
                milestoneLabels.forEachIndexed { idx, label ->
                    val reached = idx < currentBucket
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (reached) FontWeight.Bold else FontWeight.Medium,
                        color = if (reached) activeLabelColor else labelColor,
                        textAlign = if (idx == 3) TextAlign.End else TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Connected morphing button group for "+ Aportar" and "Retirar":
 * - Strong contrast: "+ Aportar" uses existing income green; "Retirar" uses tonal surfaceContainerHighest.
 * - Pressing one button morphs its inner corners and compresses its neighbor with bouncy spring.
 */
@Composable
private fun ConnectedGoalActionButtons(
    depositLabel: String,
    withdrawLabel: String,
    incomeColor: Color,
    animationsEnabled: Boolean,
    onAportar: () -> Unit,
    onRetirar: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 52.dp,
    depositRestWeight: Float = 1.45f,
    withdrawRestWeight: Float = 1f
) {
    val cs = MaterialTheme.colorScheme
    val depInteraction = remember { MutableInteractionSource() }
    val wdInteraction = remember { MutableInteractionSource() }
    val depPressed by depInteraction.collectIsPressedAsState()
    val wdPressed by wdInteraction.collectIsPressedAsState()

    val weightSpec = if (!animationsEnabled) snap<Float>() else spring(dampingRatio = 0.56f, stiffness = 360f)
    val cornerSpec = if (!animationsEnabled) snap<Dp>() else spring(dampingRatio = 0.52f, stiffness = 380f)

    val depWeightTarget = when {
        depPressed -> depositRestWeight + 0.24f
        wdPressed -> (depositRestWeight - 0.16f).coerceAtLeast(0.8f)
        else -> depositRestWeight
    }
    val wdWeightTarget = when {
        wdPressed -> withdrawRestWeight + 0.22f
        depPressed -> (withdrawRestWeight - 0.14f).coerceAtLeast(0.75f)
        else -> withdrawRestWeight
    }

    val depWeight by animateFloatAsState(depWeightTarget, weightSpec, label = "dep_btn_weight")
    val wdWeight by animateFloatAsState(wdWeightTarget, weightSpec, label = "wd_btn_weight")

    val depInnerCorner by animateDpAsState(if (depPressed) 22.dp else 10.dp, cornerSpec, label = "dep_inner_r")
    val depOuterCorner by animateDpAsState(if (depPressed) 14.dp else 26.dp, cornerSpec, label = "dep_outer_r")
    val wdInnerCorner by animateDpAsState(if (wdPressed) 22.dp else 10.dp, cornerSpec, label = "wd_inner_r")
    val wdOuterCorner by animateDpAsState(if (wdPressed) 14.dp else 26.dp, cornerSpec, label = "wd_outer_r")

    val depShape = RoundedCornerShape(
        topStart = depOuterCorner,
        bottomStart = depOuterCorner,
        topEnd = depInnerCorner,
        bottomEnd = depInnerCorner
    )
    val wdShape = RoundedCornerShape(
        topStart = wdInnerCorner,
        bottomStart = wdInnerCorner,
        topEnd = wdOuterCorner,
        bottomEnd = wdOuterCorner
    )

    val onIncomeColor = remember(incomeColor, cs.onPrimary) {
        expressiveContrastTextColor(incomeColor, cs.onPrimary)
    }

    val depBg by animateColorAsState(
        targetValue = if (depPressed) incomeColor.copy(alpha = 0.88f) else incomeColor,
        animationSpec = if (!animationsEnabled) snap() else tween(80),
        label = "dep_btn_bg"
    )
    val wdBg by animateColorAsState(
        targetValue = if (wdPressed) cs.surfaceContainerHighest.copy(alpha = 0.82f) else cs.surfaceContainerHighest,
        animationSpec = if (!animationsEnabled) snap() else tween(80),
        label = "wd_btn_bg"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .weight(depWeight)
                .heightIn(min = height.coerceAtLeast(48.dp))
                .expressivePress(depInteraction, pressedScale = 0.94f)
                .clip(depShape)
                .clickable(
                    interactionSource = depInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = onAportar
                ),
            shape = depShape,
            color = depBg
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = depositLabel,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = onIncomeColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            modifier = Modifier
                .weight(wdWeight)
                .heightIn(min = height.coerceAtLeast(48.dp))
                .expressivePress(wdInteraction, pressedScale = 0.94f)
                .clip(wdShape)
                .clickable(
                    interactionSource = wdInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = onRetirar
                ),
            shape = wdShape,
            color = wdBg
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = withdrawLabel,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// =========================================================================
// 1. LISTA DE METAS
// =========================================================================

@Composable
private fun MetasSummaryHeroCard(
    totalSaved: Double,
    totalTarget: Double,
    activeCount: Int,
    currencySymbol: String,
    animationsEnabled: Boolean
) {
    val cs = MaterialTheme.colorScheme
    val numberFont = LocalNumberFontFamily.current
    val formattedSaved = CurrencyUtils.formatCompact(totalSaved, currencySymbol)
    val formattedTarget = CurrencyUtils.formatCompact(totalTarget, currencySymbol)

    val subtitle = when (activeCount) {
        0 -> stringResource(R.string.goals_saved_summary_sub_zero_fmt, formattedTarget)
        1 -> stringResource(R.string.goals_saved_summary_sub_one_fmt, formattedTarget)
        else -> stringResource(R.string.goals_saved_summary_sub_many_fmt, formattedTarget, activeCount)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 12.dp,
            bottomStart = 28.dp,
            bottomEnd = 28.dp
        ),
        color = cs.primaryContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            Text(
                text = stringResource(R.string.goals_saved_summary_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = cs.onPrimaryContainer.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            RollingCounterText(
                formattedText = formattedSaved,
                numericValue = totalSaved,
                style = TextStyle(
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = numberFont,
                    letterSpacing = (-1.2).sp,
                    textAlign = TextAlign.Start
                ),
                color = cs.onPrimaryContainer,
                animationsEnabled = animationsEnabled,
                minFontSizeSp = 28f,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = cs.onPrimaryContainer.copy(alpha = 0.82f)
            )
        }
    }
}

@Composable
private fun HeroGoalCard(
    goalWithProgress: GoalWithProgress,
    isExplicitlyPinned: Boolean,
    currencySymbol: String,
    incomeColor: Color,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
    onAportar: () -> Unit,
    onRetirar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val goal = goalWithProgress.goal
    val saved = goalWithProgress.savedAmount
    val target = goal.targetAmount
    val remaining = (target - saved).coerceAtLeast(0.0)
    val clamped = goalWithProgress.progress.coerceIn(0f, 1f)
    val percentage = (clamped * 100).toInt()

    val cardInteraction = remember { MutableInteractionSource() }
    val cookieColor = when {
        goalWithProgress.isCompleted -> incomeColor
        clamped > 0f -> cs.secondaryContainer
        else -> cs.surfaceContainerHighest
    }
    val cookieTextColor = expressiveContrastTextColor(
        background = cookieColor,
        preferred = if (goalWithProgress.isCompleted) cs.onPrimary else cs.onSecondaryContainer
    )

    Surface(
        onClick = onClick,
        interactionSource = cardInteraction,
        modifier = modifier
            .fillMaxWidth()
            .expressivePress(cardInteraction, pressedScale = 0.97f)
            .testTag("goal_hero_card_${goal.id}"),
        shape = RoundedCornerShape(28.dp),
        color = cs.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveMetasCookie(
                    progress = clamped,
                    size = 86.dp,
                    containerColor = cookieColor,
                    animationsEnabled = animationsEnabled,
                    rotationDurationMs = 24000
                ) {
                    Text(
                        text = "$percentage%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = cookieTextColor,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    if (isExplicitlyPinned) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(bottom = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = incomeColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = stringResource(R.string.goals_pinned_badge),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = incomeColor
                            )
                        }
                    }

                    Text(
                        text = goal.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = if (goalWithProgress.isCompleted) {
                            stringResource(R.string.goals_completed_label)
                        } else {
                            stringResource(R.string.goals_remaining_fmt, CurrencyUtils.formatCompact(remaining, currencySymbol))
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            FourSegmentWavyProgress(
                progress = clamped,
                activeColor = incomeColor,
                trackColor = cs.surfaceContainerHighest,
                animationsEnabled = animationsEnabled,
                strokeHeight = 7.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            ConnectedGoalActionButtons(
                depositLabel = stringResource(R.string.goals_deposit_chip),
                withdrawLabel = stringResource(R.string.goals_withdraw_label),
                incomeColor = incomeColor,
                animationsEnabled = animationsEnabled,
                onAportar = onAportar,
                onRetirar = onRetirar,
                height = 50.dp,
                depositRestWeight = 1.55f,
                withdrawRestWeight = 0.92f
            )
        }
    }
}

@Composable
private fun OtherGoalGridCard(
    goalWithProgress: GoalWithProgress,
    currencySymbol: String,
    incomeColor: Color,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
    onPinClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val goal = goalWithProgress.goal
    val clamped = goalWithProgress.progress.coerceIn(0f, 1f)
    val percentage = (clamped * 100).toInt()
    val cardInteraction = remember { MutableInteractionSource() }

    val cookieColor = when {
        goalWithProgress.isCompleted -> incomeColor
        clamped > 0f -> cs.secondaryContainer
        else -> cs.surfaceContainerHighest
    }
    val cookieTextColor = expressiveContrastTextColor(
        background = cookieColor,
        preferred = if (goalWithProgress.isCompleted) cs.onPrimary else cs.onSecondaryContainer
    )

    Surface(
        onClick = onClick,
        interactionSource = cardInteraction,
        modifier = modifier
            .fillMaxWidth()
            .expressivePress(cardInteraction, pressedScale = 0.96f)
            .testTag("goal_grid_card_${goal.id}"),
        shape = RoundedCornerShape(24.dp),
        color = cs.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveMetasCookie(
                    progress = clamped,
                    size = 46.dp,
                    containerColor = cookieColor,
                    animationsEnabled = animationsEnabled,
                    rotationDurationMs = 28000
                ) {
                    Text(
                        text = "$percentage%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = cookieTextColor,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onPinClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = stringResource(R.string.goals_pin_goal_desc),
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(45f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = goal.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = stringResource(
                    R.string.inicio_progress_of_fmt,
                    CurrencyUtils.formatCompact(goalWithProgress.savedAmount, currencySymbol),
                    CurrencyUtils.formatCompact(goal.targetAmount, currencySymbol)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            FourSegmentWavyProgress(
                progress = clamped,
                activeColor = incomeColor,
                trackColor = cs.surfaceContainerHighest,
                animationsEnabled = animationsEnabled,
                strokeHeight = 5.dp
            )
        }
    }
}

@Composable
private fun OtherGoalListCard(
    goalWithProgress: GoalWithProgress,
    currencySymbol: String,
    incomeColor: Color,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
    onPinClick: () -> Unit,
    onAportar: () -> Unit,
    onRetirar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val goal = goalWithProgress.goal
    val clamped = goalWithProgress.progress.coerceIn(0f, 1f)
    val percentage = (clamped * 100).toInt()
    val remaining = (goal.targetAmount - goalWithProgress.savedAmount).coerceAtLeast(0.0)
    val cardInteraction = remember { MutableInteractionSource() }

    val cookieColor = when {
        goalWithProgress.isCompleted -> incomeColor
        clamped > 0f -> cs.secondaryContainer
        else -> cs.surfaceContainerHighest
    }
    val cookieTextColor = expressiveContrastTextColor(
        background = cookieColor,
        preferred = if (goalWithProgress.isCompleted) cs.onPrimary else cs.onSecondaryContainer
    )

    Surface(
        onClick = onClick,
        interactionSource = cardInteraction,
        modifier = modifier
            .fillMaxWidth()
            .expressivePress(cardInteraction, pressedScale = 0.97f)
            .testTag("goal_list_card_${goal.id}"),
        shape = RoundedCornerShape(26.dp),
        color = cs.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveMetasCookie(
                    progress = clamped,
                    size = 64.dp,
                    containerColor = cookieColor,
                    animationsEnabled = animationsEnabled,
                    rotationDurationMs = 26000
                ) {
                    Text(
                        text = "$percentage%",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = cookieTextColor,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = goal.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (goalWithProgress.isCompleted) {
                            stringResource(R.string.goals_completed_label)
                        } else {
                            stringResource(R.string.goals_remaining_fmt, CurrencyUtils.formatCompact(remaining, currencySymbol))
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onPinClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = stringResource(R.string.goals_pin_goal_desc),
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(45f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FourSegmentWavyProgress(
                progress = clamped,
                activeColor = incomeColor,
                trackColor = cs.surfaceContainerHighest,
                animationsEnabled = animationsEnabled,
                strokeHeight = 6.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            ConnectedGoalActionButtons(
                depositLabel = stringResource(R.string.goals_deposit_chip),
                withdrawLabel = stringResource(R.string.goals_withdraw_label),
                incomeColor = incomeColor,
                animationsEnabled = animationsEnabled,
                onAportar = onAportar,
                onRetirar = onRetirar,
                height = 48.dp,
                depositRestWeight = 1.45f,
                withdrawRestWeight = 0.95f
            )
        }
    }
}

// =========================================================================
// 2. DETALLE DE META
// =========================================================================

@Composable
private fun GoalDetailView(
    goalWithProgress: GoalWithProgress,
    isPinned: Boolean,
    currencySymbol: String,
    languageCode: String,
    palette: InicioPalette.Colors,
    incomeColor: Color,
    expenseColor: Color,
    animationsEnabled: Boolean,
    viewModel: AlcanciaViewModel,
    onBack: () -> Unit,
    onTogglePin: () -> Unit,
    onEditGoal: () -> Unit,
    onDeleteGoal: () -> Unit,
    onOpenKeypad: (isWithdrawal: Boolean) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit
) {
    BackHandler { onBack() }

    val cs = MaterialTheme.colorScheme
    val alcanciaHaptics = LocalAlcanciaHaptics.current
    val goal = goalWithProgress.goal
    val numberFont = LocalNumberFontFamily.current
    val saved = goalWithProgress.savedAmount
    val target = goal.targetAmount
    val remaining = (target - saved).coerceAtLeast(0.0)
    val clamped = goalWithProgress.progress.coerceIn(0f, 1f)
    val percentage = (clamped * 100).toInt()

    val transactions by viewModel.getTransactionsForGoal(goal.id).collectAsStateWithLifecycle(emptyList())

    var txToDelete by remember { mutableStateOf<TransactionEntity?>(null) }
    var txToEdit by remember { mutableStateOf<TransactionEntity?>(null) }

    val milestoneLabels = remember(target, currencySymbol) {
        listOf(0.25, 0.50, 0.75, 1.0).map { frac ->
            CurrencyUtils.formatCompact(target * frac, currencySymbol)
        }
    }

    val heroCookieColor = if (goalWithProgress.isCompleted) incomeColor else cs.primaryContainer
    val heroCookieContentColor = expressiveContrastTextColor(
        background = heroCookieColor,
        preferred = if (goalWithProgress.isCompleted) cs.onPrimary else cs.onPrimaryContainer
    )

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar: Back + Name + Fijar + Editar (Eliminar is cleanly separated at the bottom!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val backInteraction = remember { MutableInteractionSource() }
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .expressivePress(backInteraction, pressedScale = 0.88f)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = backInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = {
                                alcanciaHaptics.tick()
                                onBack()
                            }
                        ),
                    shape = CircleShape,
                    color = cs.surfaceContainerHigh
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = cs.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = goal.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = cs.onBackground,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val pinInteraction = remember { MutableInteractionSource() }
                val pinBg by animateColorAsState(
                    targetValue = if (isPinned) cs.primaryContainer else cs.surfaceContainerHigh,
                    animationSpec = if (!animationsEnabled) snap() else tween(140),
                    label = "detail_pin_bg"
                )
                val pinTextColor = if (isPinned) cs.onPrimaryContainer else cs.onSurface
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .expressivePress(pinInteraction, pressedScale = 0.90f)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(
                            interactionSource = pinInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = onTogglePin
                        ),
                    shape = RoundedCornerShape(24.dp),
                    color = pinBg
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(if (isPinned) R.string.goals_pinned_action else R.string.goals_pin_action),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = pinTextColor,
                            maxLines = 1
                        )
                    }
                }

                val editInteraction = remember { MutableInteractionSource() }
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .expressivePress(editInteraction, pressedScale = 0.90f)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(
                            interactionSource = editInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = {
                                alcanciaHaptics.tick()
                                onEditGoal()
                            }
                        ),
                    shape = RoundedCornerShape(24.dp),
                    color = cs.surfaceContainerHigh
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.goals_edit_short),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = navBarBottom + 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Giant Scalloped Hero Cookie + Milestones + Actions
                item(key = "detail_hero") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            val cookieSize = (maxWidth * 0.68f).coerceIn(196.dp, 252.dp)
                            ExpressiveMetasCookie(
                                progress = clamped,
                                size = cookieSize,
                                containerColor = heroCookieColor,
                                animationsEnabled = animationsEnabled,
                                rotationDurationMs = 30000
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                ) {
                                    RollingCounterText(
                                        formattedText = CurrencyUtils.formatCompact(saved, currencySymbol),
                                        numericValue = saved,
                                        style = TextStyle(
                                            fontSize = 52.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = numberFont,
                                            letterSpacing = (-1.5).sp,
                                            textAlign = TextAlign.Center
                                        ),
                                        color = heroCookieContentColor,
                                        animationsEnabled = animationsEnabled,
                                        minFontSizeSp = 24f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.goals_detail_of_pct_fmt,
                                            CurrencyUtils.formatCompact(target, currencySymbol),
                                            percentage
                                        ),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = heroCookieContentColor.copy(alpha = 0.85f),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val remainingText = when {
                            goalWithProgress.isCompleted -> stringResource(R.string.goals_met_label)
                            percentage == 0 -> stringResource(
                                R.string.goals_detail_start_fmt,
                                CurrencyUtils.formatCompact(remaining, currencySymbol)
                            )
                            percentage >= 75 -> stringResource(
                                R.string.goals_detail_almost_fmt,
                                CurrencyUtils.formatCompact(remaining, currencySymbol)
                            )
                            else -> stringResource(
                                R.string.goals_detail_keep_going_fmt,
                                CurrencyUtils.formatCompact(remaining, currencySymbol)
                            )
                        }

                        Text(
                            text = remainingText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = cs.onBackground,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        FourSegmentWavyProgress(
                            progress = clamped,
                            activeColor = incomeColor,
                            trackColor = cs.surfaceContainerHighest,
                            animationsEnabled = animationsEnabled,
                            strokeHeight = 8.dp,
                            milestoneLabels = milestoneLabels,
                            labelColor = cs.onSurfaceVariant,
                            activeLabelColor = incomeColor
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        ConnectedGoalActionButtons(
                            depositLabel = stringResource(R.string.goals_deposit_chip),
                            withdrawLabel = stringResource(R.string.goals_withdraw_chip),
                            incomeColor = incomeColor,
                            animationsEnabled = animationsEnabled,
                            onAportar = { onOpenKeypad(false) },
                            onRetirar = { onOpenKeypad(true) },
                            height = 56.dp,
                            depositRestWeight = 1.62f,
                            withdrawRestWeight = 0.94f
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        val aiPillInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                alcanciaHaptics.tick()
                                viewModel.openAssistantChatForGoal(goal.id)
                            },
                            interactionSource = aiPillInteraction,
                            shape = CircleShape,
                            color = cs.surfaceContainerLow,
                            border = BorderStroke(
                                width = 1.5.dp,
                                brush = Brush.horizontalGradient(InicioPalette.AiGradient)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .expressivePress(aiPillInteraction, pressedScale = 0.95f)
                                .testTag("ask_ai_goal_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = palette.brand,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.goals_ask_ai_pill),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Section Header: Historial
                item(key = "historial_header") {
                    Text(
                        text = stringResource(R.string.goals_history_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = cs.onBackground,
                        modifier = Modifier.padding(top = 6.dp, start = 2.dp)
                    )
                }

                // Transactions or meaningful empty state (NO meaningless empty shape!)
                if (transactions.isEmpty()) {
                    item(key = "historial_empty") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(
                                topStart = 28.dp,
                                topEnd = 16.dp,
                                bottomStart = 28.dp,
                                bottomEnd = 28.dp
                            ),
                            color = cs.surfaceContainerLow
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 30.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.goals_history_empty),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = cs.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(transactions, key = { it.id }) { tx ->
                        val isWithdraw = tx.type == "SAVING_WITHDRAW"
                        val accentColor = if (isWithdraw) expenseColor else incomeColor
                        val txInteraction = remember { MutableInteractionSource() }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .expressivePress(txInteraction, pressedScale = 0.97f)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(
                                    interactionSource = txInteraction,
                                    indication = null
                                ) {
                                    alcanciaHaptics.tick()
                                    txToEdit = tx
                                },
                            shape = RoundedCornerShape(20.dp),
                            color = cs.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(accentColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isWithdraw) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        val isDefaultNote = tx.note.startsWith("Aporte a") ||
                                            tx.note.startsWith("Retiro de") ||
                                            tx.note.startsWith("Deposit to") ||
                                            tx.note.startsWith("Withdraw from")
                                        val displayTitle = if (tx.note.isNotBlank() && !isDefaultNote) {
                                            tx.note
                                        } else {
                                            stringResource(if (isWithdraw) R.string.goals_withdraw_short else R.string.goals_deposit_short)
                                        }

                                        Text(
                                            text = displayTitle,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = cs.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Text(
                                            text = LocaleDateHelper.formatShortDate(tx.dateMillis, languageCode),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                val signedFormatted = if (isWithdraw) {
                                    CurrencyUtils.formatAmount(-abs(tx.amount), currencySymbol)
                                } else {
                                    "+${CurrencyUtils.formatAmount(abs(tx.amount), currencySymbol)}"
                                }
                                Text(
                                    text = signedFormatted,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = numberFont
                                    ),
                                    color = if (isWithdraw) expenseColor else incomeColor
                                )
                            }
                        }
                    }
                }

                // "Eliminar meta" separated cleanly at the very bottom!
                item(key = "detail_delete_bottom") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 36.dp, bottom = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TextButton(
                            onClick = {
                                alcanciaHaptics.tick()
                                onDeleteGoal()
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("delete_goal_bottom_button"),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.goals_delete_goal_button),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = cs.error
                            )
                        }
                    }
                }
            }
        }
    }

    // Transaction manage / delete dialogs
    val manageTx = txToEdit
    if (manageTx != null) {
        val isWithdraw = manageTx.type == "SAVING_WITHDRAW"
        AlertDialog(
            onDismissRequest = { txToEdit = null },
            containerColor = cs.surfaceContainerHigh,
            titleContentColor = cs.onSurface,
            textContentColor = cs.onSurfaceVariant,
            title = {
                Text(
                    text = "${if (isWithdraw) stringResource(R.string.goals_withdraw_short) else stringResource(R.string.goals_deposit_short)} • ${CurrencyUtils.formatAmount(manageTx.amount, currencySymbol)}",
                    fontWeight = FontWeight.Bold
                )
            },
            text = { Text(stringResource(R.string.goals_tx_ctx_body)) },
            confirmButton = {
                val deleteGoalTxInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        txToDelete = manageTx
                        txToEdit = null
                    },
                    interactionSource = deleteGoalTxInteraction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.error,
                        contentColor = cs.onError
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier
                            .size(18.dp)
                            .iconGesture(deleteGoalTxInteraction, IconGesture.Shake)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_delete), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { txToEdit = null }) {
                    Text(stringResource(R.string.action_close), color = cs.onSurfaceVariant)
                }
            }
        )
    }

    val deleteTx = txToDelete
    if (deleteTx != null) {
        AlertDialog(
            onDismissRequest = { txToDelete = null },
            containerColor = cs.surfaceContainerHigh,
            titleContentColor = cs.onSurface,
            textContentColor = cs.onSurfaceVariant,
            title = { Text(stringResource(R.string.goals_tx_delete_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.goals_tx_delete_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        alcanciaHaptics.confirm()
                        onDeleteTransaction(deleteTx)
                        txToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.error,
                        contentColor = cs.onError
                    )
                ) {
                    Text(stringResource(R.string.action_delete), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { txToDelete = null }) {
                    Text(stringResource(R.string.action_cancel), color = cs.onSurfaceVariant)
                }
            }
        )
    }
}

// =========================================================================
// 3. HOJA DE APORTAR / RETIRAR
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalKeypadBottomSheet(
    goalWithProgress: GoalWithProgress,
    initialIsWithdrawal: Boolean,
    availableBalance: Double,
    currencySymbol: String,
    incomeColor: Color,
    expenseColor: Color,
    animationsEnabled: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (isWithdrawal: Boolean, amount: Double, note: String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val alcanciaHaptics = LocalAlcanciaHaptics.current
    val goal = goalWithProgress.goal
    val numberFont = LocalNumberFontFamily.current
    val saved = goalWithProgress.savedAmount.coerceAtLeast(0.0)
    val target = goal.targetAmount
    val clampedProgress = goalWithProgress.progress.coerceIn(0f, 1f)
    val percentage = (clampedProgress * 100).toInt()

    var isWithdrawal by remember { mutableStateOf(initialIsWithdrawal) }
    var amountString by remember { mutableStateOf("0") }
    var noteText by remember { mutableStateOf("") }

    val parsedAmount = amountString.toDoubleOrNull() ?: 0.0
    val safeAvailable = availableBalance.coerceAtLeast(0.0)
    val maxAllowed = if (isWithdrawal) saved else safeAvailable
    val sharedValidationError = AlcanciaViewModel.validateGoalMovement(
        isWithdrawal = isWithdrawal,
        amount = parsedAmount,
        savedAmount = saved,
        availableBalance = availableBalance,
        currencySymbol = currencySymbol
    )
    val isAmountExceeded = parsedAmount > maxAllowed + AMOUNT_EPSILON
    val isConfirmEnabled = sharedValidationError == null

    val modeAccentColor by animateColorAsState(
        targetValue = if (isWithdrawal) expenseColor else incomeColor,
        animationSpec = if (!animationsEnabled) snap() else tween(160),
        label = "sheet_mode_accent"
    )
    val onModeAccentColor = remember(modeAccentColor, cs.onPrimary) {
        expressiveContrastTextColor(modeAccentColor, cs.onPrimary)
    }

    val amountDisplayColor by animateColorAsState(
        targetValue = if (isAmountExceeded) cs.error else modeAccentColor,
        animationSpec = if (!animationsEnabled) snap() else tween(140),
        label = "sheet_amount_color"
    )

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    AlcanciaModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = cs.surfaceContainerLow,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(cs.outlineVariant)
            )
        }
    ) {
        BackHandler(onBack = onDismiss)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Mini scalloped cookie + goal name + "$saved de $target"
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val miniCookieBg = if (goalWithProgress.isCompleted) incomeColor else cs.primaryContainer
                val miniCookieFg = expressiveContrastTextColor(
                    background = miniCookieBg,
                    preferred = if (goalWithProgress.isCompleted) cs.onPrimary else cs.onPrimaryContainer
                )
                ExpressiveMetasCookie(
                    progress = clampedProgress,
                    size = 48.dp,
                    containerColor = miniCookieBg,
                    animationsEnabled = animationsEnabled,
                    rotationDurationMs = 24000
                ) {
                    Text(
                        text = "$percentage%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = miniCookieFg,
                        maxLines = 1
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = goal.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(
                            R.string.inicio_progress_of_fmt,
                            CurrencyUtils.formatCompact(saved, currencySymbol),
                            CurrencyUtils.formatCompact(target, currencySymbol)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Connected morphing selector: Aportar / Retirar (with neighbor compression + horizontal drag)
            val currentWithdrawState by rememberUpdatedState(isWithdrawal)
            val hapticsState by rememberUpdatedState(alcanciaHaptics)
            val depTabInteraction = remember { MutableInteractionSource() }
            val wdTabInteraction = remember { MutableInteractionSource() }
            val depTabPressed by depTabInteraction.collectIsPressedAsState()
            val wdTabPressed by wdTabInteraction.collectIsPressedAsState()

            val weightSpec = if (!animationsEnabled) snap<Float>() else spring(dampingRatio = 0.56f, stiffness = 360f)
            val cornerSpec = if (!animationsEnabled) snap<Dp>() else spring(dampingRatio = 0.52f, stiffness = 380f)

            val depTabWeight by animateFloatAsState(
                targetValue = when {
                    depTabPressed -> 1.24f
                    wdTabPressed -> 0.88f
                    !isWithdrawal -> 1.08f
                    else -> 0.96f
                },
                animationSpec = weightSpec,
                label = "sheet_dep_tab_weight"
            )
            val wdTabWeight by animateFloatAsState(
                targetValue = when {
                    wdTabPressed -> 1.24f
                    depTabPressed -> 0.88f
                    isWithdrawal -> 1.08f
                    else -> 0.96f
                },
                animationSpec = weightSpec,
                label = "sheet_wd_tab_weight"
            )

            val depOuterR by animateDpAsState(if (depTabPressed) 14.dp else 26.dp, cornerSpec, label = "dep_tab_outer")
            val depInnerR by animateDpAsState(if (!isWithdrawal || depTabPressed) 20.dp else 8.dp, cornerSpec, label = "dep_tab_inner")
            val wdOuterR by animateDpAsState(if (wdTabPressed) 14.dp else 26.dp, cornerSpec, label = "wd_tab_outer")
            val wdInnerR by animateDpAsState(if (isWithdrawal || wdTabPressed) 20.dp else 8.dp, cornerSpec, label = "wd_tab_inner")

            val depTabBg by animateColorAsState(
                targetValue = if (!isWithdrawal) incomeColor else cs.surfaceContainerHigh,
                animationSpec = if (!animationsEnabled) snap() else tween(140),
                label = "dep_tab_bg"
            )
            val wdTabBg by animateColorAsState(
                targetValue = if (isWithdrawal) expenseColor else cs.surfaceContainerHigh,
                animationSpec = if (!animationsEnabled) snap() else tween(140),
                label = "wd_tab_bg"
            )
            val depTabFg = if (!isWithdrawal) {
                expressiveContrastTextColor(incomeColor, cs.onPrimary)
            } else {
                cs.onSurface
            }
            val wdTabFg = if (isWithdrawal) {
                expressiveContrastTextColor(expenseColor, cs.onPrimary)
            } else {
                cs.onSurface
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                val targetWithdraw = offset.x >= size.width / 2f
                                if (targetWithdraw != currentWithdrawState) {
                                    hapticsState.tick()
                                    isWithdrawal = targetWithdraw
                                }
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val targetWithdraw = change.position.x >= size.width / 2f
                                if (targetWithdraw != currentWithdrawState) {
                                    hapticsState.tick()
                                    isWithdrawal = targetWithdraw
                                }
                            }
                        )
                    },
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val depShape = RoundedCornerShape(
                    topStart = depOuterR,
                    bottomStart = depOuterR,
                    topEnd = depInnerR,
                    bottomEnd = depInnerR
                )
                Surface(
                    modifier = Modifier
                        .weight(depTabWeight)
                        .heightIn(min = 48.dp)
                        .expressivePress(depTabInteraction, pressedScale = 0.94f)
                        .clip(depShape)
                        .clickable(
                            interactionSource = depTabInteraction,
                            indication = null,
                            role = Role.Tab
                        ) {
                            if (isWithdrawal) {
                                alcanciaHaptics.tick()
                                isWithdrawal = false
                            }
                        },
                    shape = depShape,
                    color = depTabBg
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.goals_deposit_label),
                            fontSize = 15.sp,
                            fontWeight = if (!isWithdrawal) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = depTabFg,
                            maxLines = 1
                        )
                    }
                }

                val wdShape = RoundedCornerShape(
                    topStart = wdInnerR,
                    bottomStart = wdInnerR,
                    topEnd = wdOuterR,
                    bottomEnd = wdOuterR
                )
                Surface(
                    modifier = Modifier
                        .weight(wdTabWeight)
                        .heightIn(min = 48.dp)
                        .expressivePress(wdTabInteraction, pressedScale = 0.94f)
                        .clip(wdShape)
                        .clickable(
                            interactionSource = wdTabInteraction,
                            indication = null,
                            role = Role.Tab
                        ) {
                            if (!isWithdrawal) {
                                alcanciaHaptics.tick()
                                isWithdrawal = true
                            }
                        },
                    shape = wdShape,
                    color = wdTabBg
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.goals_withdraw_label),
                            fontSize = 15.sp,
                            fontWeight = if (isWithdrawal) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = wdTabFg,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Giant counting amount (+$20 / -$20)
            val signPrefix = if (isWithdrawal) "-" else "+"
            val displayFormattedAmount = "$signPrefix$currencySymbol$amountString"
            RollingCounterText(
                formattedText = displayFormattedAmount,
                numericValue = if (isWithdrawal) -parsedAmount else parsedAmount,
                style = TextStyle(
                    fontSize = 52.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = numberFont,
                    letterSpacing = (-1.5).sp,
                    textAlign = TextAlign.Center
                ),
                color = amountDisplayColor,
                animationsEnabled = animationsEnabled,
                minFontSizeSp = 28f,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Live balance preview
            if (!isWithdrawal) {
                val projectedAvail = availableBalance - parsedAmount
                Text(
                    text = stringResource(
                        R.string.goals_preview_deposit_fmt,
                        CurrencyUtils.formatCompact(availableBalance, currencySymbol),
                        CurrencyUtils.formatCompact(projectedAvail, currencySymbol)
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (isAmountExceeded || availableBalance < -AMOUNT_EPSILON) cs.error else cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            } else {
                val projectedSaved = saved - parsedAmount
                val projectedAvail = availableBalance + parsedAmount
                Text(
                    text = stringResource(
                        R.string.goals_preview_withdraw_saved_fmt,
                        CurrencyUtils.formatCompact(saved, currencySymbol),
                        CurrencyUtils.formatCompact(projectedSaved, currencySymbol)
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (isAmountExceeded) cs.error else cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(
                        R.string.goals_preview_withdraw_avail_fmt,
                        CurrencyUtils.formatCompact(availableBalance, currencySymbol),
                        CurrencyUtils.formatCompact(projectedAvail, currencySymbol)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick amount chips: +$10, +$20, Todo $max (FlowRow so nothing clips on any width)
            val quickPrefix = if (isWithdrawal) "-" else "+"
            val quickChips = listOf(
                Triple(
                    "$quickPrefix${CurrencyUtils.formatCompact(10.0, currencySymbol)}",
                    10.0,
                    10.0 <= maxAllowed + AMOUNT_EPSILON
                ),
                Triple(
                    "$quickPrefix${CurrencyUtils.formatCompact(20.0, currencySymbol)}",
                    20.0,
                    20.0 <= maxAllowed + AMOUNT_EPSILON
                ),
                Triple(
                    stringResource(R.string.goals_quick_all_fmt, CurrencyUtils.formatCompact(maxAllowed, currencySymbol)),
                    maxAllowed,
                    maxAllowed > AMOUNT_EPSILON
                )
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for ((label, value, chipEnabled) in quickChips) {
                    val isSelected = chipEnabled && abs(parsedAmount - value) < AMOUNT_EPSILON
                    val chipInteraction = remember { MutableInteractionSource() }
                    val chipPressed by chipInteraction.collectIsPressedAsState()
                    val chipCorner by animateDpAsState(
                        targetValue = if (chipPressed) 12.dp else 24.dp,
                        animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 0.52f, stiffness = 380f),
                        label = "quick_chip_corner"
                    )
                    val chipBg by animateColorAsState(
                        targetValue = when {
                            isSelected -> cs.primaryContainer
                            else -> Color.Transparent
                        },
                        animationSpec = if (!animationsEnabled) snap() else tween(120),
                        label = "quick_chip_bg"
                    )
                    val chipTextColor = when {
                        !chipEnabled -> cs.onSurfaceVariant.copy(alpha = 0.42f)
                        isSelected -> cs.onPrimaryContainer
                        else -> cs.onSurface
                    }
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .expressivePress(chipInteraction, pressedScale = 0.92f)
                            .clip(RoundedCornerShape(chipCorner))
                            .clickable(
                                enabled = chipEnabled,
                                interactionSource = chipInteraction,
                                indication = null,
                                role = Role.Button
                            ) {
                                alcanciaHaptics.tick()
                                amountString = formatChipNumeric(value)
                            },
                        shape = RoundedCornerShape(chipCorner),
                        color = chipBg,
                        border = if (isSelected) null else BorderStroke(
                            1.dp,
                            if (chipEnabled) cs.outlineVariant else cs.outlineVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = chipTextColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3x4 Organic Morphing Numeric Keypad
            val keyRows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(".", "0", "DEL")
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (row in keyRows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (key in row) {
                            val keyInteraction = remember { MutableInteractionSource() }
                            val keyPressed by keyInteraction.collectIsPressedAsState()
                            val keyCorner by animateDpAsState(
                                targetValue = if (keyPressed) 14.dp else 28.dp,
                                animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 0.46f, stiffness = 420f),
                                label = "goal_key_corner"
                            )
                            val keyBg by animateColorAsState(
                                targetValue = if (keyPressed) cs.surfaceContainerHighest else cs.surfaceContainer,
                                animationSpec = if (!animationsEnabled) snap() else tween(80),
                                label = "goal_key_bg"
                            )
                            val keyDesc = if (key == "DEL") stringResource(R.string.action_delete) else key
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .semantics { contentDescription = keyDesc }
                                    .expressivePress(keyInteraction, pressedScale = 0.88f)
                                    .clip(RoundedCornerShape(keyCorner))
                                    .clickable(
                                        interactionSource = keyInteraction,
                                        indication = null,
                                        role = Role.Button
                                    ) {
                                        alcanciaHaptics.tick()
                                        when (key) {
                                            "DEL" -> {
                                                amountString = if (amountString.length > 1) {
                                                    amountString.dropLast(1)
                                                } else {
                                                    "0"
                                                }
                                            }
                                            "." -> {
                                                if (!amountString.contains(".")) {
                                                    amountString += "."
                                                }
                                            }
                                            else -> {
                                                if (amountString == "0") {
                                                    amountString = key
                                                } else {
                                                    val dotIdx = amountString.indexOf('.')
                                                    if (dotIdx == -1 || amountString.length - dotIdx <= 2) {
                                                        if (amountString.length < 9) {
                                                            amountString += key
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                shape = RoundedCornerShape(keyCorner),
                                color = keyBg
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (key == "DEL") {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = null,
                                            tint = cs.onSurface,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Text(
                                            text = key,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = cs.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Optional Note field
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = {
                    Text(stringResource(R.string.goals_note_optional), color = cs.onSurfaceVariant)
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = cs.onSurface,
                    unfocusedTextColor = cs.onSurface,
                    focusedContainerColor = cs.surfaceContainer,
                    unfocusedContainerColor = cs.surfaceContainer,
                    focusedBorderColor = modeAccentColor,
                    unfocusedBorderColor = cs.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Inline disabled reason when amount is 0 or exceeds allowed limit
            val validationReason = when {
                !isWithdrawal && safeAvailable <= AMOUNT_EPSILON ->
                    stringResource(R.string.goals_no_available_balance)
                isWithdrawal && saved <= AMOUNT_EPSILON ->
                    stringResource(R.string.goals_no_saved_to_withdraw)
                !isWithdrawal && isAmountExceeded ->
                    stringResource(R.string.goals_deposit_exceed_fmt, CurrencyUtils.formatCompact(safeAvailable, currencySymbol))
                isWithdrawal && isAmountExceeded ->
                    stringResource(R.string.goals_withdraw_exceed_fmt, CurrencyUtils.formatCompact(saved, currencySymbol))
                parsedAmount <= AMOUNT_EPSILON ->
                    stringResource(R.string.goals_amount_zero_hint, CurrencyUtils.formatCompact(0.0, currencySymbol))
                else -> null
            }

            AnimatedVisibility(
                visible = validationReason != null,
                enter = if (!animationsEnabled) androidx.compose.animation.EnterTransition.None else fadeIn(tween(120)) + expandVertically(tween(140)),
                exit = if (!animationsEnabled) androidx.compose.animation.ExitTransition.None else fadeOut(tween(90)) + shrinkVertically(tween(100))
            ) {
                if (validationReason != null) {
                    Text(
                        text = validationReason,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isAmountExceeded || maxAllowed <= AMOUNT_EPSILON) cs.error else cs.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val defaultWithdrawNote = stringResource(R.string.goals_default_withdraw_note_fmt, goal.name)
            val defaultDepositNote = stringResource(R.string.goals_default_deposit_note_fmt, goal.name)

            val confirmInteraction = remember { MutableInteractionSource() }
            val confirmPressed by confirmInteraction.collectIsPressedAsState()
            val confirmCorner by animateDpAsState(
                targetValue = if (confirmPressed) 14.dp else 28.dp,
                animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 0.50f, stiffness = 380f),
                label = "goal_confirm_corner"
            )
            val ctaText = if (parsedAmount > AMOUNT_EPSILON) {
                val formatted = CurrencyUtils.formatCompact(parsedAmount, currencySymbol)
                stringResource(if (isWithdrawal) R.string.goals_confirm_withdraw_fmt else R.string.goals_confirm_deposit_fmt, formatted)
            } else {
                stringResource(if (isWithdrawal) R.string.goals_withdraw_label else R.string.goals_deposit_label)
            }

            Button(
                onClick = {
                    if (!isConfirmEnabled) return@Button
                    val note = if (noteText.isBlank()) {
                        if (isWithdrawal) defaultWithdrawNote else defaultDepositNote
                    } else {
                        noteText.trim()
                    }
                    onConfirm(isWithdrawal, parsedAmount, note)
                },
                enabled = isConfirmEnabled,
                shape = RoundedCornerShape(confirmCorner),
                interactionSource = confirmInteraction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = modeAccentColor,
                    contentColor = onModeAccentColor,
                    disabledContainerColor = cs.surfaceContainerHighest,
                    disabledContentColor = cs.onSurfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .expressivePress(confirmInteraction, pressedScale = 0.94f)
            ) {
                Text(
                    text = ctaText,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// =========================================================================
// GOAL EDITOR DIALOG (Preserved existing behavior)
// =========================================================================

@Composable
private fun GoalEditorDialog(
    goalToEdit: GoalEntity?,
    currencySymbol: String,
    languageCode: String,
    palette: InicioPalette.Colors,
    onDismiss: () -> Unit,
    onSave: (name: String, emoji: String, targetAmount: Double, deadlineDateMillis: Long?) -> Unit
) {
    var name by remember { mutableStateOf(goalToEdit?.name ?: "") }
    var emoji by remember { mutableStateOf(goalToEdit?.emoji ?: "🎯") }
    var targetStr by remember { mutableStateOf(if (goalToEdit != null) goalToEdit.targetAmount.toString() else "") }
    var deadlineDateMillis by remember { mutableStateOf(goalToEdit?.deadlineDateMillis) }
    var showDeadlinePicker by remember { mutableStateOf(false) }

    val cs = MaterialTheme.colorScheme
    val emojis = listOf("🎯", "🏖️", "💻", "🚗", "🏠", "💍", "🎓", "📱", "✈️", "💰", "🎮", "🚴")
    val targetVal = targetStr.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surfaceContainerHigh,
        titleContentColor = cs.onSurface,
        textContentColor = cs.onSurfaceVariant,
        title = {
            Text(
                text = stringResource(if (goalToEdit != null) R.string.goals_edit_goal else R.string.goals_new_goal),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.goals_name_label), color = cs.onSurfaceVariant) },
                    placeholder = { Text(stringResource(R.string.goals_name_placeholder), color = cs.onSurfaceVariant.copy(alpha = 0.6f)) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = cs.onSurface,
                        unfocusedTextColor = cs.onSurface,
                        focusedBorderColor = cs.primary,
                        unfocusedBorderColor = cs.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(R.string.goals_icon_label),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (e in emojis) {
                        val isSelected = emoji == e
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) cs.primaryContainer else cs.surfaceContainer)
                                .clickable { emoji = e },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = e, fontSize = 20.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value = targetStr,
                    onValueChange = { targetStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(stringResource(R.string.goals_target_amount_fmt, currencySymbol), color = cs.onSurfaceVariant) },
                    placeholder = { Text(stringResource(R.string.goals_target_placeholder), color = cs.onSurfaceVariant.copy(alpha = 0.6f)) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = cs.onSurface,
                        unfocusedTextColor = cs.onSurface,
                        focusedBorderColor = cs.primary,
                        unfocusedBorderColor = cs.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.goals_deadline_optional),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurfaceVariant
                    )
                    if (deadlineDateMillis != null) {
                        Text(
                            text = stringResource(R.string.goals_remove_deadline),
                            fontSize = 12.sp,
                            color = cs.primary,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { deadlineDateMillis = null }
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showDeadlinePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val label = if (deadlineDateMillis != null) {
                        LocaleDateHelper.formatLongDate(deadlineDateMillis!!, languageCode)
                    } else {
                        stringResource(R.string.goals_select_deadline)
                    }
                    Text(label, color = cs.onSurface)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && targetVal > 0.0) {
                        onSave(name.trim(), emoji, targetVal, deadlineDateMillis)
                    }
                },
                enabled = name.isNotBlank() && targetVal > 0.0,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primary,
                    contentColor = cs.onPrimary,
                    disabledContainerColor = cs.surfaceContainerHighest,
                    disabledContentColor = cs.onSurfaceVariant
                )
            ) {
                Text(stringResource(R.string.action_save), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = cs.onSurfaceVariant)
            }
        }
    )

    if (showDeadlinePicker) {
        val defaultMillis = deadlineDateMillis ?: Calendar.getInstance().apply { add(Calendar.MONTH, 6) }.timeInMillis
        CustomDatePickerSheet(
            initialDateMillis = defaultMillis,
            palette = palette,
            title = stringResource(R.string.goals_deadline_picker_title),
            showQuickShortcuts = false,
            onDismiss = { showDeadlinePicker = false },
            onConfirm = { year, month, day ->
                val newCal = Calendar.getInstance().apply { set(year, month, day, 12, 0) }
                deadlineDateMillis = newCal.timeInMillis
                showDeadlinePicker = false
            }
        )
    }
}
