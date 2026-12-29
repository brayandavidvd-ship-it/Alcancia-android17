package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.service.GeminiService
import com.example.ui.components.AlcanciaIconButton
import com.example.ui.components.AlcanciaModalBottomSheet
import com.example.ui.components.CurrencyUtils
import com.example.ui.components.ExpressiveCornerShapes
import com.example.ui.components.ExpressiveMotion
import com.example.ui.components.ExpressiveThinkingDots
import com.example.ui.components.IconGesture
import com.example.ui.components.InteractiveEmptyShape
import com.example.ui.components.expressiveContrastTextColor
import com.example.ui.components.expressivePress
import com.example.ui.components.iconGesture
import com.example.ui.components.rememberSystemAnimationsEnabled
import com.example.ui.model.ActionStatus
import com.example.ui.model.ChatActionProposal
import com.example.ui.model.ChatMessage
import com.example.ui.model.MessageSender
import com.example.ui.theme.ColorblindExpenseColor
import com.example.ui.theme.ColorblindIncomeColor
import com.example.ui.viewmodel.AlcanciaViewModel
import com.example.util.LocalAlcanciaHaptics
import com.example.util.LocaleDateHelper
import com.example.util.rememberVoiceDictationLauncher
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.regex.Pattern
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistantChatScreen(
    viewModel: AlcanciaViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)

    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isTyping by viewModel.isChatTyping.collectAsStateWithLifecycle()
    val errorMessage by viewModel.chatErrorMessage.collectAsStateWithLifecycle()
    val errorDetail by viewModel.chatErrorDetail.collectAsStateWithLifecycle()
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val selectedCalendar by viewModel.selectedCalendar.collectAsStateWithLifecycle()
    val activeProvider by viewModel.activeAiProvider.collectAsStateWithLifecycle()
    val openAiModel by viewModel.openAiModel.collectAsStateWithLifecycle()
    val openRouterModel by viewModel.openRouterModel.collectAsStateWithLifecycle()
    val activeGoalContext by viewModel.activeGoalChatContext.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val appLanguage = LocalConfiguration.current.locales[0].language
    val alcanciaHaptics = LocalAlcanciaHaptics.current
    val isTurnActive = isTyping || messages.any { it.isStreaming }

    val palette = resolveInicioPalette(settings)

    val activeMonthChipLabel = remember(selectedCalendar, appLanguage) {
        LocaleDateHelper.formatShortMonthYear(selectedCalendar, appLanguage)
    }

    var inputValue by remember { mutableStateOf(TextFieldValue("")) }
    var isVoiceListening by remember { mutableStateOf(false) }
    val inputFocusRequester = remember { FocusRequester() }
    val pendingVoiceTranscript by viewModel.pendingVoiceTranscript.collectAsStateWithLifecycle()
    val shouldFocusVoiceInputOnOpen by viewModel.shouldFocusVoiceInputOnOpen.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    val launchVoiceInput = rememberVoiceDictationLauncher(
        prompt = stringResource(R.string.chat_voice_prompt),
        onResult = { transcript ->
            val current = inputValue.text
            val updated = if (current.isBlank()) transcript else "${current.trimEnd()} $transcript"
            inputValue = TextFieldValue(
                text = updated,
                selection = TextRange(updated.length)
            )
            alcanciaHaptics.confirm()
            try {
                inputFocusRequester.requestFocus()
            } catch (_: Exception) {}
        },
        onUnavailable = {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.chat_voice_unavailable))
            }
            try {
                inputFocusRequester.requestFocus()
            } catch (_: Exception) {}
        },
        onFinished = {
            if (isVoiceListening) {
                isVoiceListening = false
                alcanciaHaptics.tick()
            }
        }
    )

    LaunchedEffect(pendingVoiceTranscript, shouldFocusVoiceInputOnOpen) {
        if (pendingVoiceTranscript != null || shouldFocusVoiceInputOnOpen) {
            val transcript = viewModel.consumePendingVoiceTranscript()
            if (!transcript.isNullOrBlank()) {
                inputValue = TextFieldValue(
                    text = transcript,
                    selection = TextRange(transcript.length)
                )
            }
            try {
                inputFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    val revealedMessageIds = remember { mutableStateListOf<String>() }
    val enteredMessageIds = remember { mutableStateListOf<String>() }
    val screenOpenedAt = remember { System.currentTimeMillis() }
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val isSpanish = LocalConfiguration.current.locales[0].language.startsWith("es", ignoreCase = true)

    val lastStreamingTextLen = messages.lastOrNull()?.text?.length ?: 0
    LaunchedEffect(messages.size, isTyping) {
        if (messages.isNotEmpty() || isTyping) {
            val target = (messages.size - 1 + if (isTyping && messages.none { it.isStreaming }) 1 else 0).coerceAtLeast(0)
            listState.animateScrollToItem(target)
        }
    }
    LaunchedEffect(lastStreamingTextLen) {
        if (messages.lastOrNull()?.isStreaming == true && lastStreamingTextLen > 0) {
            val target = (messages.size - 1).coerceAtLeast(0)
            listState.scrollToItem(target)
        }
    }

    val canScrollForward by remember {
        derivedStateOf { listState.canScrollForward }
    }

    // Continuous one-shot coroutine rotation/pulse ONLY while an AI turn is actively running (zero infiniteTransition)
    var activeSparkleStep by remember { mutableIntStateOf(0) }
    LaunchedEffect(isTurnActive, animationsEnabled) {
        if (isTurnActive && animationsEnabled) {
            while (true) {
                delay(280L)
                activeSparkleStep = (activeSparkleStep + 1) % 4
            }
        } else {
            activeSparkleStep = 0
        }
    }
    val headerSparkleScale by animateFloatAsState(
        targetValue = if (animationsEnabled && isTurnActive && activeSparkleStep % 2 == 1) 1.22f else 1f,
        animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "ai_turn_sparkle_scale"
    )
    val headerSparkleRotation by animateFloatAsState(
        targetValue = if (animationsEnabled && isTurnActive) activeSparkleStep * 18f else 0f,
        animationSpec = if (!animationsEnabled) snap() else tween(durationMillis = 260),
        label = "ai_turn_sparkle_rot"
    )

    fun copyToClipboard(text: String) {
        if (text.isNotBlank()) {
            clipboardManager.setText(AnnotatedString(text))
            viewModel.vibrateDevice("LOW")
            coroutineScope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.chat_copied))
            }
        }
    }

    val uriHandler = LocalUriHandler.current
    var showModelBottomSheet by remember { mutableStateOf(false) }

    val currentModelLabel = when (activeProvider) {
        com.example.data.security.AiProvider.GEMINI -> {
            if (settings.cloudAiModel == GeminiService.FLASH_MODEL) "3.5 Flash" else "3.5 Flash-Lite"
        }
        com.example.data.security.AiProvider.OPENAI_COMPATIBLE -> openAiModel.substringAfterLast("/").take(14)
        com.example.data.security.AiProvider.OPENROUTER -> openRouterModel.substringAfterLast("/").take(14)
    }

    val isEmptyState = messages.isEmpty() && !isTyping && errorMessage == null

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        // BLOQUE A: Encabezado expresivo en dos filas limpias (sin recorte de título)
        @OptIn(ExperimentalLayoutApi::class)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Fila 1: Botón atrás | Título completo ✦ Alcancía IA | Recargar/Nuevo chat
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AlcanciaIconButton(
                    onClick = onDismiss,
                    gesture = IconGesture.NudgeLeft,
                    visualSize = 40.dp,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.testTag("chat_back_button")
                ) { iconModifier ->
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = iconModifier.size(20.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = palette.brand,
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer {
                                scaleX = headerSparkleScale
                                scaleY = headerSparkleScale
                                rotationZ = headerSparkleRotation
                            }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSpanish) "Alcancía IA" else "Alcancía AI",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.t1,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AlcanciaIconButton(
                    onClick = { viewModel.resetChatConversation() },
                    gesture = IconGesture.Spin360,
                    visualSize = 40.dp,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.testTag("chat_new_chat_button")
                ) { iconModifier ->
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.chat_new_chat_desc),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = iconModifier.size(20.dp)
                    )
                }
            }

            // Fila 2: Píldoras compactas holgadas (Modelo y Mes activo)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val modelChipInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        alcanciaHaptics.tick()
                        showModelBottomSheet = true
                    },
                    interactionSource = modelChipInteraction,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .expressivePress(modelChipInteraction, pressedScale = 0.94f)
                        .testTag("model_toggle_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = palette.brand,
                            modifier = Modifier
                                .size(15.dp)
                                .graphicsLayer {
                                    scaleX = headerSparkleScale
                                    scaleY = headerSparkleScale
                                    rotationZ = headerSparkleRotation
                                }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSpanish) "Modelo: $currentModelLabel" else "Model: $currentModelLabel",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.t1,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.chat_select_model_desc),
                            tint = palette.t2,
                            modifier = Modifier
                                .size(16.dp)
                                .iconGesture(modelChipInteraction, IconGesture.NudgeDown)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chat_context_month_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = palette.t2,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = activeMonthChipLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.t2,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                activeGoalContext?.let { goalCtx ->
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chat_context_goal_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.goals_ai_context_chip_fmt, goalCtx.goalName),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Zona central (Estado vacío o Conversación + fade inferior de 28dp)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (isEmptyState) {
                EmptyChatGreeting(
                    palette = palette,
                    activeGoalName = activeGoalContext?.goalName,
                    isVoiceListening = isVoiceListening,
                    animationsEnabled = animationsEnabled,
                    onSuggestionClick = { suggestion ->
                        viewModel.sendChatMessage(suggestion)
                    }
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 72.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(
                        items = messages,
                        key = { it.id }
                    ) { msg ->
                        val isLastAssistant = msg == messages.lastOrNull { it.sender == MessageSender.ASSISTANT }
                        val shouldAnimateTypewriter = isLastAssistant &&
                            !msg.isStreaming &&
                            msg.id !in revealedMessageIds &&
                            animationsEnabled &&
                            msg.sender == MessageSender.ASSISTANT
                        val shouldAnimateEntrance = msg.timestamp >= screenOpenedAt &&
                            msg.id !in enteredMessageIds &&
                            animationsEnabled

                        LaunchedEffect(msg.id, msg.isStreaming) {
                            if (msg.isStreaming && msg.id !in revealedMessageIds) {
                                revealedMessageIds.add(msg.id)
                            }
                        }

                        ChatMessageItem(
                            message = msg,
                            currencySymbol = settings.currencySymbol,
                            palette = palette,
                            activeSparkleScale = headerSparkleScale,
                            activeSparkleRotation = headerSparkleRotation,
                            animateEntrance = shouldAnimateEntrance,
                            onEntranceCompleted = {
                                if (msg.id !in enteredMessageIds) {
                                    enteredMessageIds.add(msg.id)
                                }
                            },
                            animateTypewriter = shouldAnimateTypewriter,
                            onTypewriterCompleted = {
                                if (msg.id !in revealedMessageIds) {
                                    revealedMessageIds.add(msg.id)
                                }
                            },
                            onCopyText = { copyToClipboard(it) },
                            onRegenerate = { viewModel.regenerateLastResponse() },
                            onConfirmProposal = {
                                alcanciaHaptics.confirm()
                                viewModel.confirmActionProposal(it)
                            },
                            onCancelProposal = {
                                alcanciaHaptics.longPress()
                                viewModel.cancelActionProposal(it)
                            },
                            onUndoProposal = { proposal ->
                                alcanciaHaptics.longPress()
                                viewModel.undoActionProposal(proposal) { reverted ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            context.getString(
                                                if (reverted) R.string.chat_undo_ok
                                                else R.string.chat_undo_fail
                                            )
                                        )
                                    }
                                }
                            }
                        )
                    }

                    if (isTyping && messages.none { it.isStreaming }) {
                        item(key = "thinking_indicator") {
                            PulsingThinkingIndicator(
                                palette = palette,
                                animationsEnabled = animationsEnabled,
                                isSpanish = isSpanish
                            )
                        }
                    }

                    if (errorMessage != null) {
                        item(key = "error_message_card") {
                            ChatErrorBlock(
                                errorMessage = errorMessage ?: "",
                                errorDetail = errorDetail,
                                palette = palette,
                                offlineFallbackHint = if (activeGoalContext != null) {
                                    stringResource(R.string.goals_ai_offline_hint)
                                } else null,
                                onRetry = { viewModel.retryLastTurn() },
                                onNewChat = { viewModel.resetChatConversation() }
                            )
                        }
                    }
                }
            }

            // BLOQUE E1: Difuminado inferior de 28dp sobre el scroll hacia la zona inferior sólida
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                palette.bg.copy(alpha = 0f),
                                palette.bg
                            )
                        )
                    )
            )

            // Botón flotante para bajar al final cuando hay historial por debajo
            if (!isEmptyState && canScrollForward) {
                AlcanciaIconButton(
                    onClick = {
                        coroutineScope.launch {
                            val target = (messages.size - 1 + if (isTyping) 1 else 0).coerceAtLeast(0)
                            listState.animateScrollToItem(target)
                        }
                    },
                    gesture = IconGesture.NudgeDown,
                    visualSize = 40.dp,
                    containerColor = palette.s3,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                ) { iconModifier ->
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.chat_scroll_bottom_desc),
                        tint = palette.t1,
                        modifier = iconModifier.size(22.dp)
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            )
        }

        // BLOQUE E2-E4: Zona inferior sólida con navigationBarsPadding().imePadding() UNA sola vez
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.bg)
                .navigationBarsPadding()
                .imePadding()
                .padding(top = 4.dp, bottom = 12.dp)
        ) {
            if (!isEmptyState) {
                Text(
                    text = stringResource(R.string.chat_hint_example),
                    fontSize = 12.sp,
                    color = palette.t2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                val tplExpenseLabel = stringResource(R.string.chat_tpl_expense_label)
                val tplExpensePrefix = stringResource(R.string.chat_tpl_expense_prefix)
                val tplIncomeLabel = stringResource(R.string.chat_tpl_income_label)
                val tplIncomePrefix = stringResource(R.string.chat_tpl_income_prefix)
                val tplGoalLabel = stringResource(R.string.chat_tpl_goal_label)
                val tplGoalPrefix = stringResource(R.string.chat_tpl_goal_prefix)
                val tplShoppingLabel = stringResource(R.string.chat_tpl_shopping_label)
                val tplShoppingPrefix = stringResource(R.string.chat_tpl_shopping_prefix)

                val quickTemplates = remember(
                    tplExpenseLabel, tplExpensePrefix,
                    tplIncomeLabel, tplIncomePrefix,
                    tplGoalLabel, tplGoalPrefix,
                    tplShoppingLabel, tplShoppingPrefix
                ) {
                    listOf(
                        tplExpenseLabel to tplExpensePrefix,
                        tplIncomeLabel to tplIncomePrefix,
                        tplGoalLabel to tplGoalPrefix,
                        tplShoppingLabel to tplShoppingPrefix
                    )
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickTemplates) { (label, template) ->
                        Surface(
                            onClick = {
                                inputValue = TextFieldValue(
                                    text = template,
                                    selection = TextRange(template.length)
                                )
                            },
                            shape = CircleShape,
                            color = palette.s2,
                            modifier = Modifier.height(36.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.t1,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            val voiceBorderWidth by animateDpAsState(
                targetValue = if (isVoiceListening) 2.dp else 0.5.dp,
                animationSpec = if (!animationsEnabled) snap() else spring(stiffness = Spring.StiffnessMediumLow),
                label = "voice_border_width"
            )
            val composerBorderColor by animateColorAsState(
                targetValue = if (isVoiceListening) {
                    palette.brand.copy(alpha = 0.72f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.16f)
                },
                animationSpec = if (!animationsEnabled) snap() else tween(200),
                label = "composer_border_color"
            )

            AnimatedVisibility(
                visible = isVoiceListening,
                enter = if (!animationsEnabled) fadeIn(snap()) else fadeIn(tween(180)),
                exit = if (!animationsEnabled) fadeOut(snap()) else fadeOut(tween(180))
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(palette.brand)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.chat_listening_voice),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.brand
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 3.dp,
                shadowElevation = 2.dp,
                border = BorderStroke(
                    width = voiceBorderWidth,
                    color = composerBorderColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .heightIn(min = 60.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = palette.brand,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (inputValue.text.isEmpty()) {
                            Text(
                                text = stringResource(R.string.chat_input_placeholder),
                                fontSize = 14.sp,
                                color = palette.t2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = inputValue,
                            onValueChange = { inputValue = it },
                            textStyle = TextStyle(
                                fontSize = 15.sp,
                                color = palette.t1,
                                lineHeight = 21.sp
                            ),
                            cursorBrush = SolidColor(palette.brand),
                            maxLines = 4,
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    val trimmed = inputValue.text.trim()
                                    if (trimmed.isNotEmpty() && !isTyping) {
                                        inputValue = TextFieldValue("")
                                        viewModel.sendChatMessage(trimmed)
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(inputFocusRequester)
                                .testTag("chat_input_field")
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    AiVoiceMicButton(
                        palette = palette,
                        enabled = !isTyping,
                        onClick = {
                            isVoiceListening = true
                            alcanciaHaptics.press()
                            launchVoiceInput()
                        },
                        modifier = Modifier.testTag("chat_mic_button")
                    )

                    Spacer(modifier = Modifier.width(2.dp))

                    val sendButtonFg = expressiveContrastTextColor(
                        background = if (isTyping) palette.gasto else palette.brand,
                        preferred = palette.onBrand
                    )
                    if (isTyping) {
                        val stopInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                alcanciaHaptics.press()
                                viewModel.stopGeneration()
                            },
                            interactionSource = stopInteraction,
                            shape = CircleShape,
                            color = palette.gasto,
                            modifier = Modifier
                                .size(48.dp)
                                .expressivePress(stopInteraction, pressedScale = 0.88f)
                                .testTag("chat_stop_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = stringResource(R.string.chat_stop_desc),
                                    tint = sendButtonFg,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else {
                        val sendInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                val trimmed = inputValue.text.trim()
                                if (trimmed.isNotEmpty()) {
                                    alcanciaHaptics.press()
                                    inputValue = TextFieldValue("")
                                    viewModel.sendChatMessage(trimmed)
                                }
                            },
                            interactionSource = sendInteraction,
                            shape = ExpressiveCornerShapes.AsymmetricBadge,
                            color = palette.brand,
                            modifier = Modifier
                                .size(48.dp)
                                .expressivePress(sendInteraction, pressedScale = 0.88f)
                                .testTag("chat_send_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.ArrowUpward,
                                    contentDescription = stringResource(R.string.chat_send_desc),
                                    tint = sendButtonFg,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .iconGesture(sendInteraction, IconGesture.NudgeUp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // BLOQUE B: Hoja "Modelo del Asistente"
    if (showModelBottomSheet) {
        AlcanciaModalBottomSheet(
            onDismissRequest = { showModelBottomSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = palette.s1,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 8.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(palette.s3)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = stringResource(R.string.chat_model_sheet_title),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.t1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.chat_model_sheet_desc),
                    fontSize = 12.sp,
                    color = palette.t2,
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                val isLiteActive = settings.cloudAiModel != GeminiService.FLASH_MODEL
                ModelOptionItem(
                    title = "3.5 Flash-Lite",
                    description = stringResource(R.string.chat_model_lite_desc),
                    isActive = isLiteActive,
                    badge = stringResource(R.string.iface_default_badge),
                    palette = palette,
                    onClick = {
                        alcanciaHaptics.tick()
                        showModelBottomSheet = false
                        viewModel.selectCloudAiModel(GeminiService.DEFAULT_MODEL)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(context.getString(R.string.chat_model_switched_lite))
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                val isFlashActive = settings.cloudAiModel == GeminiService.FLASH_MODEL
                ModelOptionItem(
                    title = "3.5 Flash",
                    description = stringResource(R.string.chat_model_flash_desc),
                    isActive = isFlashActive,
                    badge = null,
                    palette = palette,
                    onClick = {
                        alcanciaHaptics.tick()
                        showModelBottomSheet = false
                        viewModel.selectCloudAiModel(GeminiService.FLASH_MODEL)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(context.getString(R.string.chat_model_switched_flash))
                        }
                    }
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            try {
                                uriHandler.openUri("https://aistudio.google.com")
                            } catch (_: Exception) {}
                        }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        tint = palette.t2,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.chat_model_usage_note),
                        fontSize = 12.sp,
                        color = palette.t2,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

private data class AssistantSuggestionItem(
    val label: String,
    val prompt: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
private fun OrganicEmblemBadge(
    palette: InicioPalette.Colors,
    isVoiceListening: Boolean = false,
    animationsEnabled: Boolean = rememberSystemAnimationsEnabled(),
    modifier: Modifier = Modifier
) {
    val entranceScale = remember { Animatable(if (animationsEnabled) 0.84f else 1f) }
    val entranceRotation = remember { Animatable(if (animationsEnabled) -8f else 0f) }

    LaunchedEffect(animationsEnabled) {
        if (!animationsEnabled) {
            entranceScale.snapTo(1f)
            entranceRotation.snapTo(0f)
            return@LaunchedEffect
        }
        launch {
            entranceScale.animateTo(
                targetValue = 1f,
                animationSpec = ExpressiveMotion.SpatialBouncy
            )
        }
        launch {
            entranceRotation.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    val voiceScale by animateFloatAsState(
        targetValue = if (animationsEnabled && isVoiceListening) 1.08f else 1f,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveMotion.SpatialBouncy,
        label = "emblem_voice_scale"
    )
    val voiceRotation by animateFloatAsState(
        targetValue = if (animationsEnabled && isVoiceListening) 6f else 0f,
        animationSpec = if (!animationsEnabled) snap() else ExpressiveMotion.SpatialDefault,
        label = "emblem_voice_rot"
    )
    val emblemContentColor = expressiveContrastTextColor(
        background = palette.brand,
        preferred = palette.onBrand
    )

    // Plate 6 asymmetric emblem badge — NO coin slot
    Box(
        modifier = modifier
            .size(104.dp)
            .graphicsLayer {
                scaleX = entranceScale.value * voiceScale
                scaleY = entranceScale.value * voiceScale
                rotationZ = entranceRotation.value + voiceRotation
            }
            .clip(ExpressiveCornerShapes.AsymmetricLargeEmblem)
            .background(palette.brand),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = emblemContentColor,
            modifier = Modifier.size(44.dp)
        )
    }
}

@Composable
private fun SuggestionGridCard(
    item: AssistantSuggestionItem,
    palette: InicioPalette.Colors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val alcanciaHaptics = LocalAlcanciaHaptics.current
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = {
            alcanciaHaptics.press()
            onClick()
        },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp,
        modifier = modifier
            .heightIn(min = 104.dp)
            .expressivePress(interactionSource, pressedScale = 0.94f)
            .testTag("suggestion_chip_${item.prompt.replace(" ", "_")}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(ExpressiveCornerShapes.AsymmetricBadge)
                    .background(item.tint.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = item.label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.t1,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyChatGreeting(
    palette: InicioPalette.Colors,
    activeGoalName: String? = null,
    isVoiceListening: Boolean = false,
    animationsEnabled: Boolean = rememberSystemAnimationsEnabled(),
    onSuggestionClick: (String) -> Unit
) {
    val sugSummaryLabel = stringResource(R.string.chat_sug_summary_label)
    val sugSummaryPrompt = stringResource(R.string.chat_sug_summary_prompt)
    val sugExpenseLabel = stringResource(R.string.chat_sug_expense_label)
    val sugExpensePrompt = stringResource(R.string.chat_sug_expense_prompt)
    val sugGoalLabel = stringResource(R.string.chat_sug_goal_label)
    val sugGoalPrompt = stringResource(R.string.chat_sug_goal_prompt)
    val sugTipsLabel = stringResource(R.string.chat_sug_tips_label)
    val sugTipsPrompt = stringResource(R.string.chat_sug_tips_prompt)

    val goalDepositLabel = stringResource(R.string.chat_goal_sug_deposit_label)
    val goalDepositPrompt = stringResource(R.string.chat_goal_sug_deposit_prompt)
    val goalWithdrawLabel = stringResource(R.string.chat_goal_sug_withdraw_label)
    val goalWithdrawPrompt = stringResource(R.string.chat_goal_sug_withdraw_prompt)
    val goalWhenLabel = stringResource(R.string.chat_goal_sug_when_label)
    val goalWhenPrompt = stringResource(R.string.chat_goal_sug_when_prompt)
    val goalWeeklyLabel = stringResource(R.string.chat_goal_sug_weekly_label)
    val goalWeeklyPrompt = stringResource(R.string.chat_goal_sug_weekly_prompt)

    val suggestions = remember(
        palette,
        activeGoalName,
        sugSummaryLabel, sugSummaryPrompt,
        sugExpenseLabel, sugExpensePrompt,
        sugGoalLabel, sugGoalPrompt,
        sugTipsLabel, sugTipsPrompt,
        goalDepositLabel, goalDepositPrompt,
        goalWithdrawLabel, goalWithdrawPrompt,
        goalWhenLabel, goalWhenPrompt,
        goalWeeklyLabel, goalWeeklyPrompt
    ) {
        if (activeGoalName != null) {
            listOf(
                AssistantSuggestionItem(
                    label = goalDepositLabel,
                    prompt = goalDepositPrompt,
                    icon = Icons.Default.ArrowUpward,
                    tint = palette.ingreso
                ),
                AssistantSuggestionItem(
                    label = goalWithdrawLabel,
                    prompt = goalWithdrawPrompt,
                    icon = Icons.Default.ArrowDownward,
                    tint = palette.gasto
                ),
                AssistantSuggestionItem(
                    label = goalWhenLabel,
                    prompt = goalWhenPrompt,
                    icon = Icons.Default.CalendarMonth,
                    tint = palette.accent
                ),
                AssistantSuggestionItem(
                    label = goalWeeklyLabel,
                    prompt = goalWeeklyPrompt,
                    icon = Icons.Default.Savings,
                    tint = palette.ahorro
                )
            )
        } else {
            listOf(
                AssistantSuggestionItem(
                    label = sugSummaryLabel,
                    prompt = sugSummaryPrompt,
                    icon = Icons.Default.Insights,
                    tint = palette.accent
                ),
                AssistantSuggestionItem(
                    label = sugExpenseLabel,
                    prompt = sugExpensePrompt,
                    icon = Icons.Default.ArrowDownward,
                    tint = palette.gasto
                ),
                AssistantSuggestionItem(
                    label = sugGoalLabel,
                    prompt = sugGoalPrompt,
                    icon = Icons.Default.Savings,
                    tint = palette.ahorro
                ),
                AssistantSuggestionItem(
                    label = sugTipsLabel,
                    prompt = sugTipsPrompt,
                    icon = Icons.Default.Lightbulb,
                    tint = palette.ingreso
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OrganicEmblemBadge(
            palette = palette,
            isVoiceListening = isVoiceListening,
            animationsEnabled = animationsEnabled
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = if (activeGoalName != null) {
                stringResource(R.string.chat_goal_empty_greeting_fmt, activeGoalName)
            } else {
                stringResource(R.string.chat_empty_greeting)
            },
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = palette.t1,
            textAlign = TextAlign.Center,
            lineHeight = 32.sp
        )

        Spacer(modifier = Modifier.height(26.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SuggestionGridCard(
                    item = suggestions[0],
                    palette = palette,
                    onClick = { onSuggestionClick(suggestions[0].prompt) },
                    modifier = Modifier.weight(1f)
                )
                SuggestionGridCard(
                    item = suggestions[1],
                    palette = palette,
                    onClick = { onSuggestionClick(suggestions[1].prompt) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SuggestionGridCard(
                    item = suggestions[2],
                    palette = palette,
                    onClick = { onSuggestionClick(suggestions[2].prompt) },
                    modifier = Modifier.weight(1f)
                )
                SuggestionGridCard(
                    item = suggestions[3],
                    palette = palette,
                    onClick = { onSuggestionClick(suggestions[3].prompt) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ChatMessageItem(
    message: ChatMessage,
    currencySymbol: String,
    palette: InicioPalette.Colors,
    activeSparkleScale: Float,
    activeSparkleRotation: Float,
    animateEntrance: Boolean,
    onEntranceCompleted: () -> Unit,
    animateTypewriter: Boolean,
    onTypewriterCompleted: () -> Unit,
    onCopyText: (String) -> Unit,
    onRegenerate: () -> Unit,
    onConfirmProposal: (ChatActionProposal) -> Unit,
    onCancelProposal: (ChatActionProposal) -> Unit,
    onUndoProposal: (ChatActionProposal) -> Unit
) {
    val isUser = message.sender == MessageSender.USER
    val density = LocalDensity.current
    val initialOffsetPx = remember(isUser, density) {
        with(density) { (if (isUser) 24.dp else (-24).dp).toPx() }
    }
    val offsetX = remember(message.id) { Animatable(if (animateEntrance) initialOffsetPx else 0f) }
    val alpha = remember(message.id) { Animatable(if (animateEntrance) 0f else 1f) }

    LaunchedEffect(message.id, animateEntrance) {
        if (animateEntrance) {
            coroutineScope {
                launch {
                    offsetX.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = 0.78f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
                launch {
                    alpha.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 200)
                    )
                }
            }
            onEntranceCompleted()
        } else {
            offsetX.snapTo(0f)
            alpha.snapTo(1f)
        }
    }

    val entranceModifier = Modifier.graphicsLayer {
        translationX = offsetX.value
        this.alpha = alpha.value
    }

    if (isUser) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().then(entranceModifier)) {
            val bubbleMaxWidth = maxWidth * 0.80f
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                val userBubbleFg = expressiveContrastTextColor(
                    background = palette.brand,
                    preferred = palette.onBrand
                )
                Surface(
                    shape = RoundedCornerShape(
                        topStart = 24.dp,
                        topEnd = 24.dp,
                        bottomStart = 24.dp,
                        bottomEnd = 8.dp
                    ),
                    color = palette.brand,
                    modifier = Modifier
                        .widthIn(max = bubbleMaxWidth)
                        .pointerInput(message.text) {
                            detectTapGestures(
                                onLongPress = { onCopyText(message.text) }
                            )
                        }
                        .testTag("user_chat_bubble")
                ) {
                    Text(
                        text = message.text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = userBubbleFg,
                        lineHeight = 21.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(entranceModifier)
                .testTag("assistant_chat_message")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 5.dp, start = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer {
                            if (message.isStreaming) {
                                scaleX = activeSparkleScale
                                scaleY = activeSparkleScale
                                rotationZ = activeSparkleRotation
                            }
                        }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.t2
                )
            }

            if (message.text.isNotBlank()) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val bubbleMaxWidth = maxWidth * 0.88f
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 8.dp,
                            topEnd = 24.dp,
                            bottomStart = 24.dp,
                            bottomEnd = 24.dp
                        ),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .widthIn(max = bubbleMaxWidth)
                            .testTag("assistant_chat_bubble")
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                            if (message.isStreaming) {
                                LiveStreamingMarkdownText(
                                    streamingText = message.text,
                                    color = palette.t1,
                                    onLongPress = { onCopyText(message.text) }
                                )
                            } else if (animateTypewriter) {
                                TypewriterMarkdownText(
                                    fullText = message.text,
                                    color = palette.t1,
                                    onComplete = onTypewriterCompleted,
                                    onLongPress = { onCopyText(message.text) }
                                )
                            } else {
                                MarkdownText(
                                    markdown = message.text,
                                    color = palette.t1,
                                    modifier = Modifier.pointerInput(message.text) {
                                        detectTapGestures(
                                            onLongPress = { onCopyText(message.text) }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlcanciaIconButton(
                        onClick = { onCopyText(message.text) },
                        visualSize = 40.dp
                    ) { iconModifier ->
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = stringResource(R.string.chat_copy_msg_desc),
                            tint = palette.t2,
                            modifier = iconModifier.size(16.dp)
                        )
                    }

                    AlcanciaIconButton(
                        onClick = onRegenerate,
                        gesture = IconGesture.Spin360,
                        visualSize = 40.dp
                    ) { iconModifier ->
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.chat_regen_desc),
                            tint = palette.t2,
                            modifier = iconModifier.size(16.dp)
                        )
                    }
                }
            }

            if (message.actionProposal != null) {
                Spacer(modifier = Modifier.height(6.dp))
                ActionProposalCard(
                    proposal = message.actionProposal,
                    currencySymbol = currencySymbol,
                    palette = palette,
                    onConfirm = { onConfirmProposal(message.actionProposal) },
                    onCancel = { onCancelProposal(message.actionProposal) },
                    onUndo = { onUndoProposal(message.actionProposal) }
                )
            }
        }
    }
}

/** Renders live SSE-streamed chunks progressively with fade-in without resetting prior blocks. */
@Composable
private fun LiveStreamingMarkdownText(
    streamingText: String,
    color: Color,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paragraphs = remember(streamingText) {
        streamingText.split("\n").filter { it.isNotBlank() }.ifEmpty { listOf(streamingText) }
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures(onLongPress = { onLongPress() })
        }
    ) {
        paragraphs.forEachIndexed { idx, block ->
            val blockAlpha = remember(idx) { Animatable(0f) }
            LaunchedEffect(idx) {
                blockAlpha.animateTo(1f, animationSpec = tween(durationMillis = 180))
            }
            MarkdownText(
                markdown = block,
                color = color,
                modifier = Modifier.graphicsLayer { alpha = blockAlpha.value }
            )
        }
    }
}

@Composable
private fun TypewriterMarkdownText(
    fullText: String,
    color: Color,
    onComplete: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chunks = remember(fullText) {
        val rawParagraphs = fullText.split("\n")
        val result = mutableListOf<String>()
        for (para in rawParagraphs) {
            if (para.isBlank()) continue
            if (para.length <= 120) {
                result.add(para)
            } else {
                var remaining = para.trim()
                while (remaining.length > 120) {
                    val splitIdx = remaining.lastIndexOf(' ', 110).takeIf { it > 40 } ?: 110
                    result.add(remaining.substring(0, splitIdx).trim())
                    remaining = remaining.substring(splitIdx).trim()
                }
                if (remaining.isNotEmpty()) result.add(remaining)
            }
        }
        if (result.isEmpty()) listOf(fullText) else result
    }

    var visibleCount by remember(fullText) { mutableIntStateOf(0) }

    LaunchedEffect(fullText, chunks.size) {
        if (visibleCount >= chunks.size) return@LaunchedEffect
        for (i in 1..chunks.size) {
            visibleCount = i
            delay(65L)
        }
        onComplete()
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.pointerInput(fullText) {
            detectTapGestures(
                onTap = {
                    visibleCount = chunks.size
                    onComplete()
                },
                onLongPress = { onLongPress() }
            )
        }
    ) {
        chunks.forEachIndexed { idx, chunk ->
            AnimatedVisibility(
                visible = idx < visibleCount,
                enter = fadeIn(animationSpec = tween(durationMillis = 220))
            ) {
                MarkdownText(
                    markdown = chunk,
                    color = color
                )
            }
        }
    }
}

private fun formatProposalCardDate(
    rawDate: String?,
    context: android.content.Context,
    languageCode: String
): String {
    val todayCal = Calendar.getInstance()
    val todayY = todayCal.get(Calendar.YEAR)
    val todayM = todayCal.get(Calendar.MONTH)
    val todayD = todayCal.get(Calendar.DAY_OF_MONTH)
    val activeLocale = LocaleDateHelper.localeFor(languageCode)

    fun shortMonthDay(monthIndex: Int, day: Int): String {
        val mShort = LocaleDateHelper.formatMonthShort(monthIndex, languageCode)
        return if (languageCode == "en") "$mShort $day" else "$day ${mShort.lowercase(activeLocale)}"
    }

    if (rawDate.isNullOrBlank() || rawDate.equals("hoy", ignoreCase = true) || rawDate.equals("today", ignoreCase = true)) {
        return context.getString(R.string.chat_date_today_short_fmt, shortMonthDay(todayM, todayD))
    }

    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = parser.parse(rawDate)
        if (parsed != null) {
            val cal = Calendar.getInstance().apply { time = parsed }
            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH)
            val d = cal.get(Calendar.DAY_OF_MONTH)
            val shortStr = shortMonthDay(m, d)
            if (y == todayY && m == todayM && d == todayD) {
                context.getString(R.string.chat_date_today_short_fmt, shortStr)
            } else {
                shortStr
            }
        } else {
            rawDate
        }
    } catch (_: Exception) {
        rawDate
    }
}

@Composable
private fun ActionProposalCard(
    proposal: ChatActionProposal,
    currencySymbol: String,
    palette: InicioPalette.Colors,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onUndo: () -> Unit
) {
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val isSpanish = LocalConfiguration.current.locales[0].language.startsWith("es", ignoreCase = true)
    val isDestructive = proposal.isDestructive
    val isPending = proposal.status == ActionStatus.PENDING
    val isExecuting = proposal.status == ActionStatus.EXECUTING
    val isConfirmed = proposal.status == ActionStatus.CONFIRMED
    val isCancelled = proposal.status == ActionStatus.CANCELLED
    val isUndone = proposal.status == ActionStatus.UNDONE

    val expandProgress = remember(proposal.id) { Animatable(if (animationsEnabled) 0.88f else 1f) }
    LaunchedEffect(proposal.id, animationsEnabled) {
        if (!animationsEnabled) {
            expandProgress.snapTo(1f)
        } else {
            expandProgress.animateTo(1f, animationSpec = ExpressiveMotion.SpatialBouncy)
        }
    }

    val tipoArg = proposal.arguments["tipo"]?.toString()?.uppercase()
    val isGoalTool = proposal.toolName in listOf(
        "crear_meta", "editar_meta", "aportar_a_meta", "retirar_de_meta"
    )
    val isShoppingTool = proposal.toolName in listOf(
        "crear_lista_compras", "agregar_producto_compra", "editar_producto_compra"
    )

    val (iconVector, iconTint) = when {
        isDestructive -> Icons.Default.Delete to palette.gasto
        proposal.toolName == "agregar_movimiento" || proposal.toolName == "editar_movimiento" -> {
            when (tipoArg) {
                "INCOME" -> Icons.Default.ArrowUpward to palette.ingreso
                "SAVING_DEPOSIT" -> Icons.Default.Savings to palette.ahorro
                "SAVING_WITHDRAW" -> Icons.Default.ArrowUpward to palette.ahorro
                else -> Icons.Default.ArrowDownward to palette.gasto
            }
        }
        isGoalTool -> Icons.Default.Savings to palette.ahorro
        isShoppingTool -> Icons.Default.ShoppingCart to palette.accent
        else -> Icons.Default.AutoAwesome to palette.accent
    }
    val badgeFg = expressiveContrastTextColor(background = iconTint, preferred = palette.bg)
    val confirmBg = if (isDestructive) palette.gasto else palette.brand
    val confirmFg = expressiveContrastTextColor(background = confirmBg, preferred = palette.onBrand)

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = palette.s1,
        border = BorderStroke(
            width = 1.dp,
            color = if (isPending && isDestructive) palette.gasto.copy(alpha = 0.50f) else palette.s3
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .graphicsLayer {
                scaleX = expandProgress.value
                scaleY = expandProgress.value
                alpha = expandProgress.value.coerceIn(0f, 1f)
                transformOrigin = TransformOrigin(0f, 0f)
            }
            .testTag("action_proposal_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (isPending) {
                Text(
                    text = if (isSpanish) "Revisa antes de guardar:" else "Review before saving:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDestructive) palette.gasto else palette.t2,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }

            // Embedded summary card (Plate 6)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.s2)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(ExpressiveCornerShapes.AsymmetricBadge)
                        .background(iconTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        tint = badgeFg,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                if (proposal.toolName == "agregar_movimiento") {
                    val tipoLabel = stringResource(
                        when (tipoArg) {
                            "INCOME" -> R.string.label_income
                            "SAVING_DEPOSIT", "SAVING_WITHDRAW" -> R.string.label_saving
                            else -> R.string.label_expense
                        }
                    )
                    val monto = proposal.arguments["monto"]?.toString()?.toDoubleOrNull() ?: 0.0
                    val sign = if (tipoArg == "INCOME" || tipoArg == "SAVING_WITHDRAW") "+" else "-"
                    val signedAmount = "$sign${CurrencyUtils.formatAmount(monto, currencySymbol)}"
                    val rawNote = proposal.arguments["nota"]?.toString()
                    val concepto = rawNote?.takeIf {
                        it.isNotBlank() &&
                            !it.equals("Sin nota", ignoreCase = true) &&
                            !it.equals("No note", ignoreCase = true) &&
                            !it.equals("null", ignoreCase = true)
                    }
                    val proposalContext = LocalContext.current
                    val proposalLanguage = LocalConfiguration.current.locales[0].language
                    val dateStr = formatProposalCardDate(
                        proposal.arguments["fecha"]?.toString(),
                        proposalContext,
                        proposalLanguage
                    )
                    val line1 = concepto ?: tipoLabel
                    val line2 = "$tipoLabel · $dateStr"

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = line1,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.t1,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = line2,
                            fontSize = 12.sp,
                            color = palette.t2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = signedAmount,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = iconTint,
                        maxLines = 1,
                        softWrap = false,
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                            fontFeatureSettings = "tnum"
                        )
                    )
                } else {
                    Column(modifier = Modifier.weight(1f)) {
                        val cleanSummary = proposal.summary
                            .replace(Regex("#[0-9]+"), "")
                            .replace("Sin nota", "")
                            .replace("No note", "")
                            .replace(" en ''", "")
                            .replace("  ", " ")
                            .trim()
                        Text(
                            text = cleanSummary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.t1,
                            lineHeight = 19.sp
                        )
                        if (isPending && isDestructive) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.chat_proposal_irreversible),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.gasto
                            )
                        }
                    }
                }
            }

            if (isPending) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val cancelInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onCancel,
                        interactionSource = cancelInteraction,
                        shape = CircleShape,
                        color = palette.s2,
                        border = BorderStroke(0.5.dp, palette.s3),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .expressivePress(cancelInteraction, pressedScale = 0.94f)
                            .testTag("proposal_cancel_button")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = null,
                                tint = palette.t1,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.chat_proposal_undo),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.t1,
                                maxLines = 1
                            )
                        }
                    }

                    val confirmInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onConfirm,
                        interactionSource = confirmInteraction,
                        shape = CircleShape,
                        color = confirmBg,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .expressivePress(confirmInteraction, pressedScale = 0.94f)
                            .testTag("proposal_confirm_button")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = confirmFg,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_confirm),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = confirmFg,
                                maxLines = 1
                            )
                        }
                    }
                }
            } else if (isExecuting) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
                    LoadingIndicator(
                        modifier = Modifier.size(16.dp),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.chat_proposal_executing),
                        fontSize = 12.sp,
                        color = palette.t2
                    )
                }
            } else if (isConfirmed) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = palette.ingreso,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.chat_proposal_registered),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.ingreso
                        )
                    }

                    if (proposal.canUndo) {
                        val undoInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onUndo,
                            interactionSource = undoInteraction,
                            shape = CircleShape,
                            color = palette.s2,
                            border = BorderStroke(0.5.dp, palette.s3),
                            modifier = Modifier
                                .height(48.dp)
                                .expressivePress(undoInteraction, pressedScale = 0.94f)
                                .testTag("proposal_undo_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Undo,
                                    contentDescription = null,
                                    tint = palette.t1,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.chat_proposal_undo),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.t1,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            } else if (isUndone) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = null,
                        tint = palette.t2,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.chat_proposal_undone),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.t2
                    )
                }
            } else if (isCancelled) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = proposal.resultText?.takeIf { it.isNotBlank() } ?: stringResource(R.string.chat_proposal_discarded),
                    fontSize = 13.sp,
                    color = palette.t2
                )
            }
        }
    }
}

