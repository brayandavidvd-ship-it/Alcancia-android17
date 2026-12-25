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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
                            // If on secondary tab, back press returns to Inicio
                            BackHandler(enabled = currentTab != AppTab.INICIO) {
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
                                    AppTab.METAS -> MetasScreen(viewModel = viewModel)
                                    AppTab.COMPRAS -> ComprasScreen(viewModel = viewModel)
                                    AppTab.AJUSTES -> AjustesScreen(viewModel = viewModel)
                                }

                                // Floating bottom navigation capsule overlay
                                AlcanciaBottomNavigation(
                                    currentTab = currentTab,
                                    palette = palette,
                                    onTabSelected = { viewModel.selectTab(it) },
                                    onTabRetapped = { viewModel.onTabTapped(it) },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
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
                                val width = size.width.toFloat().coerceAtLeast(1f)
                                val idx = ((offset.x / width) * tabs.size).toInt().coerceIn(0, tabs.lastIndex)
                                lastIndex = tabs.indexOf(currentTabState).coerceAtLeast(0)
                                if (idx != lastIndex) {
                                    lastIndex = idx
                                    hapticsState.tick()
                                    onTabSelectedState(tabs[idx])
                                }
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val width = size.width.toFloat().coerceAtLeast(1f)
                                val idx = ((change.position.x / width) * tabs.size).toInt().coerceIn(0, tabs.lastIndex)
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
                val activeIndex = tabs.indexOf(currentTab).coerceAtLeast(0)
                val segmentWidth = maxWidth / tabs.size
                val indicatorWidth = minOf(60.dp, segmentWidth - 6.dp).coerceAtLeast(48.dp)
                val indicatorHeight = 48.dp
                val targetOffsetX = (segmentWidth * activeIndex) + (segmentWidth - indicatorWidth) / 2
                val indicatorOffsetX by animateDpAsState(
                    targetValue = targetOffsetX,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "nav_pill_offset"
                )

                // Floating active oval indicator sliding smoothly behind the 4 icons
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = indicatorOffsetX)
                        .size(width = indicatorWidth, height = indicatorHeight)
                        .clip(RoundedCornerShape(24.dp))
                        .background(palette.navPillActive)
                        .border(
                            width = 1.dp,
                            color = palette.ahorro.copy(alpha = 0.30f),
                            shape = RoundedCornerShape(24.dp)
                        )
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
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
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            BottomNavPillItem(
                                label = label,
                                selected = currentTab == tab,
                                selectedIcon = selectedIcon,
                                unselectedIcon = unselectedIcon,
                                palette = palette,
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
    palette: InicioPalette.Colors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint by animateColorAsState(
        targetValue = if (selected) palette.accent else palette.inactiveBlueGray,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_icon_tint"
    )
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .size(width = 60.dp, height = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    }
}

