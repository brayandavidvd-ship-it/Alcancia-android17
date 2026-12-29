package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.graphics.shapes.Morph
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BottomNavMetrics
import com.example.R
import com.example.data.model.ShoppingItemEntity
import com.example.data.model.ShoppingListEntity
import com.example.ui.components.AlcanciaModalBottomSheet
import com.example.ui.components.CurrencyUtils
import com.example.ui.components.ExpressiveCornerShapes
import com.example.ui.components.ExpressiveDeleteConfirmDialog
import com.example.ui.components.ExpressiveOriginDialog
import com.example.ui.components.IconGesture
import com.example.ui.components.InteractiveEmptyShape
import com.example.ui.components.RegisterShoppingExpenseSheet
import com.example.ui.components.RollingCounterText
import com.example.ui.components.expressiveContrastTextColor
import com.example.ui.components.expressivePress
import com.example.ui.components.iconGesture
import com.example.ui.components.rememberSystemAnimationsEnabled
import com.example.ui.theme.LocalIncomeColor
import com.example.ui.theme.LocalNumberFontFamily
import com.example.ui.viewmodel.AlcanciaViewModel
import com.example.util.LocalAlcanciaHaptics
import com.example.util.rememberVoiceDictationLauncher
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComprasScreen(
    viewModel: AlcanciaViewModel,
    modifier: Modifier = Modifier
) {
    val alcanciaHaptics = LocalAlcanciaHaptics.current
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val shoppingLists by viewModel.shoppingListsState.collectAsStateWithLifecycle()
    val selectedListId by viewModel.selectedListId.collectAsStateWithLifecycle()
    val items by viewModel.currentShoppingItemsState.collectAsStateWithLifecycle()
    val listItemCounts by viewModel.shoppingListItemCountsState.collectAsStateWithLifecycle()
    val productSuggestions by viewModel.productSuggestions.collectAsStateWithLifecycle()
    val categories by viewModel.categoriesState.collectAsStateWithLifecycle()
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val isOfflineMode by viewModel.isOfflineMode.collectAsStateWithLifecycle()

    val cs = MaterialTheme.colorScheme
    val isDarkSurface = cs.background.luminance() < 0.5f
    val incomeColor = LocalIncomeColor.current
    val palette = resolveInicioPalette(settings)
    val numberFont = LocalNumberFontFamily.current

    val purchasedCardBg = remember(cs.surfaceContainerLow, incomeColor, isDarkSurface) {
        lerp(cs.surfaceContainerLow, incomeColor, if (isDarkSurface) 0.20f else 0.14f)
    }
    val purchasedCardContent = remember(purchasedCardBg, incomeColor, cs.onSurface) {
        expressiveContrastTextColor(
            background = purchasedCardBg,
            preferred = incomeColor,
            lightFallback = cs.onSurface,
            darkFallback = cs.onSurface
        )
    }

    val shoppingVoicePrompt = stringResource(R.string.shopping_voice_prompt)
    val launchVoiceInput = rememberVoiceDictationLauncher(
        prompt = shoppingVoicePrompt,
        onResult = { transcript -> viewModel.openAssistantChatWithVoice(transcript) },
        onUnavailable = { viewModel.openAssistantChatWithVoice(null) }
    )

    val currentList = remember(shoppingLists, selectedListId) {
        shoppingLists.firstOrNull { it.id == selectedListId } ?: shoppingLists.firstOrNull()
    }

    LaunchedEffect(shoppingLists, selectedListId) {
        if (shoppingLists.isNotEmpty() && shoppingLists.none { it.id == selectedListId }) {
            viewModel.selectShoppingList(shoppingLists.first().id)
        }
    }

    val pendingItems = remember(items) { items.filter { !it.isPurchased } }
    val purchasedItems = remember(items) { items.filter { it.isPurchased } }

    val totalAmount = remember(items) { items.sumOf { it.quantity * it.unitPrice } }
    val purchasedAmount = remember(purchasedItems) { purchasedItems.sumOf { it.quantity * it.unitPrice } }
    val pendingAmount = remember(pendingItems) { pendingItems.sumOf { it.quantity * it.unitPrice } }
    val budget = currentList?.budget?.takeIf { it > 0.0 }
    val isOverBudget = budget != null && totalAmount > budget
    val budgetDiff = if (budget != null) abs(budget - totalAmount) else 0.0

    // Modal & Dialog states
    var showNewListSheet by remember { mutableStateOf(false) }
    var showRenameListSheet by remember { mutableStateOf(false) }
    var showBudgetSheet by remember { mutableStateOf(false) }
    var showAddProductSheet by remember { mutableStateOf(false) }
    var addButtonBounds by remember { mutableStateOf<Rect?>(null) }
    var showListSelectorSheet by remember { mutableStateOf(false) }
    var showRegisterExpenseSheet by remember { mutableStateOf(false) }
    var showListOptionsMenu by remember { mutableStateOf(false) }
    var listToDelete by remember { mutableStateOf<ShoppingListEntity?>(null) }

    // Item Context Menu states
    var itemContextMenu by remember { mutableStateOf<ShoppingItemEntity?>(null) }
    var itemToEdit by remember { mutableStateOf<ShoppingItemEntity?>(null) }
    var itemToDelete by remember { mutableStateOf<ShoppingItemEntity?>(null) }

    val listState = rememberLazyListState()
    val isSummaryCollapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 180
        }
    }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val restingBottom = navBarBottom + BottomNavMetrics.NavBarTotalOffset + 12.dp
    val floatingBottomPadding = maxOf(restingBottom, imeBottom + 12.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // CAMBIO 1: Encabezado fijo con nombre de la lista activa + grupo conectado (Compartir | ⋮)
            ComprasHeader(
                listName = currentList?.name ?: stringResource(R.string.shopping_default_list_name),
                animationsEnabled = animationsEnabled,
                onOpenListSelector = {
                    alcanciaHaptics.tick()
                    showListSelectorSheet = true
                },
                onShare = {
                    alcanciaHaptics.tick()
                    if (currentList != null) {
                        shareListAsText(context, currentList, items, totalAmount, settings.currencySymbol)
                    }
                },
                onOpenOptions = {
                    alcanciaHaptics.tick()
                    showListOptionsMenu = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp)
            )

            // CAMBIO 2 (colapsado): Barra compacta con saldo restante y onda de progreso al hacer scroll
            AnimatedVisibility(
                visible = isSummaryCollapsed,
                enter = if (!animationsEnabled) {
                    EnterTransition.None
                } else {
                    expandVertically(
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f)
                    ) + fadeIn(animationSpec = tween(160))
                },
                exit = if (!animationsEnabled) {
                    ExitTransition.None
                } else {
                    shrinkVertically(
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f)
                    ) + fadeOut(animationSpec = tween(120))
                }
            ) {
                CollapsedBudgetSummaryBar(
                    totalAmount = totalAmount,
                    purchasedAmount = purchasedAmount,
                    budget = budget,
                    isOverBudget = isOverBudget,
                    budgetDiff = budgetDiff,
                    currencySymbol = settings.currencySymbol,
                    incomeColor = incomeColor,
                    animationsEnabled = animationsEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 6.dp,
                    bottom = restingBottom + 76.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // CAMBIO 2 (expandido): Galleta festoneada a la izquierda + 2 tarjetas asimétricas a la derecha
                item(key = "compras_summary_hero") {
                    ComprasSummaryHero(
                        totalAmount = totalAmount,
                        purchasedAmount = purchasedAmount,
                        budget = budget,
                        isOverBudget = isOverBudget,
                        budgetDiff = budgetDiff,
                        currencySymbol = settings.currencySymbol,
                        purchasedCardBg = purchasedCardBg,
                        purchasedCardContent = purchasedCardContent,
                        animationsEnabled = animationsEnabled,
                        onRegisterExpense = {
                            alcanciaHaptics.confirm()
                            showRegisterExpenseSheet = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    )
                }

                // CAMBIO 3: Estado vacío expresivo o secciones "Por comprar" / "En el carrito"
                if (items.isEmpty()) {
                    item(key = "empty_list_state") {
                        ComprasEmptyListState(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp)
                        )
                    }
                } else {
                    item(key = "section_pending_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.shopping_pending_section),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = cs.onBackground
                                )
                                Text(
                                    text = pendingItems.size.toString(),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = numberFont,
                                    color = cs.primary
                                )
                            }
                            if (pendingItems.isNotEmpty()) {
                                Text(
                                    text = CurrencyUtils.formatAmount(pendingAmount, settings.currencySymbol),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = numberFont,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (pendingItems.isEmpty()) {
                        item(key = "empty_pending") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                InteractiveEmptyShape(
                                    containerColor = cs.secondaryContainer,
                                    initialShapeIndex = 2,
                                    size = 44.dp
                                )
                                Text(
                                    text = stringResource(R.string.shopping_empty_pending),
                                    fontSize = 14.sp,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = pendingItems,
                            key = { _, item -> item.id }
                        ) { _, item ->
                            ShoppingItemCard(
                                item = item,
                                currencySymbol = settings.currencySymbol,
                                incomeColor = incomeColor,
                                animationsEnabled = animationsEnabled,
                                isPurchased = false,
                                modifier = Modifier.animateItem(
                                    fadeInSpec = if (!animationsEnabled) snap() else spring(stiffness = Spring.StiffnessMediumLow),
                                    placementSpec = if (!animationsEnabled) snap() else spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    ),
                                    fadeOutSpec = if (!animationsEnabled) snap() else spring(stiffness = Spring.StiffnessMediumLow)
                                ),
                                onTogglePurchased = {
                                    alcanciaHaptics.confirm()
                                    viewModel.toggleShoppingItemPurchased(item)
                                },
                                onQuantityChanged = { newQty ->
                                    alcanciaHaptics.tick()
                                    if (newQty > 0) viewModel.updateShoppingItem(item.copy(quantity = newQty))
                                    else viewModel.deleteShoppingItem(item)
                                },
                                onLongPress = {
                                    alcanciaHaptics.longPress()
                                    itemContextMenu = item
                                }
                            )
                        }
                    }

                    if (purchasedItems.isNotEmpty()) {
                        item(key = "section_purchased_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.shopping_in_cart_section),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = incomeColor
                                    )
                                    Text(
                                        text = purchasedItems.size.toString(),
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = numberFont,
                                        color = incomeColor
                                    )
                                }
                                Text(
                                    text = CurrencyUtils.formatAmount(purchasedAmount, settings.currencySymbol),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = numberFont,
                                    color = incomeColor
                                )
                            }
                        }

                        itemsIndexed(
                            items = purchasedItems,
                            key = { _, item -> item.id }
                        ) { _, item ->
                            ShoppingItemCard(
                                item = item,
                                currencySymbol = settings.currencySymbol,
                                incomeColor = incomeColor,
                                animationsEnabled = animationsEnabled,
                                isPurchased = true,
                                modifier = Modifier.animateItem(
                                    fadeInSpec = if (!animationsEnabled) snap() else spring(stiffness = Spring.StiffnessMediumLow),
                                    placementSpec = if (!animationsEnabled) snap() else spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    ),
                                    fadeOutSpec = if (!animationsEnabled) snap() else spring(stiffness = Spring.StiffnessMediumLow)
                                ),
                                onTogglePurchased = {
                                    alcanciaHaptics.tick()
                                    viewModel.toggleShoppingItemPurchased(item)
                                },
                                onQuantityChanged = { newQty ->
                                    alcanciaHaptics.tick()
                                    if (newQty > 0) viewModel.updateShoppingItem(item.copy(quantity = newQty))
                                    else viewModel.deleteShoppingItem(item)
                                },
                                onLongPress = {
                                    alcanciaHaptics.longPress()
                                    itemContextMenu = item
                                }
                            )
                        }
                    }
                }
            }
        }

        // SnackbarHost sobre la barra flotante
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = floatingBottomPadding + 68.dp
                )
        )

        // CAMBIO 4: Barra flotante ("Dime qué comprar…" + micrófono + botón "+" que se transforma en "Añadir producto")
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = floatingBottomPadding
                ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isOfflineMode) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("ai_bar_compras"),
                    shape = CircleShape,
                    color = cs.surfaceContainerHigh,
                    border = BorderStroke(1.5.dp, Brush.horizontalGradient(InicioPalette.AiGradient)),
                    onClick = { viewModel.openAssistantChat() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 16.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = stringResource(R.string.label_ai_assistant),
                            tint = InicioPalette.AiSparkle,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.shopping_voice_prompt),
                            fontSize = 14.sp,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        AiVoiceMicButton(
                            palette = palette,
                            onClick = { launchVoiceInput() },
                            modifier = Modifier.testTag("mic_bar_compras_btn")
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            MorphingAddFabButton(
                animationsEnabled = animationsEnabled,
                onClick = {
                    alcanciaHaptics.tick()
                    showAddProductSheet = true
                },
                modifier = Modifier
                    .onGloballyPositioned { coords ->
                        val b = coords.boundsInRoot()
                        if (b.width > 1f && b.height > 1f) {
                            addButtonBounds = b
                        }
                    }
                    .testTag("add_product_btn")
            )
        }
    }

    // CAMBIO 5: Panel "Añadir producto" con morph desde el botón "+" (esquinas muy redondeadas, campos filled sin recorte)
    if (showAddProductSheet) {
        AddProductMorphBottomSheet(
            originBounds = addButtonBounds,
            currencySymbol = settings.currencySymbol,
            productSuggestions = productSuggestions,
            animationsEnabled = animationsEnabled,
            onLookupLastPrice = { name -> viewModel.getLastUnitPriceForProduct(name) },
            onDismissFinished = { showAddProductSheet = false },
            onAdd = { name, qty, price ->
                alcanciaHaptics.confirm()
                viewModel.addShoppingItem(name, qty, price)
            }
        )
    }

    // CAMBIO 5: Hoja "Presupuesto de la lista"
    if (showBudgetSheet && currentList != null) {
        ListBudgetBottomSheet(
            currentBudget = currentList.budget,
            currencySymbol = settings.currencySymbol,
            animationsEnabled = animationsEnabled,
            onDismiss = { showBudgetSheet = false },
            onSave = { newBudget ->
                viewModel.updateShoppingList(currentList.copy(budget = newBudget))
                showBudgetSheet = false
            }
        )
    }

    // CAMBIO 5: Hoja de opciones ⋮ (lista conectada + icono de billetera en Presupuesto)
    if (showListOptionsMenu) {
        ListOptionsBottomSheet(
            listName = currentList?.name.orEmpty(),
            canDelete = shoppingLists.size > 1 && currentList != null,
            animationsEnabled = animationsEnabled,
            onDuplicate = {
                if (currentList != null) {
                    viewModel.duplicateShoppingList(currentList.id)
                    scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.shopping_list_duplicated)) }
                }
                showListOptionsMenu = false
            },
            onRename = {
                showRenameListSheet = true
                showListOptionsMenu = false
            },
            onBudget = {
                showBudgetSheet = true
                showListOptionsMenu = false
            },
            onNewList = {
                showNewListSheet = true
                showListOptionsMenu = false
            },
            onDelete = {
                listToDelete = currentList
                showListOptionsMenu = false
            },
            onDismiss = { showListOptionsMenu = false }
        )
    }

    // CAMBIO 5 + Bug 2: Selector de listas (hoja inferior conectada con singular/plural correcto)
    if (showListSelectorSheet) {
        ListSelectorBottomSheet(
            shoppingLists = shoppingLists,
            currentListId = currentList?.id,
            itemCounts = listItemCounts,
            animationsEnabled = animationsEnabled,
            onDismiss = { showListSelectorSheet = false },
            onSelectList = { listId ->
                viewModel.selectShoppingList(listId)
                showListSelectorSheet = false
            },
            onNewList = {
                showListSelectorSheet = false
                showNewListSheet = true
            }
        )
    }

    // CAMBIO 5: Hoja "Nueva lista" (antes AlertDialog)
    if (showNewListSheet) {
        NewListBottomSheet(
            currencySymbol = settings.currencySymbol,
            animationsEnabled = animationsEnabled,
            onDismiss = { showNewListSheet = false },
            onCreate = { name, parsedBudget ->
                alcanciaHaptics.confirm()
                viewModel.createShoppingList(name, parsedBudget)
                showNewListSheet = false
            }
        )
    }

    // CAMBIO 5: Hoja "Renombrar lista" (antes AlertDialog)
    if (showRenameListSheet && currentList != null) {
        RenameListBottomSheet(
            currentName = currentList.name,
            animationsEnabled = animationsEnabled,
            onDismiss = { showRenameListSheet = false },
            onSave = { newName ->
                alcanciaHaptics.confirm()
                viewModel.renameShoppingList(currentList, newName)
                showRenameListSheet = false
            }
        )
    }

    // Confirmación para eliminar lista (mismo componente y animación que Inicio, sin borde)
    if (listToDelete != null) {
        val target = listToDelete!!
        val count = listItemCounts[target.id] ?: 0
        val countLabel = pluralStringResource(R.plurals.shopping_item_count, count, count)

        ExpressiveDeleteConfirmDialog(
            title = stringResource(R.string.shopping_delete_list_title),
            body = stringResource(R.string.shopping_delete_list_body_fmt, target.name),
            confirmLabel = stringResource(R.string.action_remove),
            cancelLabel = stringResource(R.string.action_cancel),
            containerColor = cs.surfaceContainerHigh,
            summaryCardColor = cs.surfaceContainerHighest,
            scrimColor = cs.scrim.copy(alpha = 0.56f),
            titleColor = cs.onSurface,
            bodyColor = cs.onSurfaceVariant,
            cancelColor = cs.onSurface,
            errorColor = cs.error,
            errorContentColor = cs.onError,
            onBeforeConfirm = { alcanciaHaptics.confirm() },
            onBeforeCancel = { alcanciaHaptics.tick() },
            onConfirm = {
                viewModel.deleteShoppingList(target)
                listToDelete = null
            },
            onDismiss = { listToDelete = null }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(ExpressiveCornerShapes.AsymmetricBadge)
                        .background(cs.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = cs.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = target.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = countLabel,
                        fontSize = 12.sp,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    // Menú contextual por pulsación larga en producto: Editar, Duplicar, Eliminar (preservado)
    if (itemContextMenu != null) {
        val item = itemContextMenu!!
        Dialog(onDismissRequest = { itemContextMenu = null }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = palette.s1,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = item.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.t1,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val sub = CurrencyUtils.formatAmount(item.subtotal, settings.currencySymbol)
                    Text(
                        text = "${item.quantity} × ${CurrencyUtils.formatAmount(item.unitPrice, settings.currencySymbol)} = $sub",
                        fontSize = 14.sp,
                        fontFamily = numberFont,
                        color = palette.t2
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val singleButtonWidth = (maxWidth - 16.dp) / 3f
                        val showIcons = singleButtonWidth >= 96.dp

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val editItemInteraction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = {
                                    val target = item
                                    itemContextMenu = null
                                    itemToEdit = target
                                },
                                interactionSource = editItemInteraction,
                                shape = CircleShape,
                                color = palette.s3,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (showIcons) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .iconGesture(editItemInteraction, IconGesture.Tilt)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = stringResource(R.string.action_edit),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.t1,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    viewModel.duplicateShoppingItem(item)
                                    itemContextMenu = null
                                    scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.shopping_item_duplicated)) }
                                },
                                shape = CircleShape,
                                color = palette.s3,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (showIcons) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = stringResource(R.string.action_duplicate),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.t1,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            val deleteItemInteraction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = {
                                    val target = item
                                    itemContextMenu = null
                                    itemToDelete = target
                                },
                                interactionSource = deleteItemInteraction,
                                shape = CircleShape,
                                color = palette.gasto.copy(alpha = 0.18f),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (showIcons) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = palette.gasto,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .iconGesture(deleteItemInteraction, IconGesture.Shake)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = stringResource(R.string.action_remove),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.gasto,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { itemContextMenu = null },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.action_cancel),
                                fontSize = 14.sp,
                                color = palette.t2
                            )
                        }
                    }
                }
            }
        }
    }

    // Delete item confirmation dialog (preservado)
    if (itemToDelete != null) {
        val target = itemToDelete!!
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            containerColor = palette.s1,
            titleContentColor = palette.t1,
            textContentColor = palette.t2,
            title = { Text(stringResource(R.string.shopping_delete_item_title_fmt, target.name)) },
            text = { Text(stringResource(R.string.shopping_delete_item_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteShoppingItem(target)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.gasto)
                ) {
                    Text(stringResource(R.string.action_delete), color = palette.onBrand, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text(stringResource(R.string.action_cancel), color = palette.t2)
                }
            }
        )
    }

    // Edit item dialog (preservado)
    if (itemToEdit != null) {
        val target = itemToEdit!!
        EditShoppingItemDialog(
            item = target,
            currencySymbol = settings.currencySymbol,
            palette = palette,
            onDismiss = { itemToEdit = null },
            onSave = { newName, newQty, newPrice ->
                viewModel.updateShoppingItem(
                    target.copy(name = newName, quantity = newQty, unitPrice = newPrice)
                )
                itemToEdit = null
            }
        )
    }

    // Register shopping as expense modal (preservado)
    if (showRegisterExpenseSheet && currentList != null) {
        RegisterShoppingExpenseSheet(
            categories = categories,
            currencySymbol = settings.currencySymbol,
            listName = currentList.name,
            purchasedTotal = purchasedAmount,
            fullTotal = totalAmount,
            onDismiss = { showRegisterExpenseSheet = false },
            onSave = { amount, category, note, dateMillis, repeat, timeString ->
                viewModel.registerShoppingListAsExpense(
                    category = category,
                    totalAmount = amount,
                    note = note,
                    dateMillis = dateMillis,
                    repeatOption = repeat,
                    timeString = timeString,
                    onSuccess = {
                        showRegisterExpenseSheet = false
                        scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.shopping_expense_registered)) }
                    }
                )
            }
        )
    }
}