@Composable
private fun ModelOptionItem(
    title: String,
    description: String,
    isActive: Boolean,
    badge: String?,
    palette: InicioPalette.Colors,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = palette.s2,
        border = if (isActive) BorderStroke(1.5.dp, palette.brand) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.t1
                    )
                    if (badge != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = palette.s3
                        ) {
                            Text(
                                text = badge,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.t2,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = palette.t2,
                    lineHeight = 17.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                shape = CircleShape,
                color = if (isActive) palette.accent else palette.s3,
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isActive) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.chat_model_active),
                            tint = palette.s1,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PulsingThinkingIndicator(
    palette: InicioPalette.Colors,
    animationsEnabled: Boolean = rememberSystemAnimationsEnabled(),
    isSpanish: Boolean = LocalConfiguration.current.locales[0].language.startsWith("es", ignoreCase = true)
) {
    Surface(
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 24.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 1.dp,
        modifier = Modifier.testTag("assistant_thinking_indicator")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            ExpressiveThinkingDots(
                color = palette.accent,
                animationsEnabled = animationsEnabled,
                dotSize = 9.dp
            )
            Text(
                text = if (isSpanish) "Pensando..." else "Thinking...",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = palette.t2
            )
        }
    }
}

@Composable
private fun ChatErrorBlock(
    errorMessage: String,
    errorDetail: String?,
    palette: InicioPalette.Colors,
    offlineFallbackHint: String? = null,
    onRetry: () -> Unit,
    onNewChat: () -> Unit
) {
    var isDetailExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("chat_error_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = palette.gasto,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.app_name),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = palette.t2
            )
        }

        val headline = stringResource(
            when {
                errorMessage.contains("Clave", ignoreCase = true) -> R.string.chat_error_invalid_key
                errorMessage.contains("conexión", ignoreCase = true) -> R.string.chat_error_connection
                else -> R.string.chat_error_generic
            }
        )

        Text(
            text = headline,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = palette.gasto
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = errorMessage,
            fontSize = 15.sp,
            color = palette.gasto,
            lineHeight = 22.sp
        )

        if (!offlineFallbackHint.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = offlineFallbackHint,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = palette.t2,
                lineHeight = 19.sp
            )
        }

        if (!errorDetail.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(
                    if (isDetailExpanded) R.string.chat_error_hide_detail else R.string.chat_error_show_detail
                ),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = palette.t2,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { isDetailExpanded = !isDetailExpanded }
                    .padding(vertical = 4.dp)
            )

            if (isDetailExpanded) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.s2,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorDetail,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = palette.t1,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onNewChat,
                shape = CircleShape,
                color = palette.s3,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("error_new_chat_btn")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.chat_new_chat_desc),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.t1
                    )
                }
            }

            val retryFg = expressiveContrastTextColor(background = palette.gasto, preferred = palette.bg)
            Surface(
                onClick = onRetry,
                shape = CircleShape,
                color = palette.gasto,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("error_retry_btn")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.action_retry),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = retryFg
                    )
                }
            }
        }
    }
}

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified
) {
    val styledText = remember(markdown) {
        parseMarkdownToAnnotatedString(markdown)
    }
    Text(
        text = styledText,
        fontSize = 15.sp,
        color = color,
        modifier = modifier,
        lineHeight = 22.sp
    )
}

