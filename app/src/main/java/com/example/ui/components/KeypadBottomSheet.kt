@file:OptIn(ExperimentalLayoutApi::class)

package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import android.widget.Toast
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CategoryEntity
import com.example.data.model.GoalEntity
import com.example.data.model.TransactionEntity
import com.example.ui.screens.InicioPalette
import com.example.ui.theme.LocalExpenseColor
import com.example.ui.theme.LocalIncomeColor
import com.example.ui.theme.LocalNumberFontFamily
import com.example.ui.theme.LocalSavingsColor
import com.example.ui.theme.getCategoryColor
import com.example.util.LocalAlcanciaHaptics
import com.example.util.LocaleDateHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionBottomSheet(
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    categories: List<CategoryEntity>,
    goals: List<GoalEntity> = emptyList(),
    currencySymbol: String,
    initialTransaction: TransactionEntity? = null,
    initialType: String = "EXPENSE",
    initialAmount: Double? = null,
    initialNote: String? = null,
    isLocalAiEnabled: Boolean = false,
    onSuggestCategory: ((description: String, onResult: (CategoryEntity?) -> Unit, onError: (String) -> Unit) -> Unit)? = null,
    onDismiss: () -> Unit,
    onCreateGoal: (() -> Unit)? = null,
    onSave: (
        type: String, // "EXPENSE", "INCOME", "SAVING_DEPOSIT", "SAVING_WITHDRAW"
        amount: Double,
        category: CategoryEntity?,
        note: String,
        dateMillis: Long,
        repeat: String,
        goal: GoalEntity?,
        timeString: String?,
        customRepeatDays: String
    ) -> Unit
) {
    val context = LocalContext.current
    val languageCode = LocalConfiguration.current.locales[0].language

    val incomeColor = LocalIncomeColor.current
    val expenseColor = LocalExpenseColor.current
    val savingsColor = LocalSavingsColor.current
    val numberFont = LocalNumberFontFamily.current

    // Initial mode detection
    val initialMode = when {
        initialTransaction != null -> when (initialTransaction.type) {
            "INCOME" -> "INCOME"
            "SAVING_DEPOSIT", "SAVING_WITHDRAW" -> "SAVINGS"
            else -> "EXPENSE"
        }
        initialType == "INCOME" -> "INCOME"
        initialType == "SAVINGS" || initialType == "SAVING_DEPOSIT" -> "SAVINGS"
        else -> "EXPENSE"
    }

    val alcanciaHaptics = LocalAlcanciaHaptics.current
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val pickerPalette = keypadPickerPalette()
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var dateChipBounds by remember { mutableStateOf<Rect?>(null) }
    var timeChipBounds by remember { mutableStateOf<Rect?>(null) }

    var mainTab by remember { mutableStateOf(initialMode) } // "EXPENSE", "INCOME", "SAVINGS"
    var savingSubtype by remember {
        mutableStateOf(if (initialTransaction?.type == "SAVING_WITHDRAW") "WITHDRAW" else "DEPOSIT")
    }

    var selectedGoal by remember {
        mutableStateOf(goals.find { it.id == initialTransaction?.goalId } ?: goals.firstOrNull())
    }

    var amountString by remember {
        val initAmt = initialTransaction?.amount ?: initialAmount
        mutableStateOf(
            if (initAmt != null) {
                if (initAmt % 1.0 == 0.0) initAmt.toInt().toString() else initAmt.toString()
            } else "0"
        )
    }

    // Retain existing category silently if editing an old transaction, never show it, null for new
    val existingCategory = remember {
        if (initialTransaction != null && initialTransaction.categoryId.isNotBlank()) {
            categories.firstOrNull { it.id == initialTransaction.categoryId }
                ?: CategoryEntity(
                    id = initialTransaction.categoryId,
                    name = initialTransaction.categoryName,
                    emoji = initialTransaction.categoryEmoji,
                    colorHex = "#9E9E9E",
                    monthlyBudgetLimit = null,
                    isDefault = false,
                    sortOrder = 0
                )
        } else null
    }

    var noteText by remember {
        mutableStateOf(initialTransaction?.note ?: initialNote ?: "")
    }
    var selectedDateMillis by remember {
        mutableLongStateOf(initialTransaction?.dateMillis ?: System.currentTimeMillis())
    }
    var selectedTimeString by remember {
        mutableStateOf(initialTransaction?.timeString)
    }
    var repeatOption by remember {
        mutableStateOf(initialTransaction?.repeatInterval ?: "NONE") // "NONE", "DAILY", "WEEKLY", "MONTHLY", "CUSTOM"
    }
    var customRepeatDaysSet by remember {
        val initDays = initialTransaction?.customRepeatDays?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }?.toSet() ?: emptySet()
        mutableStateOf(initDays)
    }

    val parsedAmount = amountString.toDoubleOrNull() ?: 0.0

    val rawActiveColor = when (mainTab) {
        "INCOME" -> incomeColor
        "SAVINGS" -> savingsColor
        else -> expenseColor
    }
    val activeColor by animateColorAsState(
        targetValue = rawActiveColor,
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 180),
        label = "keypad_active_color"
    )

    AlcanciaModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 44.dp, height = 5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 36.dp)
        ) {
            val cs = MaterialTheme.colorScheme
            val headerTitle = when {
                initialTransaction != null -> stringResource(R.string.keypad_edit_movement)
                mainTab == "INCOME" -> if (languageCode == "es") "Nuevo ingreso" else "New income"
                mainTab == "SAVINGS" -> stringResource(R.string.label_saving)
                else -> if (languageCode == "es") "Nuevo gasto" else "New expense"
            }

            // Header (Plate 2): tonal circular close button on the left + dynamic bold title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = cs.surfaceContainerHigh,
                    modifier = Modifier.size(48.dp)
                ) {
                    AlcanciaIconButton(
                        onClick = {
                            alcanciaHaptics.tick()
                            onDismiss()
                        },
                        gesture = IconGesture.Rotate90,
                        visualSize = 48.dp
                    ) { iconModifier ->
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = cs.onSurface,
                            modifier = iconModifier.size(20.dp)
                        )
                    }
                }
                AnimatedContent(
                    targetState = headerTitle,
                    transitionSpec = {
                        if (!animationsEnabled) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            (fadeIn(tween(120)) + slideInVertically(tween(140)) { it / 3 }) togetherWith
                                fadeOut(tween(80))
                        }
                    },
                    label = "keypad_header_title",
                    modifier = Modifier.weight(1f)
                ) { titleText ->
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Hero Amount Display (Plate 2): displayLarge bold, right below header
            val prefixSign = when (mainTab) {
                "INCOME" -> "+"
                "SAVINGS" -> if (savingSubtype == "WITHDRAW") "+" else "-"
                else -> "-"
            }
            AnimatedContent(
                targetState = "$prefixSign$currencySymbol$amountString",
                transitionSpec = {
                    if (!animationsEnabled) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        (fadeIn(tween(110)) +
                            slideInVertically(
                                animationSpec = spring(
                                    dampingRatio = 0.65f,
                                    stiffness = 460f
                                )
                            ) { it / 3 } +
                            scaleIn(
                                animationSpec = spring(
                                    dampingRatio = 0.62f,
                                    stiffness = 420f
                                ),
                                initialScale = 0.90f
                            )) togetherWith fadeOut(tween(70))
                    }
                },
                label = "keypad_amount_anim",
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("keypad_amount_display")
            ) { displayed ->
                Text(
                    text = displayed,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = numberFont,
                        fontSize = 54.sp,
                        lineHeight = 60.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = activeColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3-way Connected ToggleButton Group (draggable + tappable): Gasto | Ingreso | Ahorro
            val tabKeys = remember { listOf("EXPENSE", "INCOME", "SAVINGS") }
            val tabItems = listOf(
                Triple("EXPENSE", stringResource(R.string.label_expense), Icons.Default.ArrowDownward),
                Triple("INCOME", stringResource(R.string.label_income), Icons.Default.ArrowUpward),
                Triple("SAVINGS", stringResource(R.string.label_saving), Icons.Default.Savings)
            )
            val currentMainTabState by rememberUpdatedState(mainTab)
            val hapticsState by rememberUpdatedState(alcanciaHaptics)

            @OptIn(ExperimentalMaterial3ExpressiveApi::class)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        var lastDragIdx = -1
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                val segWidth = (size.width / 3f).coerceAtLeast(1f)
                                val idx = (offset.x / segWidth).toInt().coerceIn(0, 2)
                                lastDragIdx = tabKeys.indexOf(currentMainTabState).coerceAtLeast(0)
                                if (idx != lastDragIdx) {
                                    lastDragIdx = idx
                                    hapticsState.tick()
                                    mainTab = tabKeys[idx]
                                }
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val segWidth = (size.width / 3f).coerceAtLeast(1f)
                                val idx = (change.position.x / segWidth).toInt().coerceIn(0, 2)
                                if (idx != lastDragIdx) {
                                    lastDragIdx = idx
                                    hapticsState.tick()
                                    mainTab = tabKeys[idx]
                                }
                            },
                            onDragEnd = { lastDragIdx = -1 },
                            onDragCancel = { lastDragIdx = -1 }
                        )
                    },
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabItems.forEach { (key, label, icon) ->
                    val isSelected = mainTab == key
                    val semanticColor = when (key) {
                        "INCOME" -> incomeColor
                        "SAVINGS" -> savingsColor
                        else -> expenseColor
                    }
                    val onSemanticColor = expressiveContrastTextColor(
                        background = semanticColor,
                        preferred = cs.onPrimary
                    )
                    val interactionSource = remember(key) { MutableInteractionSource() }
                    val pillRadius by animateDpAsState(
                        targetValue = if (isSelected) 28.dp else 18.dp,
                        animationSpec = if (!animationsEnabled) snap() else ExpressiveSpringDp,
                        label = "tab_pill_radius_$key"
                    )
                    val containerColor by animateColorAsState(
                        targetValue = if (isSelected) semanticColor else cs.surfaceContainerHigh,
                        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 160),
                        label = "tab_pill_bg_$key"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) onSemanticColor else cs.onSurfaceVariant,
                        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 160),
                        label = "tab_pill_fg_$key"
                    )

                    Surface(
                        onClick = {
                            if (!isSelected) {
                                alcanciaHaptics.tick()
                                mainTab = key
                            }
                        },
                        interactionSource = interactionSource,
                        shape = RoundedCornerShape(pillRadius),
                        color = containerColor,
                        tonalElevation = if (isSelected) 3.dp else 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .expressivePress(interactionSource, pressedScale = 0.92f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // If Ahorro: Sub-toggle (Aporte vs Retiro) and Goal Picker (FlowRow)
            if (mainTab == "SAVINGS") {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SavingsSubtypePill(
                        label = stringResource(R.string.keypad_deposit_pill),
                        selected = savingSubtype == "DEPOSIT",
                        accentColor = cs.primary,
                        onClick = {
                            if (savingSubtype != "DEPOSIT") {
                                alcanciaHaptics.tick()
                                savingSubtype = "DEPOSIT"
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SavingsSubtypePill(
                        label = stringResource(R.string.keypad_withdraw_pill),
                        selected = savingSubtype == "WITHDRAW",
                        accentColor = cs.primary,
                        onClick = {
                            if (savingSubtype != "WITHDRAW") {
                                alcanciaHaptics.tick()
                                savingSubtype = "WITHDRAW"
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (goals.isEmpty()) {
                    Surface(
                        color = cs.surfaceContainerHigh,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.keypad_no_goals),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = cs.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (onCreateGoal != null) {
                                val createGoalInteraction = remember { MutableInteractionSource() }
                                OutlinedButton(
                                    onClick = {
                                        onDismiss()
                                        onCreateGoal()
                                    },
                                    interactionSource = createGoalInteraction,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .iconGesture(createGoalInteraction, IconGesture.Rotate90)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.keypad_create_first_goal), maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.keypad_select_goal),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (g in goals) {
                            val isGoalSelected = selectedGoal?.id == g.id
                            val goalChipInteraction = remember { MutableInteractionSource() }
                            FilterChip(
                                selected = isGoalSelected,
                                onClick = {
                                    alcanciaHaptics.tick()
                                    selectedGoal = g
                                },
                                interactionSource = goalChipInteraction,
                                leadingIcon = if (isGoalSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                label = {
                                    Text(
                                        "${g.emoji} ${g.name}",
                                        fontWeight = if (isGoalSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                shape = RoundedCornerShape(20.dp),
                                border = null,
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = cs.surfaceContainerHigh,
                                    labelColor = cs.onSurface,
                                    selectedContainerColor = cs.primary,
                                    selectedLabelColor = cs.onPrimary,
                                    selectedLeadingIconColor = cs.onPrimary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .expressivePress(goalChipInteraction, pressedScale = 0.90f)
                            )
                        }
                        if (onCreateGoal != null) {
                            val addGoalInteraction = remember { MutableInteractionSource() }
                            FilterChip(
                                selected = false,
                                onClick = {
                                    alcanciaHaptics.tick()
                                    onDismiss()
                                    onCreateGoal()
                                },
                                interactionSource = addGoalInteraction,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (languageCode == "es") "Meta" else "Goal",
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.5f)),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = cs.surfaceContainer,
                                    labelColor = cs.onSurfaceVariant,
                                    iconColor = cs.primary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .expressivePress(addGoalInteraction, pressedScale = 0.90f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Shared Organic Elevated Numeric Keypad (unified across Inicio & Metas)
            AlcanciaNumericKeypad(
                numberFont = numberFont,
                accentColor = activeColor,
                animationsEnabled = animationsEnabled,
                keyTestTagPrefix = "keypad_",
                onKeyPress = { key ->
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
                                val parts = amountString.split(".")
                                if (parts.size <= 1 || parts[1].length < 2) {
                                    amountString += key
                                }
                            }
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Nota (opcional)
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text(stringResource(R.string.goals_note_optional)) },
                placeholder = {
                    Text(
                        stringResource(
                            if (mainTab == "SAVINGS") R.string.keypad_note_placeholder_savings
                            else R.string.keypad_note_placeholder_default
                        )
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Selector de fecha y Hora
            Text(
                text = stringResource(R.string.keypad_date_and_time),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            val todayMillis = remember {
                Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                }.timeInMillis
            }
            val yesterdayMillis = remember {
                Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, -1)
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                }.timeInMillis
            }

            val dayFormat = remember { SimpleDateFormat("yyyyMMdd", Locale.getDefault()) }
            val isToday = dayFormat.format(Date(selectedDateMillis)) == dayFormat.format(Date(todayMillis))
            val isYesterday = dayFormat.format(Date(selectedDateMillis)) == dayFormat.format(Date(yesterdayMillis))
            val isCustomDate = !isToday && !isYesterday

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val todayChipInteraction = remember { MutableInteractionSource() }
                val tonalChipColors = FilterChipDefaults.filterChipColors(
                    containerColor = cs.surfaceContainerHigh,
                    labelColor = cs.onSurface,
                    iconColor = cs.onSurfaceVariant,
                    selectedContainerColor = cs.primary,
                    selectedLabelColor = cs.onPrimary,
                    selectedLeadingIconColor = cs.onPrimary,
                    selectedTrailingIconColor = cs.onPrimary
                )
                FilterChip(
                    selected = isToday,
                    onClick = {
                        alcanciaHaptics.tick()
                        val currentCal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
                        val todayCal = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, currentCal.get(Calendar.HOUR_OF_DAY))
                            set(Calendar.MINUTE, currentCal.get(Calendar.MINUTE))
                        }
                        selectedDateMillis = todayCal.timeInMillis
                    },
                    interactionSource = todayChipInteraction,
                    leadingIcon = if (isToday) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    label = {
                        Text(
                            stringResource(R.string.action_today),
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = null,
                    colors = tonalChipColors,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .expressivePress(todayChipInteraction, pressedScale = 0.90f)
                )

                val yesterdayChipInteraction = remember { MutableInteractionSource() }
                FilterChip(
                    selected = isYesterday,
                    onClick = {
                        alcanciaHaptics.tick()
                        val currentCal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
                        val yestCal = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_YEAR, -1)
                            set(Calendar.HOUR_OF_DAY, currentCal.get(Calendar.HOUR_OF_DAY))
                            set(Calendar.MINUTE, currentCal.get(Calendar.MINUTE))
                        }
                        selectedDateMillis = yestCal.timeInMillis
                    },
                    interactionSource = yesterdayChipInteraction,
                    leadingIcon = if (isYesterday) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    label = {
                        Text(
                            stringResource(R.string.action_yesterday),
                            fontWeight = if (isYesterday) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = null,
                    colors = tonalChipColors,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .expressivePress(yesterdayChipInteraction, pressedScale = 0.90f)
                )

                val otherDateChipInteraction = remember { MutableInteractionSource() }
                FilterChip(
                    selected = isCustomDate,
                    onClick = {
                        alcanciaHaptics.tick()
                        showDatePicker = true
                    },
                    interactionSource = otherDateChipInteraction,
                    leadingIcon = {
                        Icon(
                            imageVector = if (isCustomDate) Icons.Default.Check else Icons.Default.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        val labelText = if (isCustomDate) {
                            LocaleDateHelper.formatShortDate(selectedDateMillis, languageCode)
                        } else {
                            stringResource(R.string.keypad_other_date)
                        }
                        Text(
                            labelText,
                            fontWeight = if (isCustomDate) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = null,
                    colors = tonalChipColors,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .onGloballyPositioned { dateChipBounds = it.boundsInRoot() }
                        .expressivePress(otherDateChipInteraction, pressedScale = 0.90f)
                )

                // Chip: Hora (opcional) - formato 12h AM/PM
                val timeChipInteraction = remember { MutableInteractionSource() }
                FilterChip(
                    selected = selectedTimeString != null,
                    onClick = {
                        alcanciaHaptics.tick()
                        showTimePicker = true
                    },
                    interactionSource = timeChipInteraction,
                    leadingIcon = {
                        Icon(
                            imageVector = if (selectedTimeString != null) Icons.Default.Check else Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    trailingIcon = if (selectedTimeString != null) {
                        {
                            val removeTimeInteraction = remember { MutableInteractionSource() }
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.keypad_remove_time),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(14.dp)
                                    .iconGesture(removeTimeInteraction, IconGesture.Rotate90)
                                    .clickable(
                                        interactionSource = removeTimeInteraction,
                                        indication = null
                                    ) {
                                        alcanciaHaptics.tick()
                                        selectedTimeString = null
                                    }
                            )
                        }
                    } else null,
                    label = {
                        Text(
                            text = if (selectedTimeString != null) {
                                TimeFormatUtils.format12HourFromStorage(selectedTimeString!!)
                            } else {
                                stringResource(R.string.keypad_time_optional)
                            },
                            fontWeight = if (selectedTimeString != null) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = null,
                    colors = tonalChipColors,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .onGloballyPositioned { timeChipBounds = it.boundsInRoot() }
                        .expressivePress(timeChipInteraction, pressedScale = 0.90f)
                )
            }

            if (mainTab != "SAVINGS") {
                Spacer(modifier = Modifier.height(16.dp))

                // Repetir: No repetir, Diario, Semanal, Mensual, Personalizado
                Text(
                    text = stringResource(R.string.keypad_repeat_label),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                val repeatOptions = listOf(
                    "NONE" to stringResource(R.string.keypad_repeat_none),
                    "DAILY" to stringResource(R.string.keypad_repeat_daily),
                    "WEEKLY" to stringResource(R.string.keypad_repeat_weekly),
                    "MONTHLY" to stringResource(R.string.keypad_repeat_monthly),
                    "CUSTOM" to stringResource(R.string.keypad_repeat_custom)
                )

                val repeatChipColors = FilterChipDefaults.filterChipColors(
                    containerColor = cs.surfaceContainerHigh,
                    labelColor = cs.onSurface,
                    selectedContainerColor = cs.primary,
                    selectedLabelColor = cs.onPrimary,
                    selectedLeadingIconColor = cs.onPrimary
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for ((key, title) in repeatOptions) {
                        val isSelected = repeatOption == key
                        val repeatChipInteraction = remember { MutableInteractionSource() }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                alcanciaHaptics.tick()
                                repeatOption = key
                            },
                            interactionSource = repeatChipInteraction,
                            leadingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            label = {
                                Text(
                                    title,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            shape = RoundedCornerShape(20.dp),
                            border = null,
                            colors = repeatChipColors,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .expressivePress(repeatChipInteraction, pressedScale = 0.90f)
                        )
                    }
                }

                // If Personalizado is selected: Month day selection grid (1 to 31)
                if (repeatOption == "CUSTOM") {
                    Spacer(modifier = Modifier.height(12.dp))
                    CustomRepeatMonthGrid(
                        selectedDays = customRepeatDaysSet,
                        onToggleDay = { day ->
                            alcanciaHaptics.tick()
                            customRepeatDaysSet = if (customRepeatDaysSet.contains(day)) {
                                customRepeatDaysSet - day
                            } else {
                                customRepeatDaysSet + day
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Primary Save Button
            val isSavingsValid = mainTab != "SAVINGS" || selectedGoal != null
            val isRepeatValid = repeatOption != "CUSTOM" || customRepeatDaysSet.isNotEmpty()
            val isSaveEnabled = parsedAmount > 0.0 && isSavingsValid && isRepeatValid

            val saveInteraction = remember { MutableInteractionSource() }
            @OptIn(ExperimentalMaterial3ExpressiveApi::class)
            Button(
                onClick = {
                    if (isSaveEnabled) {
                        alcanciaHaptics.confirm()
                        val finalType = when (mainTab) {
                            "INCOME" -> "INCOME"
                            "SAVINGS" -> if (savingSubtype == "WITHDRAW") "SAVING_WITHDRAW" else "SAVING_DEPOSIT"
                            else -> "EXPENSE"
                        }
                        val sortedDays = customRepeatDaysSet.sorted().joinToString(",")
                        onSave(
                            finalType,
                            parsedAmount,
                            if (mainTab == "SAVINGS") null else existingCategory,
                            noteText,
                            selectedDateMillis,
                            if (mainTab == "SAVINGS") "NONE" else repeatOption,
                            if (mainTab == "SAVINGS") selectedGoal else null,
                            selectedTimeString,
                            if (repeatOption == "CUSTOM") sortedDays else ""
                        )
                    }
                },
                enabled = isSaveEnabled,
                shapes = ButtonDefaults.shapes(
                    shape = RoundedCornerShape(32.dp),
                    pressedShape = RoundedCornerShape(16.dp)
                ),
                interactionSource = saveInteraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .expressivePress(saveInteraction, pressedScale = 0.92f)
                    .testTag("save_transaction_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = activeColor,
                    contentColor = expressiveContrastTextColor(
                        background = activeColor,
                        preferred = cs.onPrimary
                    ),
                    disabledContainerColor = activeColor.copy(alpha = 0.34f),
                    disabledContentColor = cs.onSurface.copy(alpha = 0.68f)
                )
            ) {
                val buttonLabel = when {
                    initialTransaction != null -> stringResource(R.string.action_save_changes)
                    mainTab == "INCOME" -> stringResource(R.string.keypad_save_income)
                    mainTab == "SAVINGS" -> stringResource(
                        if (savingSubtype == "WITHDRAW") R.string.keypad_save_withdraw else R.string.keypad_save_deposit
                    )
                    else -> stringResource(R.string.keypad_save_expense)
                }
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }

    if (showDatePicker) {
        CustomDatePickerSheet(
            initialDateMillis = selectedDateMillis,
            palette = pickerPalette,
            originBounds = dateChipBounds,
            onDismiss = { showDatePicker = false },
            onConfirm = { year, month, dayOfMonth ->
                val newCal = Calendar.getInstance().apply {
                    timeInMillis = selectedDateMillis
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
                selectedDateMillis = newCal.timeInMillis
                showDatePicker = false
            }
        )
    }

    if (showTimePicker) {
        val cal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
        val currentHour = if (selectedTimeString != null) {
            selectedTimeString!!.split(":").firstOrNull()?.toIntOrNull() ?: cal.get(Calendar.HOUR_OF_DAY)
        } else cal.get(Calendar.HOUR_OF_DAY)
        val currentMinute = if (selectedTimeString != null) {
            selectedTimeString!!.split(":").getOrNull(1)?.toIntOrNull() ?: cal.get(Calendar.MINUTE)
        } else cal.get(Calendar.MINUTE)

        CustomTimePickerSheet(
            initialHour24 = currentHour,
            initialMinute = currentMinute,
            palette = pickerPalette,
            originBounds = timeChipBounds,
            onDismiss = { showTimePicker = false },
            onConfirm = { hourOfDay, minute ->
                selectedTimeString = TimeFormatUtils.format24HourStorage(hourOfDay, minute)
                val newCal = Calendar.getInstance().apply {
                    timeInMillis = selectedDateMillis
                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                selectedDateMillis = newCal.timeInMillis
                showTimePicker = false
            }
        )
    }
}

@Composable
private fun keypadPickerPalette(): InicioPalette.Colors {
    val cs = MaterialTheme.colorScheme
    return InicioPalette.Colors(
        bg = cs.background,
        s1 = cs.surfaceContainerLow,
        s2 = cs.surfaceContainer,
        s3 = cs.surfaceContainerHigh,
        brand = cs.primary,
        onBrand = cs.onPrimary,
        accent = cs.primary,
        ingreso = LocalIncomeColor.current,
        gasto = LocalExpenseColor.current,
        ahorro = LocalSavingsColor.current,
        t1 = cs.onSurface,
        t2 = cs.onSurfaceVariant,
        chipBg = cs.secondaryContainer,
        chipLight = cs.onSecondaryContainer,
        ringTrack = cs.surfaceContainerHighest,
        navPillActive = cs.secondaryContainer,
        inactiveBlueGray = cs.onSurfaceVariant
    )
}

@Composable
private fun SegmentedTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val contentTint by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 160),
        label = "txn_seg_tint"
    )

    Box(
        modifier = modifier
            .height(40.dp)
            .expressivePress(interactionSource, pressedScale = 0.90f)
            .graphicsLayer {
                alpha = if (isPressed) 0.86f else 1f
            }
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentTint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentTint,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun SavingsSubtypePill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val cs = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cornerRadius by animateDpAsState(
        targetValue = when {
            isPressed -> 14.dp
            selected -> 26.dp
            else -> 20.dp
        },
        animationSpec = if (!animationsEnabled) snap() else ExpressiveSpringDp,
        label = "savings_subtype_corner"
    )
    val containerColor by animateColorAsState(
        targetValue = when {
            selected -> accentColor
            isPressed -> cs.surfaceContainerHighest
            else -> cs.surfaceContainerHigh
        },
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 150),
        label = "savings_subtype_bg"
    )
    val onSelectedColor = expressiveContrastTextColor(background = accentColor, preferred = cs.onPrimary)
    val labelColor by animateColorAsState(
        targetValue = if (selected) onSelectedColor else cs.onSurface,
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 150),
        label = "savings_subtype_fg"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        tonalElevation = if (selected) 3.dp else 1.dp,
        modifier = modifier
            .height(48.dp)
            .expressivePress(interactionSource, pressedScale = 0.92f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = labelColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = labelColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Shared 3x4 organic asymmetric numeric keypad used by both the main movement sheet
 * ("Nuevo ingreso/gasto/ahorro") and Metas ("Aportar" / "Retirar").
 * Keeps identical key geometry, MaterialTheme color roles, delete key emphasis,
 * typography sizes, and spring press animation while each caller owns its input rules.
 */
@Composable
internal fun AlcanciaNumericKeypad(
    numberFont: androidx.compose.ui.text.font.FontFamily,
    accentColor: Color,
    animationsEnabled: Boolean = rememberSystemAnimationsEnabled(),
    keyTestTagPrefix: String? = null,
    onKeyPress: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyRows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "DEL")
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        for (row in keyRows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEachIndexed { colIndex, key ->
                    ElasticKeypadKey(
                        keyLabel = key,
                        numberFont = numberFont,
                        accentColor = accentColor,
                        columnIndex = colIndex,
                        animationsEnabled = animationsEnabled,
                        onClick = { onKeyPress(key) },
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (keyTestTagPrefix != null) {
                                    Modifier.testTag("$keyTestTagPrefix$key")
                                } else {
                                    Modifier
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun ElasticKeypadKey(
    keyLabel: String,
    numberFont: androidx.compose.ui.text.font.FontFamily,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    columnIndex: Int = 1,
    animationsEnabled: Boolean = rememberSystemAnimationsEnabled(),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isDot = keyLabel == "."
    val isBackspace = keyLabel == "DEL"

    // Organic asymmetric corner radii resting (24–28.dp major corners, contrasting 16–18.dp minor corners)
    val restTopStart = when (columnIndex) {
        0 -> 28.dp
        2 -> 18.dp
        else -> 26.dp
    }
    val restTopEnd = when (columnIndex) {
        0 -> 18.dp
        2 -> 28.dp
        else -> 18.dp
    }
    val restBottomStart = when (columnIndex) {
        0 -> 18.dp
        2 -> 26.dp
        else -> 18.dp
    }
    val restBottomEnd = when (columnIndex) {
        0 -> 26.dp
        2 -> 18.dp
        else -> 28.dp
    }

    val topStart by animateDpAsState(
        targetValue = if (isPressed) 12.dp else restTopStart,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveSpringDp,
        label = "keypad_ts_$keyLabel"
    )
    val topEnd by animateDpAsState(
        targetValue = if (isPressed) 12.dp else restTopEnd,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveSpringDp,
        label = "keypad_te_$keyLabel"
    )
    val bottomStart by animateDpAsState(
        targetValue = if (isPressed) 12.dp else restBottomStart,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveSpringDp,
        label = "keypad_bs_$keyLabel"
    )
    val bottomEnd by animateDpAsState(
        targetValue = if (isPressed) 12.dp else restBottomEnd,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveSpringDp,
        label = "keypad_be_$keyLabel"
    )

    val restBg = when {
        isBackspace -> cs.secondaryContainer
        isDot -> cs.surfaceContainer
        else -> cs.surfaceContainerHigh
    }
    val keyBg by animateColorAsState(
        targetValue = if (isPressed) accentColor.copy(alpha = 0.24f) else restBg,
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 85),
        label = "keypad_key_bg_$keyLabel"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) accentColor.copy(alpha = 0.55f) else cs.outlineVariant.copy(alpha = 0.24f),
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 85),
        label = "keypad_key_border_$keyLabel"
    )
    val keyShape = RoundedCornerShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomStart = bottomStart,
        bottomEnd = bottomEnd
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = keyShape,
        color = keyBg,
        tonalElevation = if (isPressed) 0.dp else if (isDot) 2.dp else 3.dp,
        shadowElevation = if (isPressed) 0.dp else 1.dp,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(60.dp)
            .expressivePress(interactionSource, pressedScale = 0.88f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            when {
                isBackspace -> {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = if (isPressed) cs.onSurface else cs.onSecondaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
                isDot -> {
                    Text(
                        text = keyLabel,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = numberFont,
                            fontSize = 30.sp
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = activeOrDefaultDotColor(accentColor, isPressed, cs.onSurface)
                    )
                }
                else -> {
                    Text(
                        text = keyLabel,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = numberFont,
                            fontSize = 26.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                }
            }
        }
    }
}

private fun activeOrDefaultDotColor(accentColor: Color, isPressed: Boolean, fallback: Color): Color =
    if (isPressed) fallback else accentColor

/**
 * Month grid with weekdays (L, M, M, J, V, S, D) to select multiple days for custom monthly recurrence
 */
@Composable
fun CustomRepeatMonthGrid(
    selectedDays: Set<Int>,
    onToggleDay: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(14.dp)
    ) {
        val languageCode = LocalConfiguration.current.locales[0].language
        val headers = remember(languageCode) { LocaleDateHelper.weekdayInitialsMondayFirst(languageCode) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            for (h in headers) {
                Text(
                    text = h,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(36.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val days = (1..31).toList()
        val chunks = days.chunked(7)
        for (chunk in chunks) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                for (day in chunk) {
                    val isSelected = selectedDays.contains(day)
                    val dayInteraction = remember { MutableInteractionSource() }
                    val dayBg by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        animationSpec = tween(durationMillis = 120),
                        label = "repeat_day_bg"
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .expressivePress(dayInteraction, pressedScale = 0.86f)
                            .clip(CircleShape)
                            .background(dayBg)
                            .clickable(
                                interactionSource = dayInteraction,
                                indication = null,
                                onClick = { onToggleDay(day) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                for (empty in 0 until (7 - chunk.size)) {
                    Spacer(modifier = Modifier.size(36.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val summaryText = if (selectedDays.isEmpty()) {
            stringResource(R.string.keypad_repeat_hint_empty)
        } else {
            stringResource(R.string.keypad_repeat_hint_days_fmt, selectedDays.sorted().joinToString(", "))
        }
        Text(
            text = summaryText,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Section C & 2: Modal for registering shopping as expense
 * Two equal-sized halves: "Solo lo comprado" and "Toda la lista",
 * with name on top and amount below in small text, without breaking lines.
 * If no products purchased, selects "Toda la lista" automatically.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterShoppingExpenseSheet(
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    categories: List<CategoryEntity>,
    currencySymbol: String,
    listName: String,
    purchasedTotal: Double,
    fullTotal: Double,
    onDismiss: () -> Unit,
    onSave: (amount: Double, category: CategoryEntity?, note: String, dateMillis: Long, repeat: String, timeString: String?) -> Unit
) {
    val alcanciaHaptics = LocalAlcanciaHaptics.current
    val context = LocalContext.current
    val languageCode = LocalConfiguration.current.locales[0].language
    val expenseColor = LocalExpenseColor.current
    val numberFont = LocalNumberFontFamily.current

    val hasPurchased = purchasedTotal > 0.0
    var registerMode by remember {
        mutableStateOf(if (hasPurchased) "PURCHASED" else "ALL")
    }

    var noteText by remember(listName) {
        mutableStateOf(context.getString(R.string.keypad_register_default_note_fmt, listName))
    }
    var selectedDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var selectedTimeString by remember { mutableStateOf<String?>(null) }
    var repeatOption by remember { mutableStateOf("NONE") }

    val amountToRegister = if (registerMode == "PURCHASED") purchasedTotal else fullTotal

    AlcanciaModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 44.dp, height = 5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 36.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.shopping_register_expense),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                AlcanciaIconButton(
                    onClick = {
                        alcanciaHaptics.tick()
                        onDismiss()
                    },
                    gesture = IconGesture.Rotate90,
                    visualSize = 40.dp
                ) { iconModifier ->
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.action_close),
                        modifier = iconModifier
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Selector de dos mitades iguales: nombre arriba y monto abajo en texto pequeño
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Solo lo comprado
                val isPurchasedSelected = registerMode == "PURCHASED"
                val purchasedEnabled = hasPurchased
                val purchasedInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        if (purchasedEnabled) {
                            alcanciaHaptics.tick()
                            registerMode = "PURCHASED"
                        }
                    },
                    enabled = purchasedEnabled,
                    interactionSource = purchasedInteraction,
                    shape = RoundedCornerShape(18.dp),
                    color = if (isPurchasedSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = if (isPurchasedSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                        .expressivePress(purchasedInteraction, pressedScale = 0.90f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.keypad_register_purchased),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isPurchasedSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (purchasedEnabled) {
                                if (isPurchasedSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            } else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$currencySymbol${CurrencyUtils.formatAmount(purchasedTotal, "").trim()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (purchasedEnabled) {
                                if (isPurchasedSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            } else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Toda la lista
                val isAllSelected = registerMode == "ALL"
                val allInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        alcanciaHaptics.tick()
                        registerMode = "ALL"
                    },
                    interactionSource = allInteraction,
                    shape = RoundedCornerShape(18.dp),
                    color = if (isAllSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = if (isAllSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                        .expressivePress(allInteraction, pressedScale = 0.90f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.keypad_register_all),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isAllSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$currencySymbol${CurrencyUtils.formatAmount(fullTotal, "").trim()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isAllSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Display Amount
            Text(
                text = "-$currencySymbol${CurrencyUtils.formatAmount(amountToRegister, "").trim()}",
                style = MaterialTheme.typography.displayLarge.copy(fontFamily = numberFont),
                fontWeight = FontWeight.Bold,
                color = expenseColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))



            // Nota
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text(stringResource(R.string.keypad_note_label)) },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Fecha y hora
            Text(
                text = stringResource(R.string.keypad_date_and_time),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            val todayMillis = remember {
                Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                }.timeInMillis
            }
            val yesterdayMillis = remember {
                Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, -1)
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                }.timeInMillis
            }
            val dayFormat = remember { SimpleDateFormat("yyyyMMdd", Locale.getDefault()) }
            val isToday = dayFormat.format(Date(selectedDateMillis)) == dayFormat.format(Date(todayMillis))
            val isYesterday = dayFormat.format(Date(selectedDateMillis)) == dayFormat.format(Date(yesterdayMillis))
            val isCustomDate = !isToday && !isYesterday

            val shopChipColors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                labelColor = MaterialTheme.colorScheme.onSurface,
                iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimary
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val shopTodayInteraction = remember { MutableInteractionSource() }
                FilterChip(
                    selected = isToday,
                    onClick = {
                        alcanciaHaptics.tick()
                        val currentCal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
                        val todayCal = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, currentCal.get(Calendar.HOUR_OF_DAY))
                            set(Calendar.MINUTE, currentCal.get(Calendar.MINUTE))
                        }
                        selectedDateMillis = todayCal.timeInMillis
                    },
                    interactionSource = shopTodayInteraction,
                    leadingIcon = if (isToday) {
                        {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    } else null,
                    label = {
                        Text(
                            stringResource(R.string.action_today),
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = null,
                    colors = shopChipColors,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .expressivePress(shopTodayInteraction, pressedScale = 0.90f)
                )

                val shopYesterdayInteraction = remember { MutableInteractionSource() }
                FilterChip(
                    selected = isYesterday,
                    onClick = {
                        alcanciaHaptics.tick()
                        val currentCal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
                        val yestCal = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_YEAR, -1)
                            set(Calendar.HOUR_OF_DAY, currentCal.get(Calendar.HOUR_OF_DAY))
                            set(Calendar.MINUTE, currentCal.get(Calendar.MINUTE))
                        }
                        selectedDateMillis = yestCal.timeInMillis
                    },
                    interactionSource = shopYesterdayInteraction,
                    leadingIcon = if (isYesterday) {
                        {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    } else null,
                    label = {
                        Text(
                            stringResource(R.string.action_yesterday),
                            fontWeight = if (isYesterday) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = null,
                    colors = shopChipColors,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .expressivePress(shopYesterdayInteraction, pressedScale = 0.90f)
                )

                val shopPickerPalette = keypadPickerPalette()
                var showShopDatePicker by remember { mutableStateOf(false) }
                var showShopTimePicker by remember { mutableStateOf(false) }
                var shopDateChipBounds by remember { mutableStateOf<Rect?>(null) }
                var shopTimeChipBounds by remember { mutableStateOf<Rect?>(null) }

                val shopOtherDateInteraction = remember { MutableInteractionSource() }
                FilterChip(
                    selected = isCustomDate,
                    onClick = {
                        alcanciaHaptics.tick()
                        showShopDatePicker = true
                    },
                    interactionSource = shopOtherDateInteraction,
                    leadingIcon = {
                        Icon(
                            imageVector = if (isCustomDate) Icons.Default.Check else Icons.Default.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        val labelText = if (isCustomDate) {
                            LocaleDateHelper.formatShortDate(selectedDateMillis, languageCode)
                        } else {
                            stringResource(R.string.keypad_other_date)
                        }
                        Text(
                            labelText,
                            fontWeight = if (isCustomDate) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = null,
                    colors = shopChipColors,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .onGloballyPositioned { shopDateChipBounds = it.boundsInRoot() }
                        .expressivePress(shopOtherDateInteraction, pressedScale = 0.90f)
                )

                // Chip: Hora (opcional) - formato 12h AM/PM
                val shopTimeInteraction = remember { MutableInteractionSource() }
                FilterChip(
                    selected = selectedTimeString != null,
                    onClick = {
                        alcanciaHaptics.tick()
                        showShopTimePicker = true
                    },
                    interactionSource = shopTimeInteraction,
                    leadingIcon = {
                        Icon(
                            imageVector = if (selectedTimeString != null) Icons.Default.Check else Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    trailingIcon = if (selectedTimeString != null) {
                        {
                            val removeShopTimeInteraction = remember { MutableInteractionSource() }
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.keypad_remove_time),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(14.dp)
                                    .iconGesture(removeShopTimeInteraction, IconGesture.Rotate90)
                                    .clickable(
                                        interactionSource = removeShopTimeInteraction,
                                        indication = null
                                    ) {
                                        alcanciaHaptics.tick()
                                        selectedTimeString = null
                                    }
                            )
                        }
                    } else null,
                    label = {
                        Text(
                            text = if (selectedTimeString != null) {
                                TimeFormatUtils.format12HourFromStorage(selectedTimeString!!)
                            } else {
                                stringResource(R.string.keypad_time_optional)
                            },
                            fontWeight = if (selectedTimeString != null) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = null,
                    colors = shopChipColors,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .onGloballyPositioned { shopTimeChipBounds = it.boundsInRoot() }
                        .expressivePress(shopTimeInteraction, pressedScale = 0.90f)
                )

                if (showShopDatePicker) {
                    CustomDatePickerSheet(
                        initialDateMillis = selectedDateMillis,
                        palette = shopPickerPalette,
                        originBounds = shopDateChipBounds,
                        onDismiss = { showShopDatePicker = false },
                        onConfirm = { year, month, dayOfMonth ->
                            val newCal = Calendar.getInstance().apply {
                                timeInMillis = selectedDateMillis
                                set(Calendar.YEAR, year)
                                set(Calendar.MONTH, month)
                                set(Calendar.DAY_OF_MONTH, dayOfMonth)
                            }
                            selectedDateMillis = newCal.timeInMillis
                            showShopDatePicker = false
                        }
                    )
                }

                if (showShopTimePicker) {
                    val cal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
                    val currentHour = if (selectedTimeString != null) {
                        selectedTimeString!!.split(":").firstOrNull()?.toIntOrNull() ?: cal.get(Calendar.HOUR_OF_DAY)
                    } else cal.get(Calendar.HOUR_OF_DAY)
                    val currentMinute = if (selectedTimeString != null) {
                        selectedTimeString!!.split(":").getOrNull(1)?.toIntOrNull() ?: cal.get(Calendar.MINUTE)
                    } else cal.get(Calendar.MINUTE)

                    CustomTimePickerSheet(
                        initialHour24 = currentHour,
                        initialMinute = currentMinute,
                        palette = shopPickerPalette,
                        originBounds = shopTimeChipBounds,
                        onDismiss = { showShopTimePicker = false },
                        onConfirm = { hourOfDay, minute ->
                            selectedTimeString = TimeFormatUtils.format24HourStorage(hourOfDay, minute)
                            val newCal = Calendar.getInstance().apply {
                                timeInMillis = selectedDateMillis
                                set(Calendar.HOUR_OF_DAY, hourOfDay)
                                set(Calendar.MINUTE, minute)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            selectedDateMillis = newCal.timeInMillis
                            showShopTimePicker = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val shopSaveInteraction = remember { MutableInteractionSource() }
            val shopSaveContentColor = expressiveContrastTextColor(
                background = expenseColor,
                preferred = MaterialTheme.colorScheme.onPrimary
            )
            val shopSaveEnabled = amountToRegister > 0.0
            @OptIn(ExperimentalMaterial3ExpressiveApi::class)
            Button(
                onClick = {
                    if (shopSaveEnabled) {
                        alcanciaHaptics.confirm()
                        onSave(amountToRegister, null, noteText, selectedDateMillis, repeatOption, selectedTimeString)
                    }
                },
                enabled = shopSaveEnabled,
                interactionSource = shopSaveInteraction,
                shapes = ButtonDefaults.shapes(
                    shape = RoundedCornerShape(32.dp),
                    pressedShape = RoundedCornerShape(16.dp)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .expressivePress(shopSaveInteraction, pressedScale = 0.92f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = expenseColor,
                    contentColor = shopSaveContentColor,
                    disabledContainerColor = expenseColor.copy(alpha = 0.34f),
                    disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                )
            ) {
                Text(
                    text = stringResource(R.string.shopping_register_expense),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
