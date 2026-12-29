package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.SettingsRepository
import com.example.data.security.AppPreferences
import com.example.ui.screens.AjustesScreen
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.AssistantChatScreen
import com.example.ui.screens.ComprasScreen
import com.example.ui.screens.InicioPalette
import com.example.ui.screens.InicioScreen
import com.example.ui.screens.MetasScreen
import com.example.ui.screens.resolveInicioPalette
import com.example.ui.components.ExpressiveMotion
import com.example.ui.components.expressiveContrastTextColor
import com.example.ui.components.expressivePress
import com.example.ui.components.rememberSystemAnimationsEnabled
import com.example.ui.theme.AlcanciaTheme
import com.example.ui.viewmodel.AlcanciaViewModel
import com.example.ui.viewmodel.AppTab
import com.example.util.LocalAlcanciaHaptics

class MainActivity : ComponentActivity() {
    private val viewModel: AlcanciaViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        val savedLanguage = AppPreferences.getAppLanguage(newBase)
        AppPreferences.applyDefaultLocale(savedLanguage)
        super.attachBaseContext(newBase)
        val locale = AppPreferences.localeFor(savedLanguage)
        val overrideConfig = android.content.res.Configuration().apply {
            setLocale(locale)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                setLocales(android.os.LocaleList(locale))
            }
        }
        applyOverrideConfiguration(overrideConfig)
    }

    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        setContent {
            val initialSettings = remember { SettingsRepository.getCachedSettings(applicationContext) }
            val settings by viewModel.settingsState.collectAsStateWithLifecycle(initialValue = initialSettings)
            val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
            val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
            val isAssistantChatOpen by viewModel.isAssistantChatOpen.collectAsStateWithLifecycle()

            val localizedContext = remember(appLanguage, this) {
                AppPreferences.createLocalizedContext(this, appLanguage)
            }

            // Lock state: require authentication if fingerprint or PIN is enabled
            val isSecurityEnabled = settings.isFingerprintEnabled || (settings.isPinEnabled && settings.pinCode.isNotEmpty())
            val isUnlockedState by viewModel.isUnlocked.collectAsStateWithLifecycle()
            val isRelocked by viewModel.isRelocked.collectAsStateWithLifecycle()
            val isUnlocked = isUnlockedState ?: !isSecurityEnabled

            LaunchedEffect(Unit) {
                viewModel.initUnlockedIfNeeded(!isSecurityEnabled)
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedContext.resources.configuration,
                LocalActivityResultRegistryOwner provides this@MainActivity,
                LocalOnBackPressedDispatcherOwner provides this@MainActivity
            ) {
                AlcanciaTheme(settings = settings) {
                    val palette = resolveInicioPalette(settings)

                    if (isSecurityEnabled && !isUnlocked) {
                        AppLockScreen(
                            settings = settings,
                            viewModel = viewModel,
                            onUnlock = { viewModel.setUnlocked(true) }
                        )
                    } else {
                        if (isAssistantChatOpen) {
                            AssistantChatScreen(
                                viewModel = viewModel,
                                onDismiss = { viewModel.closeAssistantChat() }
                            )
                        } else {
                            var isMetasDetailOpen by remember { mutableStateOf(false) }
                            LaunchedEffect(currentTab) {
                                if (currentTab != AppTab.METAS) {
                                    isMetasDetailOpen = false
                                }
                            }
                            val showBottomBar = !(currentTab == AppTab.METAS && isMetasDetailOpen)
                            val bottomBarAnimEnabled = rememberSystemAnimationsEnabled()

                            // If on secondary tab, back press returns to Inicio (only when Metas detail isn't handling back)
                            BackHandler(enabled = currentTab != AppTab.INICIO && !isMetasDetailOpen) {
                                viewModel.selectTab(AppTab.INICIO)
                            }

                            // Floating layout: screen content extends completely to the bottom edge-to-edge
                            // and the capsule floats cleanly on top with NO background behind it
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(palette.bg)
                            ) {
                                when (currentTab) {
                                    AppTab.INICIO -> InicioScreen(viewModel = viewModel)
                                    AppTab.METAS -> MetasScreen(
                                        viewModel = viewModel,
                                        onDetailVisibilityChanged = { isMetasDetailOpen = it }
                                    )
                                    AppTab.COMPRAS -> ComprasScreen(viewModel = viewModel)
                                    AppTab.AJUSTES -> AjustesScreen(viewModel = viewModel)
                                }

                                // Bottom gradient scrim so scrolling content fades cleanly behind capsule and gesture bar
                                AnimatedVisibility(
                                    visible = showBottomBar,
                                    enter = if (!bottomBarAnimEnabled) EnterTransition.None else fadeIn(tween(160)),
                                    exit = if (!bottomBarAnimEnabled) ExitTransition.None else fadeOut(tween(120)),
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        palette.bg.copy(alpha = 0f),
                                                        palette.bg
                                                    )
                                                )
                                            )
                                            .navigationBarsPadding()
                                            .height(BottomNavMetrics.NavBarTotalOffset + 24.dp)
                                    )
                                }

                                // Floating bottom navigation capsule overlay
                                AnimatedVisibility(
                                    visible = showBottomBar,
                                    enter = if (!bottomBarAnimEnabled) EnterTransition.None else fadeIn(tween(160)),
                                    exit = if (!bottomBarAnimEnabled) ExitTransition.None else fadeOut(tween(120)),
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                ) {
                                    AlcanciaBottomNavigation(
                                        currentTab = currentTab,
                                        palette = palette,
                                        onTabSelected = { viewModel.selectTab(it) },
                                        onTabRetapped = { viewModel.onTabTapped(it) }
                                    )
                                }
                            }
                        }

                        if (isSecurityEnabled && isRelocked) {
                            Dialog(
                                onDismissRequest = {},
                                properties = DialogProperties(
                                    dismissOnBackPress = false,
                                    dismissOnClickOutside = false,
                                    usePlatformDefaultWidth = false,
                                    decorFitsSystemWindows = false
                                )
                            ) {
                                CompositionLocalProvider(
                                    LocalContext provides localizedContext,
                                    LocalConfiguration provides localizedContext.resources.configuration
                                ) {
                                    AppLockScreen(
                                        settings = settings,
                                        viewModel = viewModel,
                                        onUnlock = { viewModel.clearRelock() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val cachedSettings = SettingsRepository.getCachedSettings(applicationContext)
        val isSecurityEnabled = cachedSettings.isFingerprintEnabled ||
            (cachedSettings.isPinEnabled && cachedSettings.pinCode.isNotEmpty())
        viewModel.onAppStarted(isSecurityEnabled)
    }

    override fun onStop() {
        if (!isChangingConfigurations) {
            viewModel.onAppStopped()
        }
        super.onStop()
    }
}

object BottomNavMetrics {
    val NavBarCapsuleHeight = 64.dp
    val NavBarBottomSpacing = 10.dp
    val NavBarTotalOffset = NavBarCapsuleHeight + NavBarBottomSpacing
}

private const val NAV_ACTIVE_WEIGHT = 1.9f
private const val NAV_INACTIVE_WEIGHT = 1f

private fun navSegmentIndexForX(
    x: Float,
    width: Float,
    activeIndex: Int,
    tabCount: Int
): Int {
    val safeWidth = width.coerceAtLeast(1f)
    val clampedX = x.coerceIn(0f, safeWidth)
    val totalWeight = NAV_ACTIVE_WEIGHT + NAV_INACTIVE_WEIGHT * (tabCount - 1)
    var cursor = 0f
    for (i in 0 until tabCount) {
        val w = if (i == activeIndex) NAV_ACTIVE_WEIGHT else NAV_INACTIVE_WEIGHT
        cursor += (w / totalWeight) * safeWidth
        if (clampedX <= cursor) return i
    }
    return (tabCount - 1).coerceAtLeast(0)
}

@Composable
fun AlcanciaBottomNavigation(
    currentTab: AppTab,
    palette: InicioPalette.Colors,
    onTabSelected: (AppTab) -> Unit,
    onTabRetapped: (AppTab) -> Unit = onTabSelected,
    modifier: Modifier = Modifier
) {
    val haptics = LocalAlcanciaHaptics.current
    val tabs = remember {
        listOf(AppTab.INICIO, AppTab.METAS, AppTab.COMPRAS, AppTab.AJUSTES)
    }
    val currentTabState by rememberUpdatedState(currentTab)
    val onTabSelectedState by rememberUpdatedState(onTabSelected)
    val hapticsState by rememberUpdatedState(haptics)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = 20.dp,
                end = 20.dp,
                bottom = BottomNavMetrics.NavBarBottomSpacing
            )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(BottomNavMetrics.NavBarCapsuleHeight),
            shape = RoundedCornerShape(32.dp),
            color = palette.s1,
            border = BorderStroke(1.dp, palette.s3),
            tonalElevation = 0.dp,
            shadowElevation = 8.dp
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp)
                    .pointerInput(Unit) {
                        var lastIndex = -1
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                val currentIdx = tabs.indexOf(currentTabState).coerceAtLeast(0)
                                val idx = navSegmentIndexForX(
                                    x = offset.x,
                                    width = size.width.toFloat(),
                                    activeIndex = currentIdx,
                                    tabCount = tabs.size
                                )
                                lastIndex = currentIdx
                                if (idx != lastIndex) {
                                    lastIndex = idx
                                    hapticsState.tick()
                                    onTabSelectedState(tabs[idx])
                                }
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val currentIdx = tabs.indexOf(currentTabState).coerceAtLeast(0)
                                val idx = navSegmentIndexForX(
                                    x = change.position.x,
                                    width = size.width.toFloat(),
                                    activeIndex = currentIdx,
                                    tabCount = tabs.size
                                )
                                if (idx != lastIndex) {
                                    lastIndex = idx
                                    hapticsState.tick()
                                    onTabSelectedState(tabs[idx])
                                }
                            },
                            onDragEnd = { lastIndex = -1 },
                            onDragCancel = { lastIndex = -1 }
                        )
                    }
            ) {
                val animationsEnabled = rememberSystemAnimationsEnabled()
                val activeIndex = tabs.indexOf(currentTab).coerceAtLeast(0)
                val totalWeight = NAV_ACTIVE_WEIGHT + NAV_INACTIVE_WEIGHT * (tabs.size - 1)
                val unitWidth = maxWidth / totalWeight

                val targetPillWidth = (unitWidth * NAV_ACTIVE_WEIGHT).coerceAtLeast(88.dp).coerceAtMost(maxWidth)
                val maxPillOffsetX = (maxWidth - targetPillWidth).coerceAtLeast(0.dp)
                val targetPillOffsetX = (unitWidth * NAV_INACTIVE_WEIGHT * activeIndex).coerceIn(0.dp, maxPillOffsetX)
                val indicatorHeight = 48.dp

                val pillSpec = if (!animationsEnabled) {
                    snap<androidx.compose.ui.unit.Dp>()
                } else {
                    spring(dampingRatio = 0.80f, stiffness = 320f)
                }
                val tabWeightSpec = if (!animationsEnabled) {
                    snap<Float>()
                } else {
                    spring(dampingRatio = 0.80f, stiffness = 320f)
                }
                val indicatorOffsetX by animateDpAsState(
                    targetValue = targetPillOffsetX,
                    animationSpec = pillSpec,
                    label = "nav_pill_offset"
                )
                val indicatorWidth by animateDpAsState(
                    targetValue = targetPillWidth,
                    animationSpec = pillSpec,
                    label = "nav_pill_width"
                )
                val pillBounce = remember { Animatable(1f) }
                LaunchedEffect(activeIndex, animationsEnabled) {
                    if (!animationsEnabled) {
                        pillBounce.snapTo(1f)
                        return@LaunchedEffect
                    }
                    pillBounce.snapTo(0.955f)
                    pillBounce.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(dampingRatio = 0.52f, stiffness = 380f)
                    )
                }

                val pillColor = palette.brand
                val activeContentColor = expressiveContrastTextColor(
                    background = pillColor,
                    preferred = palette.onBrand
                )

                val clampedIndicatorWidth = indicatorWidth.coerceIn(0.dp, maxWidth)
                val clampedIndicatorOffsetX = indicatorOffsetX.coerceIn(
                    0.dp,
                    (maxWidth - clampedIndicatorWidth).coerceAtLeast(0.dp)
                )

                // Traveling expandable active pill behind the 4 tab items
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = clampedIndicatorOffsetX)
                        .graphicsLayer {
                            scaleX = (1f + (1f - pillBounce.value) * 0.20f).coerceIn(0.98f, 1.02f)
                            scaleY = pillBounce.value.coerceIn(0.94f, 1.04f)
                        }
                        .size(width = clampedIndicatorWidth, height = indicatorHeight)
                        .clip(RoundedCornerShape(24.dp))
                        .background(pillColor)
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val items = listOf(
                        Triple(AppTab.INICIO, stringResource(R.string.nav_home) to "tab_inicio", Icons.Filled.Savings to Icons.Outlined.Savings),
                        Triple(AppTab.METAS, stringResource(R.string.nav_goals) to "tab_metas", Icons.Filled.Flag to Icons.Outlined.Flag),
                        Triple(AppTab.COMPRAS, stringResource(R.string.nav_shopping) to "tab_compras", Icons.Filled.ShoppingCart to Icons.Outlined.ShoppingCart),
                        Triple(AppTab.AJUSTES, stringResource(R.string.nav_settings) to "tab_ajustes", Icons.Filled.Settings to Icons.Outlined.Settings)
                    )
                    for ((tab, labelAndTag, icons) in items) {
                        val (label, tag) = labelAndTag
                        val (selectedIcon, unselectedIcon) = icons
                        val isSelected = currentTab == tab
                        val tabWeight by animateFloatAsState(
                            targetValue = if (isSelected) NAV_ACTIVE_WEIGHT else NAV_INACTIVE_WEIGHT,
                            animationSpec = tabWeightSpec,
                            label = "nav_tab_weight_$tag"
                        )
                        Box(
                            modifier = Modifier
                                .weight(tabWeight)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            BottomNavPillItem(
                                label = label,
                                selected = isSelected,
                                selectedIcon = selectedIcon,
                                unselectedIcon = unselectedIcon,
                                activeContentColor = activeContentColor,
                                inactiveContentColor = palette.inactiveBlueGray,
                                animationsEnabled = animationsEnabled,
                                onClick = {
                                    haptics.tick()
                                    if (currentTab != tab) {
                                        onTabSelected(tab)
                                    } else {
                                        onTabRetapped(tab)
                                    }
                                },
                                modifier = Modifier.testTag(tag)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomNavPillItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    activeContentColor: Color,
    inactiveContentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    animationsEnabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val tint by animateColorAsState(
        targetValue = if (selected) activeContentColor else inactiveContentColor,
        animationSpec = if (!animationsEnabled) {
            snap()
        } else {
            spring(dampingRatio = 1f, stiffness = 420f)
        },
        label = "nav_icon_tint"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .expressivePress(interactionSource, pressedScale = 0.90f)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        AnimatedVisibility(
            visible = selected,
            enter = if (!animationsEnabled) {
                EnterTransition.None
            } else {
                fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)) +
                    expandHorizontally(
                        expandFrom = Alignment.Start,
                        animationSpec = spring(
                            dampingRatio = 0.72f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
            },
            exit = if (!animationsEnabled) {
                ExitTransition.None
            } else {
                fadeOut(animationSpec = spring(stiffness = Spring.StiffnessHigh)) +
                    shrinkHorizontally(
                        shrinkTowards = Alignment.Start,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium)
                    )
            }
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}