private fun parseMarkdownToAnnotatedString(input: String): AnnotatedString {
    val lines = input.lines().map { line ->
        val trimmed = line.trimStart()
        when {
            trimmed.startsWith("### ") -> {
                val indent = line.substring(0, line.length - trimmed.length)
                indent + "**" + trimmed.substring(4) + "**"
            }
            trimmed.startsWith("## ") -> {
                val indent = line.substring(0, line.length - trimmed.length)
                indent + "**" + trimmed.substring(3) + "**"
            }
            trimmed.startsWith("# ") -> {
                val indent = line.substring(0, line.length - trimmed.length)
                indent + "**" + trimmed.substring(2) + "**"
            }
            trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                val indent = line.substring(0, line.length - trimmed.length)
                indent + "• " + trimmed.substring(2)
            }
            else -> line
        }
    }
    val processedText = lines.joinToString("\n")
    // Safely close any dangling "**" bold marker while streaming so stray asterisks never flash on screen
    val safeText = run {
        var working = processedText
        val markerCount = Regex("\\*\\*").findAll(working).count()
        if (markerCount % 2 == 1) {
            val lastIdx = working.lastIndexOf("**")
            val tailAfter = working.substring(lastIdx + 2)
            working = if (tailAfter.isBlank()) {
                working.removeRange(lastIdx, lastIdx + 2)
            } else {
                "$working**"
            }
        }
        working
    }

    return buildAnnotatedString {
        var cursor = 0
        val pattern = Pattern.compile("(\\*\\*(.*?)\\*\\*)|((?<!\\*)\\*([^*]+)\\*(?!\\*))|(`(.*?)`)")
        val matcher = pattern.matcher(safeText)

        while (matcher.find()) {
            val start = matcher.start()
            val end = matcher.end()

            if (start > cursor) {
                append(safeText.substring(cursor, start).replace("**", ""))
            }

            val boldGroup = matcher.group(2)
            val italicGroup = matcher.group(4)
            val codeGroup = matcher.group(6)

            when {
                boldGroup != null -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(boldGroup)
                    }
                }
                italicGroup != null -> {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(italicGroup)
                    }
                }
                codeGroup != null -> {
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium
                        )
                    ) {
                        append(codeGroup)
                    }
                }
            }
            cursor = end
        }

        if (cursor < safeText.length) {
            append(safeText.substring(cursor).replace("**", ""))
        }
    }
}