@Composable
private fun ComprasHeader(
    listName: String,
    animationsEnabled: Boolean,
    onOpenListSelector: () -> Unit,
    onShare: () -> Unit,
    onOpenOptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val titleInteraction = remember { MutableInteractionSource() }
    val shareInteraction = remember { MutableInteractionSource() }
    val menuInteraction = remember { MutableInteractionSource() }
    val sharePressed by shareInteraction.collectIsPressedAsState()
    val menuPressed by menuInteraction.collectIsPressedAsState()

    val cornerSpec = if (!animationsEnabled) snap<Dp>() else spring(dampingRatio = 0.52f, stiffness = 400f)
    val shareInner by animateDpAsState(if (sharePressed) 16.dp else 6.dp, cornerSpec, label = "share_inner")
    val menuInner by animateDpAsState(if (menuPressed) 16.dp else 6.dp, cornerSpec, label = "menu_inner")

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp)
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(16.dp))
                .expressivePress(titleInteraction, pressedScale = 0.96f)
                .clickable(
                    interactionSource = titleInteraction,
                    indication = null,
                    onClick = onOpenListSelector
                )
                .testTag("list_selector_pill"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = listName,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = cs.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = stringResource(R.string.shopping_select_list_desc),
                tint = cs.onBackground,
                modifier = Modifier
                    .size(24.dp)
                    .iconGesture(titleInteraction, IconGesture.NudgeDown)
            )
        }

        // Grupo de botones conectado: Compartir | ⋮
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onShare,
                interactionSource = shareInteraction,
                shape = RoundedCornerShape(
                    topStart = 24.dp,
                    bottomStart = 24.dp,
                    topEnd = shareInner,
                    bottomEnd = shareInner
                ),
                color = cs.surfaceContainerHigh,
                modifier = Modifier
                    .size(48.dp)
                    .expressivePress(shareInteraction, pressedScale = 0.92f)
                    .testTag("compras_share_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(R.string.shopping_share_desc),
                        tint = cs.onSurface,
                        modifier = Modifier
                            .size(20.dp)
                            .iconGesture(shareInteraction, IconGesture.Pop)
                    )
                }
            }

            Surface(
                onClick = onOpenOptions,
                interactionSource = menuInteraction,
                shape = RoundedCornerShape(
                    topStart = menuInner,
                    bottomStart = menuInner,
                    topEnd = 24.dp,
                    bottomEnd = 24.dp
                ),
                color = cs.surfaceContainerHigh,
                modifier = Modifier
                    .size(48.dp)
                    .expressivePress(menuInteraction, pressedScale = 0.92f)
                    .testTag("compras_menu_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(R.string.shopping_options_desc),
                        tint = cs.onSurface,
                        modifier = Modifier
                            .size(20.dp)
                            .iconGesture(menuInteraction, IconGesture.Pop)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ComprasBudgetCookie(
    label: String,
    amountFormatted: String,
    amountNumeric: Double,
    subtitle: String?,
    containerColor: Color,
    contentColor: Color,
    size: Dp,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val numberFont = LocalNumberFontFamily.current
    val animatedContainer by animateColorAsState(
        targetValue = containerColor,
        animationSpec = if (!animationsEnabled) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "compras_cookie_bg"
    )
    val animatedContent by animateColorAsState(
        targetValue = contentColor,
        animationSpec = if (!animationsEnabled) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "compras_cookie_fg"
    )
    val morph = remember {
        Morph(MaterialShapes.Cookie9Sided, MaterialShapes.Cookie9Sided)
    }
    val reusablePath = remember { Path() }
    val reusableMatrix = remember { Matrix() }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sidePx = this.size.minDimension
            reusablePath.reset()
            morph.toPath(progress = 0f, path = reusablePath)
            reusableMatrix.reset()
            reusableMatrix.translate(
                x = (this.size.width - sidePx) / 2f,
                y = (this.size.height - sidePx) / 2f
            )
            reusableMatrix.scale(x = sidePx, y = sidePx)
            reusablePath.transform(reusableMatrix)
            drawPath(path = reusablePath, color = animatedContainer)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = animatedContent.copy(alpha = 0.90f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            RollingCounterText(
                formattedText = amountFormatted,
                numericValue = amountNumeric,
                animationsEnabled = animationsEnabled,
                color = animatedContent,
                minFontSizeSp = 15f,
                style = TextStyle(
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = numberFont,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.fillMaxWidth()
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = numberFont,
                    color = animatedContent.copy(alpha = 0.80f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ComprasSummaryHero(
    totalAmount: Double,
    purchasedAmount: Double,
    budget: Double?,
    isOverBudget: Boolean,
    budgetDiff: Double,
    currencySymbol: String,
    purchasedCardBg: Color,
    purchasedCardContent: Color,
    animationsEnabled: Boolean,
    onRegisterExpense: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val numberFont = LocalNumberFontFamily.current

    val cookieBg = if (isOverBudget) cs.errorContainer else cs.primaryContainer
    val cookieFg = if (isOverBudget) cs.onErrorContainer else cs.onPrimaryContainer
    val cookieLabel = when {
        budget == null -> stringResource(R.string.shopping_total_label)
        isOverBudget -> stringResource(R.string.shopping_over_budget_label)
        else -> stringResource(R.string.shopping_remaining_label)
    }
    val cookieAmount = if (budget == null) totalAmount else budgetDiff
    val cookieSubtitle = budget?.let {
        stringResource(R.string.shopping_of_budget_fmt, CurrencyUtils.formatCompact(it, currencySymbol))
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cookieSize = if (maxWidth < 340.dp) 148.dp else 180.dp

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ComprasBudgetCookie(
                    label = cookieLabel,
                    amountFormatted = CurrencyUtils.formatCompact(cookieAmount, currencySymbol),
                    amountNumeric = cookieAmount,
                    subtitle = cookieSubtitle,
                    containerColor = cookieBg,
                    contentColor = cookieFg,
                    size = cookieSize,
                    animationsEnabled = animationsEnabled
                )

                // Dos tarjetas asimétricas apiladas: "Total en vivo" y "Comprado"
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 32.dp,
                            bottomStart = 8.dp,
                            bottomEnd = 8.dp
                        ),
                        color = cs.secondaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = (cookieSize / 2) - 3.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.shopping_live_total),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = cs.onSecondaryContainer.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            RollingCounterText(
                                formattedText = CurrencyUtils.formatCompact(totalAmount, currencySymbol),
                                numericValue = totalAmount,
                                animationsEnabled = animationsEnabled,
                                color = cs.onSecondaryContainer,
                                minFontSizeSp = 15f,
                                style = TextStyle(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = numberFont,
                                    textAlign = TextAlign.Start
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("shopping_total_text")
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 8.dp,
                            topEnd = 8.dp,
                            bottomStart = 20.dp,
                            bottomEnd = 32.dp
                        ),
                        color = purchasedCardBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = (cookieSize / 2) - 3.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.shopping_purchased_label),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = purchasedCardContent.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            RollingCounterText(
                                formattedText = CurrencyUtils.formatCompact(purchasedAmount, currencySymbol),
                                numericValue = purchasedAmount,
                                animationsEnabled = animationsEnabled,
                                color = purchasedCardContent,
                                minFontSizeSp = 15f,
                                style = TextStyle(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = numberFont,
                                    textAlign = TextAlign.Start
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Acción existente "Registrar como gasto" (solo visible cuando Comprado > 0)
        if (purchasedAmount > 0.0) {
            ExpressiveMorphPrimaryButton(
                label = stringResource(R.string.shopping_register_expense),
                icon = Icons.Default.ShoppingCart,
                containerColor = cs.primary,
                contentColor = cs.onPrimary,
                animationsEnabled = animationsEnabled,
                onClick = onRegisterExpense,
                height = 50.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_as_expense_btn")
            )
        }
    }
}

@Composable
private fun CollapsedBudgetSummaryBar(
    totalAmount: Double,
    purchasedAmount: Double,
    budget: Double?,
    isOverBudget: Boolean,
    budgetDiff: Double,
    currencySymbol: String,
    incomeColor: Color,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val numberFont = LocalNumberFontFamily.current

    val containerColor = if (isOverBudget) cs.errorContainer else cs.surfaceContainerHigh
    val contentColor = if (isOverBudget) cs.onErrorContainer else cs.onSurface
    val activeWaveColor = when {
        isOverBudget -> cs.error
        budget != null -> cs.primary
        else -> incomeColor
    }
    val trackWaveColor = activeWaveColor.copy(alpha = 0.22f)

    val progress = when {
        budget != null && budget > 0.0 -> (totalAmount / budget).toFloat().coerceIn(0f, 1f)
        totalAmount > 0.0 -> (purchasedAmount / totalAmount).toFloat().coerceIn(0f, 1f)
        else -> 0f
    }

    val statusText = when {
        budget == null -> stringResource(R.string.shopping_total_label)
        isOverBudget -> stringResource(R.string.shopping_over_budget_label)
        else -> stringResource(R.string.shopping_remaining_label)
    }
    val primaryAmount = if (budget == null) totalAmount else budgetDiff

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = CurrencyUtils.formatCompact(primaryAmount, currencySymbol),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = numberFont,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (budget != null) {
                    Text(
                        text = stringResource(R.string.shopping_of_budget_fmt, CurrencyUtils.formatCompact(budget, currencySymbol)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = numberFont,
                        color = contentColor.copy(alpha = 0.78f),
                        maxLines = 1
                    )
                }
            }

            ContinuousWavyProgress(
                progress = progress,
                activeColor = activeWaveColor,
                trackColor = trackWaveColor,
                animationsEnabled = animationsEnabled,
                strokeHeight = 5.dp
            )
        }
    }
}

/**
 * Barra ondulada continua para el progreso del presupuesto en el encabezado colapsado.
 * El fondo tenue y el relleno activo comparten exactamente la misma curva sinusoidal.
 */
@Composable
private fun ContinuousWavyProgress(
    progress: Float,
    activeColor: Color,
    trackColor: Color,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
    strokeHeight: Dp = 5.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 0.70f, stiffness = 260f),
        label = "compras_wavy_progress"
    )
    val wavePhase = if (animationsEnabled) {
        val inf = rememberInfiniteTransition(label = "compras_wavy_inf")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "compras_wavy_phase"
        )
        p
    } else {
        0f
    }

    val trackPath = remember { Path() }
    val fillPath = remember { Path() }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(strokeHeight + 10.dp)
    ) {
        val strokePx = strokeHeight.toPx()
        val width = size.width
        val centerY = size.height / 2f
        val ampPx = 2.4.dp.toPx()
        val freq = 7.5f * PI.toFloat()
        val steps = 64
        val style = Stroke(
            width = strokePx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        fun waveY(u: Float): Float {
            return if (animationsEnabled) {
                centerY + sin(u * freq - wavePhase) * ampPx
            } else {
                centerY
            }
        }

        trackPath.reset()
        for (i in 0..steps) {
            val u = i.toFloat() / steps
            val x = width * u
            val y = waveY(u)
            if (i == 0) trackPath.moveTo(x, y) else trackPath.lineTo(x, y)
        }
        drawPath(path = trackPath, color = trackColor, style = style)

        if (animatedProgress > 0.005f) {
            fillPath.reset()
            val fillSteps = (steps * animatedProgress).toInt().coerceAtLeast(2)
            for (i in 0..fillSteps) {
                val u = (i.toFloat() / fillSteps) * animatedProgress
                val x = width * u
                val y = waveY(u)
                if (i == 0) fillPath.moveTo(x, y) else fillPath.lineTo(x, y)
            }
            drawPath(path = fillPath, color = activeColor, style = style)
        }
    }
}

@Composable
private fun ComprasEmptyListState(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        InteractiveEmptyShape(
            containerColor = cs.secondaryContainer,
            initialShapeIndex = 0,
            size = 112.dp,
            touchTargetSize = 112.dp
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = null,
                tint = cs.onSecondaryContainer,
                modifier = Modifier.size(44.dp)
            )
        }
        Text(
            text = stringResource(R.string.shopping_empty_list_title),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = cs.onBackground,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ScallopedMorphCheckbox(
    checked: Boolean,
    checkedColor: Color,
    uncheckedBorderColor: Color,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val checkColor = remember(checkedColor, cs.surface, cs.onSurface) {
        expressiveContrastTextColor(
            background = checkedColor,
            preferred = Color.Black,
            lightFallback = Color.White,
            darkFallback = Color.Black
        )
    }

    val morph = remember { Morph(MaterialShapes.Cookie9Sided, MaterialShapes.Cookie9Sided) }
    val path = remember { Path() }
    val matrix = remember { Matrix() }

    val spec = if (!animationsEnabled) snap<Float>() else spring(dampingRatio = 0.46f, stiffness = 360f)
    val cookieScale by animateFloatAsState(if (checked) 1f else 0.25f, spec, label = "check_cookie_scale")
    val cookieAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (!animationsEnabled) snap() else tween(140),
        label = "check_cookie_alpha"
    )
    val cookieRotation by animateFloatAsState(if (checked) 0f else -28f, spec, label = "check_cookie_rot")
    val ringAlpha by animateFloatAsState(
        targetValue = if (checked) 0f else 1f,
        animationSpec = if (!animationsEnabled) snap() else tween(120),
        label = "check_ring_alpha"
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Anillo circular cuando está sin marcar
        Box(
            modifier = Modifier
                .size(34.dp)
                .graphicsLayer { alpha = ringAlpha }
                .border(2.2.dp, uncheckedBorderColor, CircleShape)
        )

        // Galleta festoneada con marca cuando está en el carrito
        Box(
            modifier = Modifier
                .size(38.dp)
                .graphicsLayer {
                    scaleX = cookieScale
                    scaleY = cookieScale
                    alpha = cookieAlpha
                    rotationZ = cookieRotation
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sidePx = size.minDimension
                path.reset()
                morph.toPath(progress = 0f, path = path)
                matrix.reset()
                matrix.translate(
                    x = (size.width - sidePx) / 2f,
                    y = (size.height - sidePx) / 2f
                )
                matrix.scale(x = sidePx, y = sidePx)
                path.transform(matrix)
                drawPath(path = path, color = checkedColor)
            }
            AnimatedVisibility(
                visible = checked,
                enter = if (!animationsEnabled) EnterTransition.None else scaleIn(spring(dampingRatio = 0.5f, stiffness = 420f)) + fadeIn(),
                exit = if (!animationsEnabled) ExitTransition.None else scaleOut() + fadeOut()
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = stringResource(R.string.shopping_mark_pending),
                    tint = checkColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ConnectedQtyStepper(
    qtyFormatted: String,
    animationsEnabled: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val numberFont = LocalNumberFontFamily.current

    val minusInteraction = remember { MutableInteractionSource() }
    val plusInteraction = remember { MutableInteractionSource() }
    val minusPressed by minusInteraction.collectIsPressedAsState()
    val plusPressed by plusInteraction.collectIsPressedAsState()

    val cornerSpec = if (!animationsEnabled) snap<Dp>() else spring(dampingRatio = 0.50f, stiffness = 380f)
    val minusInner by animateDpAsState(if (minusPressed) 18.dp else 6.dp, cornerSpec, label = "minus_inner")
    val minusOuter by animateDpAsState(if (minusPressed) 12.dp else 22.dp, cornerSpec, label = "minus_outer")
    val plusInner by animateDpAsState(if (plusPressed) 18.dp else 6.dp, cornerSpec, label = "plus_inner")
    val plusOuter by animateDpAsState(if (plusPressed) 12.dp else 18.dp, cornerSpec, label = "plus_outer")

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(topStart = minusOuter, bottomStart = minusOuter, topEnd = minusInner, bottomEnd = minusInner))
                .clickable(
                    interactionSource = minusInteraction,
                    indication = null,
                    onClick = onDecrement
                ),
            contentAlignment = Alignment.CenterEnd
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = minusOuter,
                    bottomStart = minusOuter,
                    topEnd = minusInner,
                    bottomEnd = minusInner
                ),
                color = cs.surfaceContainerHighest,
                modifier = Modifier
                    .size(width = 42.dp, height = 44.dp)
                    .expressivePress(minusInteraction, pressedScale = 0.90f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = stringResource(R.string.shopping_qty_minus),
                        tint = cs.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Text(
            text = qtyFormatted,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = numberFont,
            color = cs.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.widthIn(min = 24.dp)
        )

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(topStart = plusInner, bottomStart = plusInner, topEnd = plusOuter, bottomEnd = plusOuter))
                .clickable(
                    interactionSource = plusInteraction,
                    indication = null,
                    onClick = onIncrement
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = plusInner,
                    bottomStart = plusInner,
                    topEnd = plusOuter,
                    bottomEnd = plusOuter
                ),
                color = cs.primaryContainer,
                modifier = Modifier
                    .size(width = 42.dp, height = 44.dp)
                    .expressivePress(plusInteraction, pressedScale = 0.90f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.shopping_qty_plus),
                        tint = cs.onPrimaryContainer,
                        modifier = Modifier
                            .size(18.dp)
                            .iconGesture(plusInteraction, IconGesture.Rotate90)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShoppingItemCard(
    item: ShoppingItemEntity,
    currencySymbol: String,
    incomeColor: Color,
    animationsEnabled: Boolean,
    isPurchased: Boolean,
    onTogglePurchased: () -> Unit,
    onQuantityChanged: (Double) -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val numberFont = LocalNumberFontFamily.current
    val qtyFormatted = if (item.quantity % 1.0 == 0.0) item.quantity.toInt().toString() else item.quantity.toString()
    val priceFormatted = CurrencyUtils.formatAmount(item.unitPrice, currencySymbol)
    val subtotalFormatted = CurrencyUtils.formatAmount(item.subtotal, currencySymbol)

    val titleColor by animateColorAsState(
        targetValue = if (isPurchased) cs.onSurfaceVariant else cs.onSurface,
        animationSpec = if (!animationsEnabled) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "shopping_title_color"
    )
    val cardColor by animateColorAsState(
        targetValue = if (isPurchased) cs.surfaceContainerLow.copy(alpha = 0.82f) else cs.surfaceContainerLow,
        animationSpec = if (!animationsEnabled) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "shopping_card_color"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(cardColor)
            .combinedClickable(
                hapticFeedbackEnabled = false,
                onClick = onTogglePurchased,
                onLongClick = onLongPress
            )
            .padding(start = 8.dp, end = 14.dp, top = 10.dp, bottom = 10.dp)
            .testTag("shopping_item_${item.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ScallopedMorphCheckbox(
                checked = isPurchased,
                checkedColor = incomeColor,
                uncheckedBorderColor = cs.primary,
                animationsEnabled = animationsEnabled,
                onClick = onTogglePurchased
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    textDecoration = if (isPurchased) TextDecoration.LineThrough else null,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!isPurchased) {
                    Text(
                        text = if (item.quantity != 1.0) "$qtyFormatted × $priceFormatted" else priceFormatted,
                        fontSize = 13.sp,
                        fontFamily = numberFont,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (item.quantity != 1.0) {
                    Text(
                        text = "$qtyFormatted × $priceFormatted",
                        fontSize = 12.sp,
                        fontFamily = numberFont,
                        color = cs.onSurfaceVariant.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!isPurchased) {
                ConnectedQtyStepper(
                    qtyFormatted = qtyFormatted,
                    animationsEnabled = animationsEnabled,
                    onDecrement = { onQuantityChanged(item.quantity - 1.0) },
                    onIncrement = { onQuantityChanged(item.quantity + 1.0) }
                )
            } else {
                Text(
                    text = subtotalFormatted,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = numberFont,
                    color = cs.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MorphingAddFabButton(
    animationsEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (pressed) 28.dp else 18.dp,
        animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 0.48f, stiffness = 380f),
        label = "add_fab_corner"
    )

    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(corner),
        color = cs.primaryContainer,
        shadowElevation = 4.dp,
        modifier = modifier
            .size(56.dp)
            .expressivePress(interaction, pressedScale = 0.90f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.shopping_add_product_desc),
                tint = cs.onPrimaryContainer,
                modifier = Modifier
                    .size(26.dp)
                    .iconGesture(interaction, IconGesture.Rotate90)
            )
        }
    }
}

@Composable
private fun ExpressiveMorphPrimaryButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    height: Dp = 54.dp
) {
    val cs = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (pressed && enabled) 16.dp else 28.dp,
        animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 0.50f, stiffness = 380f),
        label = "primary_btn_corner"
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(corner),
        color = if (enabled) containerColor else cs.surfaceContainerHighest,
        contentColor = if (enabled) contentColor else cs.onSurfaceVariant,
        modifier = modifier
            .heightIn(min = height)
            .expressivePress(interaction, pressedScale = if (enabled) 0.96f else 1f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun connectedOptionShape(index: Int, totalCount: Int): Shape {
    return when {
        totalCount <= 1 -> RoundedCornerShape(24.dp)
        index == 0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
        index == totalCount - 1 -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
        else -> RoundedCornerShape(6.dp)
    }
}

@Composable
private fun expressiveFilledFieldColors(): TextFieldColors {
    val cs = MaterialTheme.colorScheme
    return TextFieldDefaults.colors(
        focusedTextColor = cs.onSurface,
        unfocusedTextColor = cs.onSurface,
        focusedContainerColor = cs.surfaceContainerHigh,
        unfocusedContainerColor = cs.surfaceContainerHigh,
        disabledContainerColor = cs.surfaceContainerHigh.copy(alpha = 0.6f),
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        focusedLabelColor = cs.primary,
        unfocusedLabelColor = cs.onSurfaceVariant,
        focusedPlaceholderColor = cs.onSurfaceVariant.copy(alpha = 0.7f),
        unfocusedPlaceholderColor = cs.onSurfaceVariant.copy(alpha = 0.7f),
        cursorColor = cs.primary
    )
}

@Composable
private fun ExpressiveDragHandle(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .padding(top = 12.dp, bottom = 10.dp)
            .size(width = 40.dp, height = 4.dp)
            .clip(CircleShape)
            .background(cs.onSurfaceVariant.copy(alpha = 0.35f))
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListOptionsBottomSheet(
    listName: String,
    canDelete: Boolean,
    animationsEnabled: Boolean,
    onDuplicate: () -> Unit,
    onRename: () -> Unit,
    onBudget: () -> Unit,
    onNewList: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalAlcanciaHaptics.current

    data class OptionEntry(
        val icon: ImageVector,
        val label: String,
        val containerColor: Color,
        val contentColor: Color,
        val gesture: IconGesture,
        val action: () -> Unit
    )

    val options = buildList {
        add(
            OptionEntry(
                icon = Icons.Default.ContentCopy,
                label = stringResource(R.string.shopping_opt_duplicate_list),
                containerColor = cs.surfaceContainerHigh,
                contentColor = cs.onSurface,
                gesture = IconGesture.Pop,
                action = onDuplicate
            )
        )
        add(
            OptionEntry(
                icon = Icons.Default.Edit,
                label = stringResource(R.string.shopping_rename_list_title),
                containerColor = cs.surfaceContainerHigh,
                contentColor = cs.onSurface,
                gesture = IconGesture.Tilt,
                action = onRename
            )
        )
        // Icono de billetera solicitado para "Presupuesto de la lista"
        add(
            OptionEntry(
                icon = Icons.Default.AccountBalanceWallet,
                label = stringResource(R.string.shopping_opt_budget),
                containerColor = cs.surfaceContainerHigh,
                contentColor = cs.onSurface,
                gesture = IconGesture.Pop,
                action = onBudget
            )
        )
        add(
            OptionEntry(
                icon = Icons.Default.Add,
                label = stringResource(R.string.shopping_opt_new_list),
                containerColor = cs.surfaceContainerHigh,
                contentColor = cs.onSurface,
                gesture = IconGesture.Rotate90,
                action = onNewList
            )
        )
        if (canDelete) {
            add(
                OptionEntry(
                    icon = Icons.Default.Delete,
                    label = stringResource(R.string.shopping_opt_delete_list),
                    containerColor = cs.errorContainer,
                    contentColor = cs.onErrorContainer,
                    gesture = IconGesture.Shake,
                    action = onDelete
                )
            )
        }
    }

    AlcanciaModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = cs.surfaceContainerLow,
        contentColor = cs.onSurface,
        dragHandle = { ExpressiveDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = listName.ifBlank { stringResource(R.string.shopping_options_desc) },
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
            )

            options.forEachIndexed { index, option ->
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        haptics.tick()
                        option.action()
                    },
                    interactionSource = interaction,
                    shape = connectedOptionShape(index, options.size),
                    color = option.containerColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .expressivePress(interaction, pressedScale = if (animationsEnabled) 0.98f else 1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = option.icon,
                            contentDescription = null,
                            tint = option.contentColor,
                            modifier = Modifier
                                .size(22.dp)
                                .iconGesture(interaction, option.gesture)
                        )
                        Text(
                            text = option.label,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = option.contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Hoja inferior "Añadir producto" que se expande (morph) desde el botón "+" flotante.
 * Usa TextField relleno de esquinas muy redondeadas para corregir el recorte/solapamiento de "Cant.".
 */
@Composable
private fun AddProductMorphBottomSheet(
    originBounds: Rect?,
    currencySymbol: String,
    productSuggestions: List<String>,
    animationsEnabled: Boolean,
    onLookupLastPrice: suspend (String) -> Double?,
    onDismissFinished: () -> Unit,
    onAdd: (name: String, qty: Double, price: Double) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var newProductName by remember { mutableStateOf("") }
    var newProductQty by remember { mutableStateOf("1") }
    var newProductPrice by remember { mutableStateOf("") }

    val matchingSuggestions = remember(newProductName, productSuggestions) {
        if (newProductName.isBlank()) {
            productSuggestions.take(4)
        } else {
            productSuggestions.filter { it.contains(newProductName, ignoreCase = true) }.take(4)
        }
    }

    ExpressiveOriginDialog(
        visible = true,
        originBounds = originBounds,
        scrimColor = cs.scrim.copy(alpha = 0.45f),
        onDismissRequest = {},
        onDismissFinished = onDismissFinished,
        contentAlignment = Alignment.BottomCenter,
        contentPadding = 0.dp,
        clipShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) { _, requestClose ->
        Surface(
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = cs.surfaceContainerLow,
            contentColor = cs.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ExpressiveDragHandle()

                Text(
                    text = stringResource(R.string.shopping_add_product_desc),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = cs.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 14.dp)
                )

                TextField(
                    value = newProductName,
                    onValueChange = { input ->
                        newProductName = input
                        scope.launch {
                            val lastPrice = onLookupLastPrice(input)
                            if (lastPrice != null && lastPrice > 0.0 && newProductPrice.isBlank()) {
                                newProductPrice = if (lastPrice % 1.0 == 0.0) lastPrice.toInt().toString() else lastPrice.toString()
                            }
                        }
                    },
                    label = { Text(stringResource(R.string.shopping_product_label)) },
                    shape = RoundedCornerShape(20.dp),
                    singleLine = true,
                    colors = expressiveFilledFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_name_input")
                )

                if (matchingSuggestions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (suggestion in matchingSuggestions) {
                            FilterChip(
                                selected = false,
                                onClick = {
                                    newProductName = suggestion
                                    scope.launch {
                                        val lastPrice = onLookupLastPrice(suggestion)
                                        if (lastPrice != null && lastPrice > 0.0) {
                                            newProductPrice = if (lastPrice % 1.0 == 0.0) lastPrice.toInt().toString() else lastPrice.toString()
                                        }
                                    }
                                },
                                label = {
                                    Text(
                                        text = suggestion,
                                        fontSize = 12.sp,
                                        color = cs.onSurface
                                    )
                                },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = cs.surfaceContainerHigh,
                                    labelColor = cs.onSurface
                                ),
                                border = null
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = newProductQty,
                        onValueChange = { newProductQty = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text(stringResource(R.string.shopping_qty_short), maxLines = 1) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(20.dp),
                        singleLine = true,
                        colors = expressiveFilledFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("product_qty_input")
                    )

                    TextField(
                        value = newProductPrice,
                        onValueChange = { newProductPrice = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text(stringResource(R.string.shopping_unit_price_short), maxLines = 1) },
                        placeholder = { Text("0.00") },
                        prefix = { Text(currencySymbol, color = cs.onSurfaceVariant) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(20.dp),
                        singleLine = true,
                        colors = expressiveFilledFieldColors(),
                        modifier = Modifier
                            .weight(1.35f)
                            .testTag("product_price_input")
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                ExpressiveMorphPrimaryButton(
                    label = stringResource(R.string.shopping_add_action),
                    containerColor = cs.primary,
                    contentColor = cs.onPrimary,
                    enabled = newProductName.isNotBlank(),
                    animationsEnabled = animationsEnabled,
                    onClick = {
                        if (newProductName.isNotBlank()) {
                            val qty = newProductQty.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
                            val price = newProductPrice.toDoubleOrNull() ?: 0.0
                            onAdd(newProductName.trim(), qty, price)
                            requestClose()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_item_btn")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewListBottomSheet(
    currencySymbol: String,
    animationsEnabled: Boolean,
    onDismiss: () -> Unit,
    onCreate: (name: String, budget: Double?) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var listNameInput by remember { mutableStateOf("") }
    var listBudgetInput by remember { mutableStateOf("") }

    AlcanciaModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = cs.surfaceContainerLow,
        contentColor = cs.onSurface,
        dragHandle = { ExpressiveDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.shopping_new_list_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = cs.onSurface,
                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
            )

            TextField(
                value = listNameInput,
                onValueChange = { listNameInput = it },
                label = { Text(stringResource(R.string.shopping_list_name_label)) },
                placeholder = { Text(stringResource(R.string.shopping_list_name_placeholder)) },
                shape = RoundedCornerShape(20.dp),
                singleLine = true,
                colors = expressiveFilledFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            TextField(
                value = listBudgetInput,
                onValueChange = { listBudgetInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(stringResource(R.string.shopping_budget_optional_fmt, currencySymbol)) },
                placeholder = { Text(stringResource(R.string.shopping_budget_placeholder)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(20.dp),
                singleLine = true,
                colors = expressiveFilledFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            ExpressiveMorphPrimaryButton(
                label = stringResource(R.string.shopping_create_list),
                containerColor = cs.primary,
                contentColor = cs.onPrimary,
                enabled = listNameInput.isNotBlank(),
                animationsEnabled = animationsEnabled,
                onClick = {
                    if (listNameInput.isNotBlank()) {
                        val budget = listBudgetInput.toDoubleOrNull()?.takeIf { it > 0.0 }
                        onCreate(listNameInput.trim(), budget)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.action_cancel), color = cs.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RenameListBottomSheet(
    currentName: String,
    animationsEnabled: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var renameInput by remember(currentName) { mutableStateOf(currentName) }

    AlcanciaModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = cs.surfaceContainerLow,
        contentColor = cs.onSurface,
        dragHandle = { ExpressiveDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.shopping_rename_list_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = cs.onSurface,
                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
            )

            TextField(
                value = renameInput,
                onValueChange = { renameInput = it },
                label = { Text(stringResource(R.string.shopping_name_label)) },
                shape = RoundedCornerShape(20.dp),
                singleLine = true,
                colors = expressiveFilledFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            ExpressiveMorphPrimaryButton(
                label = stringResource(R.string.action_save),
                containerColor = cs.primary,
                contentColor = cs.onPrimary,
                enabled = renameInput.isNotBlank(),
                animationsEnabled = animationsEnabled,
                onClick = {
                    if (renameInput.isNotBlank()) {
                        onSave(renameInput.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.action_cancel), color = cs.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListBudgetBottomSheet(
    currentBudget: Double?,
    currencySymbol: String,
    animationsEnabled: Boolean,
    onDismiss: () -> Unit,
    onSave: (Double?) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val alcanciaHaptics = LocalAlcanciaHaptics.current
    val numberFont = LocalNumberFontFamily.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val hasExistingBudget = currentBudget != null && currentBudget > 0.0
    var amountString by remember {
        mutableStateOf(
            if (hasExistingBudget) {
                val b = currentBudget!!
                if (b % 1.0 == 0.0) b.toLong().toString() else b.toString()
            } else {
                "0"
            }
        )
    }

    AlcanciaModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = cs.surfaceContainerLow,
        contentColor = cs.onSurface,
        dragHandle = { ExpressiveDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(cs.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = cs.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.shopping_opt_budget),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = cs.onSurface
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.shopping_budget_sheet_subtitle),
                fontSize = 13.sp,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            RollingCounterText(
                formattedText = "$currencySymbol$amountString",
                numericValue = amountString.toDoubleOrNull(),
                animationsEnabled = animationsEnabled,
                color = cs.onSurface,
                minFontSizeSp = 22f,
                style = TextStyle(
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = numberFont,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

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
                                targetValue = if (keyPressed) 12.dp else 22.dp,
                                animationSpec = if (!animationsEnabled) snap() else spring(dampingRatio = 0.50f, stiffness = 420f),
                                label = "budget_key_corner"
                            )

                            Surface(
                                onClick = {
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
                                interactionSource = keyInteraction,
                                shape = RoundedCornerShape(keyCorner),
                                color = if (key == "DEL") cs.surfaceContainerHighest else cs.surfaceContainerHigh,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .expressivePress(keyInteraction, pressedScale = 0.92f)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (key == "DEL") {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = stringResource(R.string.action_delete),
                                            tint = cs.onSurface,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Text(
                                            text = key,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = numberFont,
                                            color = cs.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ExpressiveMorphPrimaryButton(
                label = stringResource(R.string.action_save),
                containerColor = cs.primary,
                contentColor = cs.onPrimary,
                animationsEnabled = animationsEnabled,
                onClick = {
                    val parsed = amountString.toDoubleOrNull() ?: 0.0
                    onSave(if (parsed > 0.0) parsed else null)
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (hasExistingBudget) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = { onSave(null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.shopping_remove_budget),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListSelectorBottomSheet(
    shoppingLists: List<ShoppingListEntity>,
    currentListId: Long?,
    itemCounts: Map<Long, Int>,
    animationsEnabled: Boolean,
    onDismiss: () -> Unit,
    onSelectList: (Long) -> Unit,
    onNewList: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalAlcanciaHaptics.current

    AlcanciaModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = cs.surfaceContainerLow,
        contentColor = cs.onSurface,
        dragHandle = { ExpressiveDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = stringResource(R.string.shopping_select_list_desc),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = cs.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
            )

            shoppingLists.forEachIndexed { index, list ->
                val isSelected = list.id == currentListId
                val count = itemCounts[list.id] ?: 0
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        haptics.tick()
                        onSelectList(list.id)
                    },
                    interactionSource = interaction,
                    shape = connectedOptionShape(index, shoppingLists.size),
                    color = if (isSelected) cs.primaryContainer else cs.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .expressivePress(interaction, pressedScale = if (animationsEnabled) 0.98f else 1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = list.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) cs.onPrimaryContainer else cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = pluralStringResource(R.plurals.shopping_item_count, count, count),
                                fontSize = 12.sp,
                                color = if (isSelected) cs.onPrimaryContainer.copy(alpha = 0.80f) else cs.onSurfaceVariant
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = stringResource(R.string.shopping_active_list_desc),
                                tint = cs.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ExpressiveMorphPrimaryButton(
                label = stringResource(R.string.shopping_opt_new_list),
                icon = Icons.Default.Add,
                containerColor = cs.primary,
                contentColor = cs.onPrimary,
                animationsEnabled = animationsEnabled,
                onClick = onNewList,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun EditShoppingItemDialog(
    item: ShoppingItemEntity,
    currencySymbol: String,
    palette: InicioPalette.Colors,
    onDismiss: () -> Unit,
    onSave: (name: String, qty: Double, price: Double) -> Unit
) {
    var name by remember { mutableStateOf(item.name) }
    var qtyStr by remember { mutableStateOf(if (item.quantity % 1.0 == 0.0) item.quantity.toInt().toString() else item.quantity.toString()) }
    var priceStr by remember { mutableStateOf(if (item.unitPrice % 1.0 == 0.0) item.unitPrice.toInt().toString() else item.unitPrice.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.s1,
        titleContentColor = palette.t1,
        textContentColor = palette.t2,
        title = { Text(stringResource(R.string.shopping_edit_item_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.shopping_product_label)) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = palette.t1,
                        unfocusedTextColor = palette.t1,
                        focusedBorderColor = palette.brand,
                        unfocusedBorderColor = palette.s3,
                        focusedLabelColor = palette.accent,
                        unfocusedLabelColor = palette.t2
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = qtyStr,
                    onValueChange = { qtyStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(stringResource(R.string.shopping_qty_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = palette.t1,
                        unfocusedTextColor = palette.t1,
                        focusedBorderColor = palette.brand,
                        unfocusedBorderColor = palette.s3,
                        focusedLabelColor = palette.accent,
                        unfocusedLabelColor = palette.t2
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(stringResource(R.string.shopping_unit_price_fmt, currencySymbol)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = palette.t1,
                        unfocusedTextColor = palette.t1,
                        focusedBorderColor = palette.brand,
                        unfocusedBorderColor = palette.s3,
                        focusedLabelColor = palette.accent,
                        unfocusedLabelColor = palette.t2
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val q = qtyStr.toDoubleOrNull() ?: item.quantity
                    val p = priceStr.toDoubleOrNull() ?: item.unitPrice
                    if (name.isNotBlank()) {
                        onSave(name.trim(), q, p)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.brand, contentColor = palette.onBrand)
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = palette.t2)
            }
        }
    )
}

private fun shareListAsText(
    context: android.content.Context,
    list: ShoppingListEntity,
    items: List<ShoppingItemEntity>,
    total: Double,
    currencySymbol: String
) {
    val sb = StringBuilder()
    sb.append(context.getString(R.string.shopping_share_header_fmt, list.name))

    val pending = items.filter { !it.isPurchased }
    if (pending.isNotEmpty()) {
        sb.append(context.getString(R.string.shopping_share_pending))
        for (item in pending) {
            val qty = if (item.quantity % 1.0 == 0.0) item.quantity.toInt().toString() else item.quantity.toString()
            val price = CurrencyUtils.formatAmount(item.unitPrice, currencySymbol)
            val sub = CurrencyUtils.formatAmount(item.subtotal, currencySymbol)
            sb.append("  [ ] ${item.name} ($qty × $price = $sub)\n")
        }
        sb.append("\n")
    }

    val purchased = items.filter { it.isPurchased }
    if (purchased.isNotEmpty()) {
        sb.append(context.getString(R.string.shopping_share_purchased))
        for (item in purchased) {
            val qty = if (item.quantity % 1.0 == 0.0) item.quantity.toInt().toString() else item.quantity.toString()
            val sub = CurrencyUtils.formatAmount(item.subtotal, currencySymbol)
            sb.append("  [x] ${item.name} ($qty = $sub)\n")
        }
        sb.append("\n")
    }

    sb.append(context.getString(R.string.shopping_share_total_fmt, CurrencyUtils.formatAmount(total, currencySymbol)))
    if (list.budget != null && list.budget > 0) {
        sb.append(context.getString(R.string.shopping_share_budget_fmt, CurrencyUtils.formatAmount(list.budget, currencySymbol)))
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.shopping_share_subject_fmt, list.name))
        putExtra(Intent.EXTRA_TEXT, sb.toString())
    }
    val chooser = Intent.createChooser(intent, context.getString(R.string.shopping_share_chooser))
    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(chooser)
}
