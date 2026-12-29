package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.db.AppDatabase
import com.example.data.model.AppSettingsEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.GoalEntity
import com.example.data.model.ShoppingItemEntity
import com.example.data.model.ShoppingListEntity
import com.example.data.model.TransactionEntity
import com.example.data.repository.BackupData
import com.example.data.repository.BackupManager
import com.example.data.repository.BackupSummary
import com.example.data.repository.FinanceRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.ShoppingRepository
import com.example.data.security.AiProvider
import com.example.data.security.AppPreferences
import com.example.data.service.CloudAiService
import com.example.ui.theme.QuickThemeOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import org.json.JSONObject
import org.json.JSONArray
import com.example.data.security.SecureStorage
import com.example.data.service.GeminiService
import com.example.data.service.GeminiMessage
import com.example.data.service.GeminiTurnResult
import com.example.data.service.GeminiFunctionCallItem
import com.example.data.service.GeminiHistorySanitizer
import com.example.ui.components.CurrencyUtils
import com.example.ui.model.ChatMessage
import com.example.ui.model.ChatActionProposal
import kotlin.math.ceil
import kotlin.math.max
import com.example.ui.model.MessageSender
import com.example.ui.model.ActionStatus
import com.example.util.LocaleDateHelper

data class YearMonthSummary(
    val monthIndex: Int, // 0..11
    val income: Double = 0.0,
    val expense: Double = 0.0,
    val hasMovements: Boolean = false
)

enum class AppTab {
    INICIO,
    METAS,
    COMPRAS,
    AJUSTES
}

data class CategorySpent(
    val category: CategoryEntity,
    val spent: Double,
    val percentageOfTotal: Float,
    val budgetLimit: Double?,
    val isLimitExceeded: Boolean
)

data class DayGroupedTransactions(
    val dayLabel: String,
    val dateMillis: Long,
    val transactions: List<TransactionEntity>
)

data class GoalWithProgress(
    val goal: GoalEntity,
    val savedAmount: Double,
    val progress: Float,
    val isCompleted: Boolean,
    val recommendedMonthlySaving: Double? = null
)

data class MonthlyFinanceComparison(
    val monthLabel: String,
    val income: Double,
    val expense: Double,
    val savings: Double
)

class AlcanciaViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val financeRepository = FinanceRepository(database.transactionDao(), database.categoryDao(), database.goalDao())
    private val shoppingRepository = ShoppingRepository(database.shoppingDao())
    private val settingsRepository = SettingsRepository(database.settingsDao(), application.applicationContext)
    private val backupManager = BackupManager(application, database)
    private val prefs = application.getSharedPreferences("alcancia_ui_prefs", Context.MODE_PRIVATE)

    private val _lastBackupDate = MutableStateFlow(backupManager.getLastBackupFormatted())
    val lastBackupDate: StateFlow<String?> = _lastBackupDate.asStateFlow()

    fun refreshLastBackupDate() {
        _lastBackupDate.value = backupManager.getLastBackupFormatted()
    }

    // In-memory lock/relock state (not persisted to disk)
    private val _isUnlocked = MutableStateFlow<Boolean?>(null)
    val isUnlocked: StateFlow<Boolean?> = _isUnlocked.asStateFlow()

    private val _isRelocked = MutableStateFlow(false)
    val isRelocked: StateFlow<Boolean> = _isRelocked.asStateFlow()

    private var lastStopElapsedRealtime: Long? = null

    fun initUnlockedIfNeeded(initialUnlocked: Boolean) {
        if (_isUnlocked.value == null) {
            _isUnlocked.value = initialUnlocked
        }
    }

    fun setUnlocked(unlocked: Boolean) {
        _isUnlocked.value = unlocked
    }

    fun clearRelock() {
        _isRelocked.value = false
    }

    fun onAppStopped() {
        lastStopElapsedRealtime = SystemClock.elapsedRealtime()
    }

    fun onAppStarted(isSecurityEnabled: Boolean) {
        val stoppedAt = lastStopElapsedRealtime
        lastStopElapsedRealtime = null
        if (
            stoppedAt != null &&
            isSecurityEnabled &&
            _isUnlocked.value == true &&
            (SystemClock.elapsedRealtime() - stoppedAt) >= 60_000L
        ) {
            _isRelocked.value = true
        }
    }

    // 4 Bottom navigation tabs
    private val _currentTab = MutableStateFlow(AppTab.INICIO)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _tabResetEvent = MutableSharedFlow<AppTab>(extraBufferCapacity = 1)
    val tabResetEvent: SharedFlow<AppTab> = _tabResetEvent.asSharedFlow()

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    /** If tapping the already active tab, emit a contextual pop-to-root event instead of closing open sheets. */
    fun onTabTapped(tab: AppTab) {
        if (_currentTab.value == tab) {
            _tabResetEvent.tryEmit(tab)
        } else {
            _currentTab.value = tab
        }
    }

    // Grid vs List view preferences
    private val _isMovementsGridView = MutableStateFlow(prefs.getBoolean("movements_grid_view", false))
    val isMovementsGridView: StateFlow<Boolean> = _isMovementsGridView.asStateFlow()

    fun toggleMovementsViewMode() {
        val next = !_isMovementsGridView.value
        _isMovementsGridView.value = next
        prefs.edit().putBoolean("movements_grid_view", next).apply()
        vibrateDevice()
    }

    private val _isCategoriesGridView = MutableStateFlow(prefs.getBoolean("categories_grid_view", false))
    val isCategoriesGridView: StateFlow<Boolean> = _isCategoriesGridView.asStateFlow()

    fun toggleCategoriesViewMode() {
        val next = !_isCategoriesGridView.value
        _isCategoriesGridView.value = next
        prefs.edit().putBoolean("categories_grid_view", next).apply()
        vibrateDevice()
    }

    private val _isGoalsGridView = MutableStateFlow(prefs.getBoolean("goals_grid_view", false))
    val isGoalsGridView: StateFlow<Boolean> = _isGoalsGridView.asStateFlow()

    // Pinned Goal state (persisted in alcancia_ui_prefs, shared reactively between Metas and Inicio)
    private val _pinnedGoalId = MutableStateFlow(prefs.getLong("pinned_goal_id", -1L))
    val pinnedGoalId: StateFlow<Long> = _pinnedGoalId.asStateFlow()

    fun togglePinGoal(goalId: Long) {
        val next = if (_pinnedGoalId.value == goalId) -1L else goalId
        _pinnedGoalId.value = next
        if (next == -1L) {
            prefs.edit().remove("pinned_goal_id").apply()
        } else {
            prefs.edit().putLong("pinned_goal_id", next).apply()
        }
        vibrateDevice()
    }

    fun clearPinnedGoalIfMatches(goalId: Long) {
        if (_pinnedGoalId.value == goalId) {
            _pinnedGoalId.value = -1L
            prefs.edit().remove("pinned_goal_id").apply()
        }
    }

    fun toggleGoalsViewMode() {
        val next = !_isGoalsGridView.value
        _isGoalsGridView.value = next
        prefs.edit().putBoolean("goals_grid_view", next).apply()
        vibrateDevice()
    }

    // Selected Month & Year for INICIO
    private val _selectedCalendar = MutableStateFlow(Calendar.getInstance())
    val selectedCalendar: StateFlow<Calendar> = _selectedCalendar.asStateFlow()

    // Immediate ES/EN language preference (stored outside Room)
    private val _appLanguage = MutableStateFlow(AppPreferences.getAppLanguage(application))
    val appLanguage: StateFlow<String> = _appLanguage.asStateFlow()

    fun setAppLanguage(languageCode: String) {
        AppPreferences.setAppLanguage(getApplication(), languageCode)
        _appLanguage.value = AppPreferences.getAppLanguage(getApplication())
        vibrateDevice("LOW")
    }

    // 100% offline mode (stored outside Room; preserves AI keys and settings)
    private val _isOfflineMode = MutableStateFlow(AppPreferences.isOfflineMode(application))
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    fun setOfflineMode(enabled: Boolean) {
        AppPreferences.setOfflineMode(getApplication(), enabled)
        _isOfflineMode.value = enabled
        if (enabled) {
            chatJob?.cancel()
            chatJob = null
            _isChatTyping.value = false
            _chatMessages.update { list ->
                list.map { if (it.isStreaming) it.copy(isStreaming = false) else it }
            }
            if (_isAssistantChatOpen.value) {
                closeAssistantChat()
            }
        }
        vibrateDevice("LOW")
    }

    fun previousMonth() {
        val cal = (_selectedCalendar.value.clone() as Calendar).apply {
            add(Calendar.MONTH, -1)
        }
        _selectedCalendar.value = cal
    }

    fun nextMonth() {
        val cal = (_selectedCalendar.value.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
        }
        _selectedCalendar.value = cal
    }

    fun setCurrentMonth() {
        _selectedCalendar.value = Calendar.getInstance()
    }

    fun setMonthYear(year: Int, month: Int) {
        val cal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month.coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, 1)
        }
        _selectedCalendar.value = cal
    }

    // Settings
    val settingsState: StateFlow<AppSettingsEntity> = settingsRepository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsRepository.getCachedSettings(application.applicationContext)
        )

    // All categories
    val categoriesState: StateFlow<List<CategoryEntity>> = financeRepository.allCategories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // All goals
    val goalsState: StateFlow<List<GoalEntity>> = financeRepository.allGoals
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // All transactions (overall, for goal progress computation)
    val allTransactionsState: StateFlow<List<TransactionEntity>> = financeRepository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /** Pre-calculated income and expense totals per month (0..11) grouped by year from Room data. */
    val yearlyMonthSummariesState: StateFlow<Map<Int, List<YearMonthSummary>>> =
        allTransactionsState
            .map { txList ->
                val cal = Calendar.getInstance()
                val byYear = mutableMapOf<Int, MutableMap<Int, Triple<Double, Double, Boolean>>>()
                for (tx in txList) {
                    cal.timeInMillis = tx.dateMillis
                    val y = cal.get(Calendar.YEAR)
                    val m = cal.get(Calendar.MONTH)
                    val monthMap = byYear.getOrPut(y) { mutableMapOf() }
                    val current = monthMap[m] ?: Triple(0.0, 0.0, false)
                    val nextInc = current.first + if (tx.type == "INCOME") tx.amount else 0.0
                    val nextExp = current.second + if (tx.type == "EXPENSE") tx.amount else 0.0
                    monthMap[m] = Triple(nextInc, nextExp, true)
                }
                byYear.mapValues { (_, monthMap) ->
                    (0..11).map { m ->
                        val entry = monthMap[m]
                        YearMonthSummary(
                            monthIndex = m,
                            income = entry?.first ?: 0.0,
                            expense = entry?.second ?: 0.0,
                            hasMovements = entry?.third ?: false
                        )
                    }
                }
            }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyMap()
            )

    // Goals with calculated progress
    val goalsWithProgressState: StateFlow<List<GoalWithProgress>> = combine(goalsState, allTransactionsState) { goals, txList ->
        val goalSavingsMap = mutableMapOf<Long, Double>()
        for (tx in txList) {
            val gid = tx.goalId ?: continue
            val current = goalSavingsMap[gid] ?: 0.0
            if (tx.type == "SAVING_DEPOSIT") {
                goalSavingsMap[gid] = current + tx.amount
            } else if (tx.type == "SAVING_WITHDRAW") {
                goalSavingsMap[gid] = current - tx.amount
            }
        }

        val now = System.currentTimeMillis()
        goals.map { g ->
            val saved = (goalSavingsMap[g.id] ?: 0.0).coerceAtLeast(0.0)
            val target = if (g.targetAmount > 0.0) g.targetAmount else 1.0
            val progress = (saved / target).toFloat().coerceIn(0f, 1f)
            val isCompleted = saved >= g.targetAmount

            // Recommended monthly savings if deadline exists
            var recMonthly: Double? = null
            if (g.deadlineDateMillis != null && g.deadlineDateMillis > now && !isCompleted) {
                val diffMillis = g.deadlineDateMillis - now
                val monthsRemaining = (diffMillis / (1000L * 60 * 60 * 24 * 30.416)).coerceAtLeast(1.0)
                val remainingAmount = (g.targetAmount - saved).coerceAtLeast(0.0)
                recMonthly = remainingAmount / monthsRemaining
            }

            GoalWithProgress(
                goal = g,
                savedAmount = saved,
                progress = progress,
                isCompleted = isCompleted,
                recommendedMonthlySaving = recMonthly
            )
        }
    }.flowOn(Dispatchers.Default)
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Transactions for selected month
    @OptIn(ExperimentalCoroutinesApi::class)
    val monthTransactionsState: StateFlow<List<TransactionEntity>> = _selectedCalendar.flatMapLatest { cal ->
        val startCal = (cal.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = (cal.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        financeRepository.getTransactionsBetween(startCal.timeInMillis, endCal.timeInMillis)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Derived financial summary for Inicio: Income, Expense, Savings, and Balance
    val financialSummaryState = combine(monthTransactionsState, categoriesState) { txList, cats ->
        var income = 0.0
        var expense = 0.0
        var savingsDeposits = 0.0
        var savingsWithdraws = 0.0
        val categorySpentMap = mutableMapOf<String, Double>()
        var uncategorizedSpent = 0.0

        for (tx in txList) {
            when (tx.type) {
                "INCOME" -> income += tx.amount
                "EXPENSE" -> {
                    expense += tx.amount
                    if (tx.categoryId.isBlank()) {
                        uncategorizedSpent += tx.amount
                    } else {
                        val current = categorySpentMap[tx.categoryId] ?: 0.0
                        categorySpentMap[tx.categoryId] = current + tx.amount
                    }
                }
                "SAVING_DEPOSIT" -> savingsDeposits += tx.amount
                "SAVING_WITHDRAW" -> savingsWithdraws += tx.amount
            }
        }

        // Net savings this month (deposits - withdrawals)
        val netSavingsMonth = (savingsDeposits - savingsWithdraws).coerceAtLeast(0.0)

        // Balance = Income - Expense - SavingsDeposits + SavingsWithdraws
        val balance = income - expense - (savingsDeposits - savingsWithdraws)

        // Group by day for movements list
        val dayGroups = groupTransactionsByDay(txList)

        // Category breakdown: only EXPENSE
        val breakdown = cats.mapNotNull { cat ->
            val spent = categorySpentMap[cat.id] ?: 0.0
            val limit = cat.monthlyBudgetLimit
            val isExceeded = limit != null && limit > 0 && spent > limit
            if (spent > 0 || (limit != null && limit > 0)) {
                val percentage = if (expense > 0) (spent / expense).toFloat().coerceIn(0f, 1f) else 0f
                CategorySpent(
                    category = cat,
                    spent = spent,
                    percentageOfTotal = percentage,
                    budgetLimit = limit,
                    isLimitExceeded = isExceeded
                )
            } else null
        }.toMutableList()

        if (uncategorizedSpent > 0.0) {
            val percentage = if (expense > 0) (uncategorizedSpent / expense).toFloat().coerceIn(0f, 1f) else 0f
            breakdown.add(
                CategorySpent(
                    category = CategoryEntity(
                        id = "uncategorized",
                        name = "Sin categoría",
                        emoji = "🏷️",
                        colorHex = "#9E9E9E",
                        monthlyBudgetLimit = null,
                        isDefault = false,
                        sortOrder = 9999
                    ),
                    spent = uncategorizedSpent,
                    percentageOfTotal = percentage,
                    budgetLimit = null,
                    isLimitExceeded = false
                )
            )
        }

        breakdown.sortByDescending { it.spent }

        FinanceSummary(
            totalIncome = income,
            totalExpense = expense,
            totalSavingsMonth = netSavingsMonth,
            balance = balance,
            groupedTransactions = dayGroups,
            categoryBreakdown = breakdown
        )
    }.flowOn(Dispatchers.Default)
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinanceSummary()
    )

    // Monthly comparisons for last 6 months (used in in-app analytics charts)
    val monthlyHistoryState: StateFlow<List<MonthlyFinanceComparison>> = combine(
        allTransactionsState,
        _selectedCalendar,
        _appLanguage
    ) { txList, _, languageCode ->
        val result = mutableListOf<MonthlyFinanceComparison>()
        val cal = Calendar.getInstance()
        val monthLocale = LocaleDateHelper.localeFor(languageCode)
        val monthFormat = SimpleDateFormat("MMM", monthLocale)

        for (i in 5 downTo 0) {
            val c = (cal.clone() as Calendar).apply {
                add(Calendar.MONTH, -i)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val start = c.timeInMillis
            val end = (c.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }.timeInMillis

            var inc = 0.0
            var exp = 0.0
            var sav = 0.0
            for (tx in txList) {
                if (tx.dateMillis in start..end) {
                    when (tx.type) {
                        "INCOME" -> inc += tx.amount
                        "EXPENSE" -> exp += tx.amount
                        "SAVING_DEPOSIT" -> sav += tx.amount
                        "SAVING_WITHDRAW" -> sav = (sav - tx.amount).coerceAtLeast(0.0)
                    }
                }
            }
            val label = monthFormat.format(c.time).replace(".", "").replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(monthLocale) else it.toString()
            }
            result.add(MonthlyFinanceComparison(label, inc, exp, sav))
        }
        result
    }.flowOn(Dispatchers.Default)
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addTransaction(
        type: String,
        amount: Double,
        category: CategoryEntity?,
        note: String,
        dateMillis: Long,
        repeatInterval: String,
        goal: GoalEntity? = null,
        timeString: String? = null,
        customRepeatDays: String = "",
        repeatGroupId: String? = null
    ) {
        viewModelScope.launch {
            val assignedGroupId = if (repeatInterval != "NONE") {
                repeatGroupId ?: java.util.UUID.randomUUID().toString()
            } else null

            val entity = TransactionEntity(
                type = type,
                amount = amount,
                categoryId = category?.id ?: "",
                categoryName = category?.name ?: "",
                categoryEmoji = category?.emoji ?: "",
                note = note.trim(),
                dateMillis = dateMillis,
                repeatInterval = repeatInterval,
                customRepeatDays = customRepeatDays,
                repeatGroupId = assignedGroupId,
                timeString = timeString,
                goalId = goal?.id,
                goalName = goal?.name ?: ""
            )
            financeRepository.insertTransaction(entity)
            vibrateDevice()
        }
    }

    fun updateTransaction(
        id: Long,
        type: String,
        amount: Double,
        category: CategoryEntity?,
        note: String,
        dateMillis: Long,
        repeatInterval: String,
        goal: GoalEntity? = null,
        timeString: String? = null,
        customRepeatDays: String = "",
        repeatGroupId: String? = null
    ) {
        viewModelScope.launch {
            val entity = TransactionEntity(
                id = id,
                type = type,
                amount = amount,
                categoryId = category?.id ?: "",
                categoryName = category?.name ?: "",
                categoryEmoji = category?.emoji ?: "",
                note = note.trim(),
                dateMillis = dateMillis,
                repeatInterval = repeatInterval,
                customRepeatDays = customRepeatDays,
                repeatGroupId = repeatGroupId,
                timeString = timeString,
                goalId = goal?.id,
                goalName = goal?.name ?: ""
            )
            financeRepository.updateTransaction(entity)
            vibrateDevice()
        }
    }

    fun updateGoalTransaction(
        original: TransactionEntity,
        newAmount: Double,
        newNote: String,
        goal: GoalEntity
    ) {
        viewModelScope.launch {
            val updated = original.copy(
                amount = newAmount,
                note = newNote.trim(),
                goalId = goal.id,
                goalName = goal.name
            )
            financeRepository.updateTransaction(updated)
            vibrateDevice()
        }
    }

    fun updateTransactionAndFuture(
        transaction: TransactionEntity,
        amount: Double,
        category: CategoryEntity?,
        note: String,
        timeString: String?
    ) {
        viewModelScope.launch {
            if (!transaction.repeatGroupId.isNullOrBlank()) {
                financeRepository.updateSeriesFromDate(
                    repeatGroupId = transaction.repeatGroupId,
                    dateMillis = transaction.dateMillis,
                    amount = amount,
                    note = note.trim(),
                    categoryId = category?.id ?: "",
                    categoryName = category?.name ?: "",
                    categoryEmoji = category?.emoji ?: "",
                    timeString = timeString
                )
            } else {
                financeRepository.updateTransaction(
                    transaction.copy(
                        amount = amount,
                        categoryId = category?.id ?: "",
                        categoryName = category?.name ?: "",
                        categoryEmoji = category?.emoji ?: "",
                        note = note.trim(),
                        timeString = timeString
                    )
                )
            }
            vibrateDevice()
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            financeRepository.deleteTransaction(transaction)
            vibrateDevice()
        }
    }

    fun deleteTransactionAndFuture(transaction: TransactionEntity) {
        viewModelScope.launch {
            if (!transaction.repeatGroupId.isNullOrBlank()) {
                financeRepository.deleteSeriesFromDate(transaction.repeatGroupId, transaction.dateMillis)
            } else {
                financeRepository.deleteTransaction(transaction)
            }
            vibrateDevice()
        }
    }

    // Goals operations
    fun createGoal(name: String, emoji: String, targetAmount: Double, deadlineDateMillis: Long?) {
        viewModelScope.launch {
            val entity = GoalEntity(
                name = name.trim().ifBlank { "Mi meta" },
                emoji = emoji.ifBlank { "🎯" },
                targetAmount = if (targetAmount > 0.0) targetAmount else 1000.0,
                deadlineDateMillis = deadlineDateMillis
            )
            financeRepository.insertGoal(entity)
            vibrateDevice()
        }
    }

    fun updateGoal(goal: GoalEntity) {
        viewModelScope.launch {
            financeRepository.updateGoal(goal)
            vibrateDevice()
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            clearPinnedGoalIfMatches(goal.id)
            financeRepository.deleteGoal(goal)
            vibrateDevice()
        }
    }

    fun getTransactionsForGoal(goalId: Long) = financeRepository.getTransactionsForGoal(goalId)

    // Shopping state
    val shoppingListsState: StateFlow<List<ShoppingListEntity>> = shoppingRepository.allLists
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val shoppingListItemCountsState: StateFlow<Map<Long, Int>> = shoppingRepository.allItems
        .map { items -> items.groupingBy { it.listId }.eachCount() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val productSuggestions: StateFlow<List<String>> = shoppingRepository.allItems
        .map { items ->
            val seen = HashSet<String>()
            val result = mutableListOf<String>()
            for (item in items) {
                val trimmed = item.name.trim()
                val key = trimmed.lowercase(Locale.ROOT)
                if (trimmed.isNotEmpty() && seen.add(key)) {
                    result.add(trimmed)
                }
            }
            result
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedListId = MutableStateFlow<Long?>(null)
    val selectedListId: StateFlow<Long?> = _selectedListId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentShoppingItemsState: StateFlow<List<ShoppingItemEntity>> = _selectedListId.flatMapLatest { listId ->
        if (listId != null) {
            shoppingRepository.getItemsForList(listId)
        } else {
            MutableStateFlow(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun selectShoppingList(listId: Long) {
        _selectedListId.value = listId
    }

    fun createShoppingList(name: String, budget: Double? = null) {
        viewModelScope.launch {
            val id = shoppingRepository.createShoppingList(name, budget)
            _selectedListId.value = id
            vibrateDevice()
        }
    }

    fun updateShoppingList(list: ShoppingListEntity) {
        viewModelScope.launch {
            shoppingRepository.updateShoppingList(list)
            vibrateDevice()
        }
    }

    fun renameShoppingList(list: ShoppingListEntity, newName: String) {
        viewModelScope.launch {
            shoppingRepository.updateShoppingList(list.copy(name = newName.ifBlank { list.name }))
            vibrateDevice()
        }
    }

    fun duplicateShoppingList(listId: Long) {
        viewModelScope.launch {
            val newId = shoppingRepository.duplicateShoppingList(listId)
            _selectedListId.value = newId
            vibrateDevice()
        }
    }

    fun deleteShoppingList(list: ShoppingListEntity) {
        viewModelScope.launch {
            shoppingRepository.deleteShoppingList(list)
            if (_selectedListId.value == list.id) {
                val remaining = shoppingRepository.getAllListsSync().sortedByDescending { it.createdAt }
                _selectedListId.value = remaining.firstOrNull()?.id
            }
            vibrateDevice()
        }
    }

    fun addShoppingItem(name: String, quantity: Double, unitPrice: Double) {
        val listId = _selectedListId.value ?: return
        viewModelScope.launch {
            val item = ShoppingItemEntity(
                listId = listId,
                name = name.trim().ifBlank { "Producto" },
                quantity = if (quantity > 0) quantity else 1.0,
                unitPrice = if (unitPrice >= 0) unitPrice else 0.0
            )
            shoppingRepository.insertItem(item)
            vibrateDevice()
        }
    }

    fun updateShoppingItem(item: ShoppingItemEntity) {
        viewModelScope.launch {
            shoppingRepository.updateItem(item)
            vibrateDevice()
        }
    }

    fun toggleShoppingItemPurchased(item: ShoppingItemEntity) {
        viewModelScope.launch {
            shoppingRepository.updateItem(item.copy(isPurchased = !item.isPurchased))
            vibrateDevice()
        }
    }

    fun duplicateShoppingItem(item: ShoppingItemEntity) {
        viewModelScope.launch {
            shoppingRepository.insertItem(item.copy(id = 0L, isPurchased = false))
            vibrateDevice()
        }
    }

    fun deleteShoppingItem(item: ShoppingItemEntity) {
        viewModelScope.launch {
            shoppingRepository.deleteItem(item)
            vibrateDevice()
        }
    }

    suspend fun getLastUnitPriceForProduct(name: String): Double? {
        return shoppingRepository.getLastUnitPriceForProduct(name)
    }

    fun registerShoppingListAsExpense(
        category: CategoryEntity?,
        totalAmount: Double,
        note: String,
        dateMillis: Long,
        repeatOption: String,
        timeString: String? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val assignedGroupId = if (repeatOption != "NONE") java.util.UUID.randomUUID().toString() else null
            val tx = TransactionEntity(
                type = "EXPENSE",
                amount = totalAmount,
                categoryId = category?.id ?: "",
                categoryName = category?.name ?: "",
                categoryEmoji = category?.emoji ?: "",
                note = note.ifBlank { "Compras" },
                dateMillis = dateMillis,
                repeatInterval = repeatOption,
                repeatGroupId = assignedGroupId,
                timeString = timeString
            )
            financeRepository.insertTransaction(tx)
            vibrateDevice()
            onSuccess()
        }
    }

    // Category settings
    fun saveCategory(category: CategoryEntity) {
        viewModelScope.launch {
            financeRepository.updateCategory(category)
            vibrateDevice()
        }
    }

    fun addCategory(name: String, emoji: String, budgetLimit: Double?) {
        viewModelScope.launch {
            val id = "cat_" + System.currentTimeMillis()
            val newCat = CategoryEntity(
                id = id,
                name = name.trim().ifBlank { "Nueva categoría" },
                emoji = emoji.ifBlank { "🏷️" },
                colorHex = "#FF8A65",
                monthlyBudgetLimit = budgetLimit,
                isDefault = false,
                sortOrder = 99
            )
            financeRepository.insertCategory(newCat)
            vibrateDevice()
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            financeRepository.deleteCategory(category)
            vibrateDevice()
        }
    }

    // Appearance & Settings Modifiers (Section B)
    fun setThemeMode(mode: String) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setDynamicColors(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDynamicColors(enabled)
            vibrateDevice()
        }
    }

    fun setAccentPreset(index: Int) {
        viewModelScope.launch {
            settingsRepository.setAccentColorIndex(index)
            vibrateDevice()
        }
    }

    fun setCustomAccentColor(colorLong: Long) {
        viewModelScope.launch {
            settingsRepository.setAccentColorIndex(-1, colorLong)
            vibrateDevice()
        }
    }

    fun applyQuickTheme(option: QuickThemeOption) {
        viewModelScope.launch {
            settingsRepository.setQuickTheme(option)
            vibrateDevice()
        }
    }

    fun setCardStyle(style: String) {
        viewModelScope.launch {
            settingsRepository.setCardStyle(style)
            vibrateDevice()
        }
    }

    fun setBgStyle(style: String) {
        viewModelScope.launch {
            settingsRepository.setBgStyle(style)
            vibrateDevice()
        }
    }

    fun setCornerRadius(radius: String) {
        viewModelScope.launch {
            settingsRepository.setCornerRadius(radius)
            vibrateDevice()
        }
    }

    fun setDensity(density: String) {
        viewModelScope.launch {
            settingsRepository.setDensity(density)
            vibrateDevice()
        }
    }

    fun setNumberFont(font: String) {
        viewModelScope.launch {
            settingsRepository.setNumberFont(font)
            vibrateDevice()
        }
    }

    fun setFinancialColors(income: Long, expense: Long, savings: Long, isColorblind: Boolean = false) {
        viewModelScope.launch {
            settingsRepository.setFinancialColors(income, expense, savings, isColorblind)
            vibrateDevice()
        }
    }

    fun setColorblindPreset(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                settingsRepository.setFinancialColors(
                    income = 0xFF1976D2,
                    expense = 0xFFE65100,
                    savings = 0xFF7B1FA2,
                    isColorblind = true
                )
            } else {
                settingsRepository.setFinancialColors(
                    income = 0xFF2E7D32,
                    expense = 0xFFC62828,
                    savings = 0xFF0288D1,
                    isColorblind = false
                )
            }
            vibrateDevice()
        }
    }

    fun resetDefaultFinancialColors() {
        viewModelScope.launch {
            settingsRepository.setFinancialColors(0xFF2E7D32, 0xFFC62828, 0xFF0288D1, false)
            vibrateDevice()
        }
    }

    fun setCurrency(code: String, symbol: String) {
        viewModelScope.launch {
            settingsRepository.setCurrency(code, symbol)
            vibrateDevice()
        }
    }

    // Security (Fingerprint & PIN)
    fun setFingerprintEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setFingerprintEnabled(enabled)
            vibrateDevice()
        }
    }

    fun setPinSecurity(enabled: Boolean, pin: String) {
        viewModelScope.launch {
            settingsRepository.setPinSecurity(enabled, pin)
            vibrateDevice()
        }
    }

    // Reminders
    private val _reminderCustomMessage = MutableStateFlow(
        com.example.util.ReminderHelper.getReminderMessage(application)
    )
    val reminderCustomMessage: StateFlow<String> = _reminderCustomMessage.asStateFlow()

    fun updateReminderCustomMessage(message: String) {
        _reminderCustomMessage.value = message
        com.example.util.ReminderHelper.setReminderMessage(getApplication<Application>(), message)
    }

    fun resetReminderCustomMessage() {
        val defaultMsg = com.example.util.ReminderHelper.resetReminderMessage(getApplication<Application>())
        _reminderCustomMessage.value = defaultMsg
        vibrateDevice()
    }

    fun setRemindersConfig(enabled: Boolean, time: String, frequency: String) {
        viewModelScope.launch {
            settingsRepository.setRemindersConfig(enabled, time, frequency)
            com.example.util.ReminderHelper.scheduleSavingsReminder(
                context = getApplication<Application>(),
                enabled = enabled,
                timeStr = time,
                frequency = frequency
            )
            vibrateDevice()
        }
    }

    // Haptic level
    fun setHapticLevel(level: String) {
        viewModelScope.launch {
            settingsRepository.setHapticLevel(level)
            vibrateDevice(level, ignoreSetting = true)
        }
    }

    // Cloud AI (Gemini) configuration
    private val _hasGeminiApiKey = MutableStateFlow(SecureStorage.hasGeminiApiKey(application))
    val hasGeminiApiKey: StateFlow<Boolean> = _hasGeminiApiKey.asStateFlow()

    // Multi-API provider preferences (stored outside Room)
    private val _activeAiProvider = MutableStateFlow(AppPreferences.getActiveAiProvider(application))
    val activeAiProvider: StateFlow<AiProvider> = _activeAiProvider.asStateFlow()

    private val _openAiBaseUrl = MutableStateFlow(AppPreferences.getOpenAiBaseUrl(application))
    val openAiBaseUrl: StateFlow<String> = _openAiBaseUrl.asStateFlow()

    private val _openAiModel = MutableStateFlow(AppPreferences.getOpenAiModel(application))
    val openAiModel: StateFlow<String> = _openAiModel.asStateFlow()

    private val _openRouterModel = MutableStateFlow(AppPreferences.getOpenRouterModel(application))
    val openRouterModel: StateFlow<String> = _openRouterModel.asStateFlow()

    fun setActiveAiProvider(provider: AiProvider) {
        AppPreferences.setActiveAiProvider(getApplication(), provider)
        _activeAiProvider.value = provider
        resetChatConversation()
    }

    fun getApiKey(provider: AiProvider): String =
        SecureStorage.getApiKey(getApplication(), provider)

    fun saveApiKey(provider: AiProvider, apiKey: String) {
        SecureStorage.saveApiKey(getApplication(), provider, apiKey)
        if (provider == AiProvider.GEMINI) {
            _hasGeminiApiKey.value = apiKey.trim().isNotEmpty()
        }
    }

    fun setOpenAiConfig(baseUrl: String, model: String) {
        AppPreferences.setOpenAiBaseUrl(getApplication(), baseUrl)
        AppPreferences.setOpenAiModel(getApplication(), model)
        _openAiBaseUrl.value = AppPreferences.getOpenAiBaseUrl(getApplication())
        _openAiModel.value = AppPreferences.getOpenAiModel(getApplication())
    }

    fun setOpenRouterModel(model: String) {
        AppPreferences.setOpenRouterModel(getApplication(), model)
        _openRouterModel.value = AppPreferences.getOpenRouterModel(getApplication())
    }

    fun getGeminiApiKey(): String = SecureStorage.getGeminiApiKey(getApplication())

    fun saveGeminiApiKey(apiKey: String) {
        SecureStorage.saveGeminiApiKey(getApplication(), apiKey)
        _hasGeminiApiKey.value = apiKey.trim().isNotEmpty()
    }

    fun setCloudAiConfig(enabled: Boolean, consentAccepted: Boolean, model: String) {
        viewModelScope.launch {
            val oldModel = settingsState.value.cloudAiModel
            settingsRepository.setCloudAiConfig(enabled, consentAccepted, model)
            if (oldModel != model.trim()) {
                resetChatConversation()
            }
            vibrateDevice()
        }
    }

    fun setCloudAiEnabled(enabled: Boolean, consentAccepted: Boolean) {
        viewModelScope.launch {
            settingsRepository.setCloudAiEnabled(enabled, consentAccepted)
            vibrateDevice()
        }
    }

    private fun localizedString(resId: Int): String {
        return AppPreferences.createLocalizedContext(getApplication(), _appLanguage.value)
            .getString(resId)
    }

    private fun checkAiAccessBlockMessage(
        requireApiKey: Boolean = false,
        explicitApiKey: String? = null
    ): String? {
        if (_isOfflineMode.value) {
            return localizedString(R.string.offline_mode_blocked_msg)
        }
        val currentSettings = settingsState.value
        if (!currentSettings.isCloudAiEnabled || !currentSettings.cloudAiConsentAccepted) {
            return localizedString(R.string.ai_disabled_blocked_msg)
        }
        if (requireApiKey) {
            val keyToCheck = explicitApiKey ?: getApiKey(_activeAiProvider.value)
            if (keyToCheck.isBlank()) {
                return localizedString(R.string.ai_missing_key_msg)
            }
        }
        return null
    }

    fun testGeminiConnection(apiKey: String, model: String, onResult: (Result<String>) -> Unit) {
        val blockMsg = checkAiAccessBlockMessage(requireApiKey = true, explicitApiKey = apiKey)
        if (blockMsg != null) {
            onResult(Result.failure(Exception(blockMsg)))
            return
        }
        viewModelScope.launch {
            val result = GeminiService.testConnection(apiKey, model)
            onResult(result)
        }
    }

    fun testCloudAiConnection(
        provider: AiProvider,
        apiKey: String,
        model: String,
        baseUrl: String,
        onResult: (Result<String>) -> Unit
    ) {
        val blockMsg = checkAiAccessBlockMessage(requireApiKey = true, explicitApiKey = apiKey)
        if (blockMsg != null) {
            onResult(Result.failure(Exception(blockMsg)))
            return
        }
        viewModelScope.launch {
            val result = CloudAiService.testConnection(
                provider = provider,
                apiKey = apiKey,
                model = model,
                customBaseUrl = baseUrl
            )
            onResult(result)
        }
    }

    // Assistant Chat (In-Memory only, lives while app is open)
    private val _isAssistantChatOpen = MutableStateFlow(false)
    val isAssistantChatOpen: StateFlow<Boolean> = _isAssistantChatOpen.asStateFlow()

    private val _pendingVoiceTranscript = MutableStateFlow<String?>(null)
    val pendingVoiceTranscript: StateFlow<String?> = _pendingVoiceTranscript.asStateFlow()

    private val _shouldFocusVoiceInputOnOpen = MutableStateFlow(false)
    val shouldFocusVoiceInputOnOpen: StateFlow<Boolean> = _shouldFocusVoiceInputOnOpen.asStateFlow()

    private val _selectedMetasGoalId = MutableStateFlow<Long?>(null)
    val selectedMetasGoalId: StateFlow<Long?> = _selectedMetasGoalId.asStateFlow()

    fun selectMetasGoal(goalId: Long?) {
        _selectedMetasGoalId.value = goalId
    }

    private val _activeGoalChatContext = MutableStateFlow<GoalChatContext?>(null)
    val activeGoalChatContext: StateFlow<GoalChatContext?> = _activeGoalChatContext.asStateFlow()

    fun openAssistantChat() {
        val blockMsg = checkAiAccessBlockMessage()
        if (blockMsg != null) {
            _chatErrorMessage.value = blockMsg
            _chatErrorDetail.value = blockMsg
            Toast.makeText(getApplication(), blockMsg, Toast.LENGTH_SHORT).show()
            return
        }
        if (_activeGoalChatContext.value != null) {
            _activeGoalChatContext.value = null
            resetChatConversation()
        }
        _isAssistantChatOpen.value = true
        vibrateDevice()
    }

    fun openAssistantChatWithVoice(transcript: String? = null) {
        val blockMsg = checkAiAccessBlockMessage()
        if (blockMsg != null) {
            _chatErrorMessage.value = blockMsg
            _chatErrorDetail.value = blockMsg
            Toast.makeText(getApplication(), blockMsg, Toast.LENGTH_SHORT).show()
            return
        }
        if (_activeGoalChatContext.value != null) {
            _activeGoalChatContext.value = null
            resetChatConversation()
        }
        _pendingVoiceTranscript.value = transcript?.trim()?.takeIf { it.isNotEmpty() }
        _shouldFocusVoiceInputOnOpen.value = true
        _isAssistantChatOpen.value = true
        vibrateDevice()
    }

    fun openAssistantChatForGoal(goalId: Long) {
        val blockMsg = checkAiAccessBlockMessage()
        if (blockMsg != null) {
            val fallbackHint = getApplication<Application>().getString(R.string.goals_ai_offline_hint)
            Toast.makeText(getApplication(), "$blockMsg $fallbackHint", Toast.LENGTH_LONG).show()
            return
        }
        val gwp = goalsWithProgressState.value.find { it.goal.id == goalId } ?: return
        val remaining = (gwp.goal.targetAmount - gwp.savedAmount).coerceAtLeast(0.0)
        val avail = financialSummaryState.value.balance
        val nextCtx = GoalChatContext(
            goalId = gwp.goal.id,
            goalName = gwp.goal.name,
            targetAmount = gwp.goal.targetAmount,
            savedAmount = gwp.savedAmount,
            remainingAmount = remaining,
            availableBalance = avail
        )
        if (_activeGoalChatContext.value?.goalId != goalId) {
            resetChatConversation()
        }
        _selectedMetasGoalId.value = goalId
        _activeGoalChatContext.value = nextCtx
        _isAssistantChatOpen.value = true
        vibrateDevice()
    }

    private fun buildLiveGoalContextInstruction(): String? {
        val ctx = _activeGoalChatContext.value ?: return null
        val liveGwp = goalsWithProgressState.value.find { it.goal.id == ctx.goalId }
        val name = liveGwp?.goal?.name ?: ctx.goalName
        val target = liveGwp?.goal?.targetAmount ?: ctx.targetAmount
        val saved = (liveGwp?.savedAmount ?: ctx.savedAmount).coerceAtLeast(0.0)
        val remaining = (target - saved).coerceAtLeast(0.0)
        val avail = financialSummaryState.value.balance
        val currency = settingsState.value.currencySymbol
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        return """CONTEXTO ACTIVO DE META (prioriza siempre esta meta cuando el usuario diga 'esta meta', 'aporta X', 'retira X', 'si ahorro X' o '¿cuándo llego?'):
- Fecha actual: $today
- Meta interna (metaId SOLO para herramientas, NUNCA mostrar al usuario): ${ctx.goalId}
- Nombre: "$name"
- Objetivo: ${CurrencyUtils.formatCompact(target, currency)}
- Ahorrado actual: ${CurrencyUtils.formatCompact(saved, currency)}
- Falta para llegar: ${CurrencyUtils.formatCompact(remaining, currency)}
- Saldo mensual disponible actual: ${CurrencyUtils.formatCompact(avail, currency)}

REGLAS ESPECÍFICAS DE ESTA META:
1. REGISTRAR: Si el usuario dice "aporta X" o "retira X", llama 'aportar_a_meta' o 'retirar_de_meta' con metaId=${ctx.goalId} y metaNombre="$name". NUNCA afirmes que ya se guardó antes de que el usuario presione Confirmar.
2. PLANEAR: Si pregunta cuándo llegará (ej. "si ahorro $10 por semana, ¿cuándo llego?") o cuánto debe ahorrar para una fecha/mes (ej. "¿cuánto debo ahorrar para llegar en marzo?"), llama SIEMPRE a 'planificar_meta' con metaId=${ctx.goalId}. NUNCA hagas cálculos ni fechas por tu cuenta; usa únicamente los números exactos devueltos por 'planificar_meta'.
3. DATOS FALTANTES: Si falta un monto, frecuencia o fecha objetivo, pregúntalo brevemente en una sola frase."""
    }

    fun consumePendingVoiceTranscript(): String? {
        val value = _pendingVoiceTranscript.value
        _pendingVoiceTranscript.value = null
        _shouldFocusVoiceInputOnOpen.value = false
        return value
    }

    fun closeAssistantChat() {
        val pendingMsg = _chatMessages.value.firstOrNull { it.actionProposal?.status == ActionStatus.PENDING }
        if (pendingMsg != null && pendingMsg.actionProposal != null) {
            updateProposalStatus(pendingMsg.actionProposal.id, ActionStatus.CANCELLED, "Cancelado")
            if (pendingMsg.actionProposal.hasPendingApiFunctionCall) {
                val pendingCalls = pendingMsg.actionProposal.allCalls.ifEmpty {
                    listOf(GeminiFunctionCallItem(pendingMsg.actionProposal.toolName, pendingMsg.actionProposal.arguments, false))
                }
                val cancelParts = pendingCalls.map {
                    GeminiHistorySanitizer.createCancelledResponse(it.name, "cancelado_por_el_usuario")
                }
                apiHistory.add(GeminiMessage(role = "user", parts = cancelParts))
                apiHistory.add(GeminiMessage(role = "model", parts = listOf(JSONObject().put("text", "Entendido, acción cancelada."))))
            }
        }
        shoppingPriceState = ShoppingPriceState.Idle
        val sanitized = GeminiHistorySanitizer.sanitize(apiHistory)
        apiHistory.clear()
        apiHistory.addAll(sanitized)
        _activeGoalChatContext.value = null
        _isAssistantChatOpen.value = false
    }

    // UI-only chat messages (list A)
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatTyping = MutableStateFlow(false)
    val isChatTyping: StateFlow<Boolean> = _isChatTyping.asStateFlow()

    private val _chatErrorMessage = MutableStateFlow<String?>(null)
    val chatErrorMessage: StateFlow<String?> = _chatErrorMessage.asStateFlow()

    private val _chatErrorDetail = MutableStateFlow<String?>(null)
    val chatErrorDetail: StateFlow<String?> = _chatErrorDetail.asStateFlow()

    // API-only Content history (list B) - NEVER reconstructed from UI messages
    private val apiHistory = mutableListOf<GeminiMessage>()
    private var chatJob: Job? = null
    private var shoppingPriceState: ShoppingPriceState = ShoppingPriceState.Idle

    fun stopGeneration() {
        chatJob?.cancel()
        chatJob = null
        _isChatTyping.value = false
        _chatMessages.update { list ->
            list.map { if (it.isStreaming) it.copy(isStreaming = false) else it }
        }
        val sanitized = GeminiHistorySanitizer.sanitize(apiHistory)
        apiHistory.clear()
        apiHistory.addAll(sanitized)
        vibrateDevice()
    }

    fun resetChatConversation() {
        chatJob?.cancel()
        chatJob = null
        _chatMessages.value = emptyList()
        apiHistory.clear()
        proposalUndoSteps.clear()
        shoppingPriceState = ShoppingPriceState.Idle
        _chatErrorMessage.value = null
        _chatErrorDetail.value = null
        _isChatTyping.value = false
        vibrateDevice()
    }

    fun toggleCloudAiModel() {
        val currentModel = settingsState.value.cloudAiModel
        val newModel = if (currentModel == GeminiService.FLASH_MODEL) {
            GeminiService.DEFAULT_MODEL
        } else {
            GeminiService.FLASH_MODEL
        }
        selectCloudAiModel(newModel)
    }

    fun selectCloudAiModel(model: String) {
        val clean = GeminiService.normalizeModel(model)
        setCloudAiConfig(
            enabled = settingsState.value.isCloudAiEnabled,
            consentAccepted = settingsState.value.cloudAiConsentAccepted,
            model = clean
        )
        resetChatConversation()
    }

    fun retryLastTurn() {
        _chatErrorMessage.value = null
        _chatErrorDetail.value = null
        runGeminiChatTurn(isRetry = false)
    }

    fun regenerateLastResponse() {
        val msgs = _chatMessages.value
        val lastUserIdx = msgs.indexOfLast { it.sender == MessageSender.USER }
        if (lastUserIdx == -1) return

        shoppingPriceState = ShoppingPriceState.Idle

        // Prune UI messages to the last user message
        _chatMessages.value = msgs.take(lastUserIdx + 1)
        _chatErrorMessage.value = null
        _chatErrorDetail.value = null

        // Prune API history: keep up to the matching user message
        val lastUserText = msgs[lastUserIdx].text
        var cutIdx = -1
        for (i in apiHistory.indices.reversed()) {
            if (apiHistory[i].isUser()) {
                val txt = apiHistory[i].parts.firstOrNull { it.has("text") }?.optString("text")
                if (txt == lastUserText) {
                    cutIdx = i
                    break
                }
            }
        }
        if (cutIdx != -1) {
            val pruned = apiHistory.take(cutIdx + 1)
            apiHistory.clear()
            apiHistory.addAll(pruned)
        }

        runGeminiChatTurn(isRetry = false)
    }

    fun sendChatMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isChatTyping.value) return

        val blockMsg = checkAiAccessBlockMessage(requireApiKey = true)
        if (blockMsg != null) {
            _chatErrorMessage.value = blockMsg
            _chatErrorDetail.value = blockMsg
            _isChatTyping.value = false
            return
        }

        // Rule 4: If a confirmation card was pending, resolve it as cancelled first
        val pendingMsg = _chatMessages.value.firstOrNull { it.actionProposal?.status == ActionStatus.PENDING }
        if (pendingMsg != null && pendingMsg.actionProposal != null) {
            updateProposalStatus(pendingMsg.actionProposal.id, ActionStatus.CANCELLED, "Cancelado")
            if (pendingMsg.actionProposal.hasPendingApiFunctionCall) {
                val pendingCalls = pendingMsg.actionProposal.allCalls.ifEmpty {
                    listOf(GeminiFunctionCallItem(pendingMsg.actionProposal.toolName, pendingMsg.actionProposal.arguments, false))
                }
                val cancelParts = pendingCalls.map {
                    GeminiHistorySanitizer.createCancelledResponse(it.name, "cancelado_por_el_usuario")
                }
                apiHistory.add(GeminiMessage(role = "user", parts = cancelParts))
                apiHistory.add(GeminiMessage(role = "model", parts = listOf(JSONObject().put("text", "Entendido, acción cancelada."))))
            }
        }

        val userMsg = ChatMessage(sender = MessageSender.USER, text = trimmed)
        _chatMessages.update { it + userMsg }
        _chatErrorMessage.value = null
        _chatErrorDetail.value = null

        val geminiUserMsg = GeminiMessage(
            role = "user",
            parts = listOf(JSONObject().put("text", trimmed))
        )
        apiHistory.add(geminiUserMsg)

        // State machine: if awaiting missing shopping item price(s), resolve deterministically first
        val currentPriceState = shoppingPriceState
        if (currentPriceState is ShoppingPriceState.AwaitingPrices) {
            val currency = settingsState.value.currencySymbol
            val resolved = ShoppingAssistantStateMachine.tryResolvePrices(currentPriceState, trimmed, currency)
            shoppingPriceState = ShoppingPriceState.Idle
            if (resolved != null) {
                val firstCall = resolved.calls.first()
                val proposal = ChatActionProposal(
                    id = "prop_${System.currentTimeMillis()}",
                    toolName = firstCall.name,
                    summary = resolved.summary,
                    isDestructive = false,
                    arguments = firstCall.arguments,
                    status = ActionStatus.PENDING,
                    allCalls = resolved.calls,
                    hasPendingApiFunctionCall = false
                )
                _chatMessages.update { list ->
                    list + ChatMessage(
                        sender = MessageSender.ASSISTANT,
                        text = "",
                        actionProposal = proposal
                    )
                }
                apiHistory.add(
                    GeminiMessage(
                        role = "model",
                        parts = listOf(JSONObject().put("text", resolved.summary))
                    )
                )
                return
            }
        }

        runGeminiChatTurn(isRetry = false)
    }

    private fun runGeminiChatTurn(maxSteps: Int = 6, isRetry: Boolean = false) {
        val blockMsg = checkAiAccessBlockMessage(requireApiKey = true)
        if (blockMsg != null) {
            _chatErrorMessage.value = blockMsg
            _chatErrorDetail.value = blockMsg
            _isChatTyping.value = false
            return
        }
        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            _isChatTyping.value = true
            var steps = 0

            while (steps < maxSteps) {
                steps++
                val provider = _activeAiProvider.value
                val apiKey = getApiKey(provider)
                val currentSettings = settingsState.value
                val currency = currentSettings.currencySymbol

                // Rule 5: Sanitize history before each API call
                val sanitized = GeminiHistorySanitizer.sanitize(apiHistory)
                apiHistory.clear()
                apiHistory.addAll(sanitized)

                val streamMsgId = java.util.UUID.randomUUID().toString()
                val streamedBuffer = StringBuilder()

                val onLiveChunk: suspend (String) -> Unit = { delta ->
                    withContext(Dispatchers.Main.immediate) {
                        streamedBuffer.append(delta)
                        val snapshotText = streamedBuffer.toString()
                        _chatMessages.update { list ->
                            val idx = list.indexOfFirst { it.id == streamMsgId }
                            if (idx >= 0) {
                                list.toMutableList().also { mutable ->
                                    mutable[idx] = mutable[idx].copy(text = snapshotText, isStreaming = true)
                                }
                            } else {
                                list + ChatMessage(
                                    id = streamMsgId,
                                    sender = MessageSender.ASSISTANT,
                                    text = snapshotText,
                                    isStreaming = true
                                )
                            }
                        }
                    }
                }

                val extraGoalContext = buildLiveGoalContextInstruction()
                val result = when (provider) {
                    AiProvider.GEMINI -> GeminiService.generateContentStream(
                        apiKey = apiKey,
                        model = currentSettings.cloudAiModel,
                        currencySymbol = currency,
                        history = apiHistory,
                        extraContextInstruction = extraGoalContext,
                        onTextChunk = onLiveChunk
                    )
                    AiProvider.OPENAI_COMPATIBLE -> CloudAiService.generateChatStream(
                        provider = provider,
                        apiKey = apiKey,
                        model = _openAiModel.value,
                        currencySymbol = currency,
                        history = apiHistory,
                        customBaseUrl = _openAiBaseUrl.value,
                        extraContextInstruction = extraGoalContext,
                        onTextChunk = onLiveChunk
                    )
                    AiProvider.OPENROUTER -> CloudAiService.generateChatStream(
                        provider = provider,
                        apiKey = apiKey,
                        model = _openRouterModel.value,
                        currencySymbol = currency,
                        history = apiHistory,
                        extraContextInstruction = extraGoalContext,
                        onTextChunk = onLiveChunk
                    )
                }

                when (result) {
                    is GeminiTurnResult.TextResponse -> {
                        _chatMessages.update { list ->
                            val idx = list.indexOfFirst { it.id == streamMsgId }
                            if (idx >= 0) {
                                list.toMutableList().also { mutable ->
                                    mutable[idx] = mutable[idx].copy(text = result.text, isStreaming = false)
                                }
                            } else {
                                list + ChatMessage(
                                    id = streamMsgId,
                                    sender = MessageSender.ASSISTANT,
                                    text = result.text,
                                    isStreaming = false
                                )
                            }
                        }
                        apiHistory.add(
                            GeminiMessage(
                                role = "model",
                                parts = result.rawModelParts.ifEmpty {
                                    listOf(JSONObject().put("text", result.text))
                                }
                            )
                        )
                        _isChatTyping.value = false
                        return@launch
                    }
                    is GeminiTurnResult.QueryFunctionCall -> {
                        // Drop any partial placeholder before running automatic read-only query
                        _chatMessages.update { list -> list.filterNot { it.id == streamMsgId } }
                        // Keep raw model parts intact with thoughtSignature
                        apiHistory.add(
                            GeminiMessage(
                                role = "model",
                                parts = result.rawModelParts
                            )
                        )

                        // Rule 6: Read-only query tools execute automatically without card
                        val responseParts = mutableListOf<JSONObject>()
                        val callsToExecute = result.allCalls.ifEmpty {
                            listOf(GeminiFunctionCallItem(result.functionName, result.arguments, true))
                        }

                        for (call in callsToExecute) {
                            val queryResultJson = executeQueryTool(call.name, call.arguments)
                            responseParts.add(
                                JSONObject().apply {
                                    put("functionResponse", JSONObject().apply {
                                        put("name", call.name)
                                        put("response", JSONObject().apply {
                                            put("resultado", queryResultJson)
                                        })
                                    })
                                }
                            )
                        }

                        // Rule 2: User turn with matching functionResponses for all calls in previous turn
                        apiHistory.add(
                            GeminiMessage(
                                role = "user",
                                parts = responseParts
                            )
                        )
                    }
                    is GeminiTurnResult.ActionProposalCall -> {
                        val interception = ShoppingAssistantStateMachine.inspectShoppingActionCalls(result.allCalls)
                        if (interception != null) {
                            // Close Gemini functionCall turn cleanly and ask for missing price(s) in text only
                            apiHistory.add(
                                GeminiMessage(
                                    role = "model",
                                    parts = result.rawModelParts
                                )
                            )
                            val missingCalls = result.allCalls.ifEmpty {
                                listOf(GeminiFunctionCallItem(result.toolName, result.arguments, false))
                            }
                            val pendingRespParts = missingCalls.map { call ->
                                JSONObject().apply {
                                    put("functionResponse", JSONObject().apply {
                                        put("name", call.name)
                                        put("response", JSONObject().apply {
                                            put("status", "pendiente_precio_usuario")
                                            put("mensaje", "Falta el precio explícito del usuario antes de confirmar.")
                                        })
                                    })
                                }
                            }
                            apiHistory.add(GeminiMessage(role = "user", parts = pendingRespParts))
                            apiHistory.add(
                                GeminiMessage(
                                    role = "model",
                                    parts = listOf(JSONObject().put("text", interception.questionText))
                                )
                            )
                            shoppingPriceState = interception.awaitingState
                            _chatMessages.update { list ->
                                list.filterNot { it.id == streamMsgId } + ChatMessage(
                                    sender = MessageSender.ASSISTANT,
                                    text = interception.questionText
                                )
                            }
                            _isChatTyping.value = false
                            return@launch
                        }

                        // Validate goal deposit/withdraw calls against live balances BEFORE showing confirm card
                        val goalValidationErrors = mutableListOf<String>()
                        val enrichedCalls = result.allCalls.map { call ->
                            when (call.name) {
                                "editar_producto_compra", "eliminar_producto_compra" -> {
                                    val providedName = (call.arguments["nombreProducto"]
                                        ?: call.arguments["productName"]
                                        ?: call.arguments["nuevoNombre"])?.toString()?.trim().orEmpty()
                                    val needsLookup = providedName.isBlank() || providedName.equals("Producto", ignoreCase = true)
                                    val itemId = call.arguments["id"]?.toString()?.toLongOrNull()
                                    if (needsLookup && itemId != null) {
                                        val dbItem = withContext(Dispatchers.IO) { database.shoppingDao().getItemById(itemId) }
                                        if (dbItem != null && dbItem.name.isNotBlank()) {
                                            call.copy(arguments = call.arguments + ("nombreProducto" to dbItem.name))
                                        } else {
                                            call
                                        }
                                    } else if (providedName.isNotBlank() && call.arguments["nombreProducto"] == null) {
                                        call.copy(arguments = call.arguments + ("nombreProducto" to providedName))
                                    } else {
                                        call
                                    }
                                }
                                "aportar_a_meta", "retirar_de_meta" -> {
                                    val isWd = call.name == "retirar_de_meta"
                                    val contextGoalId = _activeGoalChatContext.value?.goalId
                                    val metaId = call.arguments["metaId"]?.toString()?.toDoubleOrNull()?.toLong() ?: contextGoalId
                                    val gwp = if (metaId != null) {
                                        goalsWithProgressState.value.find { it.goal.id == metaId }
                                    } else {
                                        null
                                    }
                                    val amount = call.arguments["monto"]?.toString()?.toDoubleOrNull() ?: 0.0
                                    val avail = financialSummaryState.value.balance
                                    if (gwp == null) {
                                        goalValidationErrors.add("No encontré esa meta.")
                                        call
                                    } else {
                                        val errMsg = validateGoalMovement(
                                            isWithdrawal = isWd,
                                            amount = amount,
                                            savedAmount = gwp.savedAmount,
                                            availableBalance = avail,
                                            currencySymbol = currency
                                        )
                                        if (errMsg != null) {
                                            goalValidationErrors.add(errMsg)
                                            call
                                        } else {
                                            val newAvail = if (isWd) avail + amount else avail - amount
                                            val newSaved = if (isWd) (gwp.savedAmount - amount).coerceAtLeast(0.0) else gwp.savedAmount + amount
                                            call.copy(
                                                arguments = call.arguments + mapOf(
                                                    "metaId" to gwp.goal.id,
                                                    "metaNombre" to gwp.goal.name,
                                                    "_nuevoSaldoDisponible" to newAvail,
                                                    "_nuevoAhorradoMeta" to newSaved
                                                )
                                            )
                                        }
                                    }
                                }
                                else -> call
                            }
                        }

                        if (goalValidationErrors.isNotEmpty()) {
                            val combinedError = goalValidationErrors.joinToString("\n")
                            apiHistory.add(
                                GeminiMessage(
                                    role = "model",
                                    parts = result.rawModelParts
                                )
                            )
                            val invalidCalls = result.allCalls.ifEmpty {
                                listOf(GeminiFunctionCallItem(result.toolName, result.arguments, false))
                            }
                            val invalidRespParts = invalidCalls.map { call ->
                                JSONObject().apply {
                                    put("functionResponse", JSONObject().apply {
                                        put("name", call.name)
                                        put("response", JSONObject().apply {
                                            put("status", "validacion_rechazada")
                                            put("mensaje", combinedError)
                                        })
                                    })
                                }
                            }
                            apiHistory.add(GeminiMessage(role = "user", parts = invalidRespParts))
                            apiHistory.add(
                                GeminiMessage(
                                    role = "model",
                                    parts = listOf(JSONObject().put("text", combinedError))
                                )
                            )
                            _chatMessages.update { list ->
                                list.filterNot { it.id == streamMsgId } + ChatMessage(
                                    sender = MessageSender.ASSISTANT,
                                    text = combinedError
                                )
                            }
                            _isChatTyping.value = false
                            return@launch
                        }

                        val enrichedSummary = GeminiService.buildBatchActionSummary(enrichedCalls, currency)
                            .ifBlank { result.summary }
                        val enrichedFirstArgs = enrichedCalls.firstOrNull { !it.isQuery }?.arguments ?: result.arguments

                        val proposal = ChatActionProposal(
                            id = result.proposalId,
                            toolName = result.toolName,
                            summary = enrichedSummary,
                            isDestructive = result.isDestructive,
                            arguments = enrichedFirstArgs,
                            status = ActionStatus.PENDING,
                            allCalls = enrichedCalls,
                            hasPendingApiFunctionCall = true
                        )
                        _chatMessages.update { list ->
                            val filtered = list.filterNot { it.id == streamMsgId }
                            filtered + ChatMessage(
                                sender = MessageSender.ASSISTANT,
                                text = result.assistantText,
                                actionProposal = proposal
                            )
                        }

                        // Keep raw model parts intact with thoughtSignature
                        apiHistory.add(
                            GeminiMessage(
                                role = "model",
                                parts = result.rawModelParts
                            )
                        )

                        _isChatTyping.value = false
                        return@launch
                    }
                    is GeminiTurnResult.Error -> {
                        // Clean up empty streaming placeholder on error
                        _chatMessages.update { list ->
                            list.filterNot { it.id == streamMsgId && it.text.isBlank() }
                                .map { if (it.id == streamMsgId) it.copy(isStreaming = false) else it }
                        }
                        // Rule 7: If API returns 400 for turn order, sanitize and retry ONCE transparently
                        if (result.isTurnOrderError && !isRetry) {
                            val fixed = GeminiHistorySanitizer.sanitize(apiHistory)
                            apiHistory.clear()
                            apiHistory.addAll(fixed)
                            runGeminiChatTurn(maxSteps = maxSteps, isRetry = true)
                            return@launch
                        }

                        _chatErrorMessage.value = result.message
                        _chatErrorDetail.value = result.technicalDetail ?: result.message
                        _isChatTyping.value = false
                        return@launch
                    }
                }
            }
            _isChatTyping.value = false
        }
    }

    private sealed interface ProposalUndoStep {
        data class DeleteTransaction(val txId: Long) : ProposalUndoStep
        data class RestoreTransaction(val tx: TransactionEntity) : ProposalUndoStep
        data class ReinsertTransaction(val tx: TransactionEntity) : ProposalUndoStep
        data class DeleteGoal(val goalId: Long) : ProposalUndoStep
        data class RestoreGoal(val goal: GoalEntity) : ProposalUndoStep
        data class ReinsertGoalWithTransactions(
            val goal: GoalEntity,
            val transactions: List<TransactionEntity>
        ) : ProposalUndoStep
        data class DeleteShoppingList(val list: ShoppingListEntity) : ProposalUndoStep
        data class DeleteShoppingItem(val item: ShoppingItemEntity) : ProposalUndoStep
        data class RestoreShoppingItem(val item: ShoppingItemEntity) : ProposalUndoStep
        data class ReinsertShoppingItem(val item: ShoppingItemEntity) : ProposalUndoStep
    }

    private val proposalUndoSteps = mutableMapOf<String, List<ProposalUndoStep>>()

    private fun updateProposalStatus(
        proposalId: String,
        status: ActionStatus,
        resultText: String?,
        canUndo: Boolean? = null
    ) {
        _chatMessages.value = _chatMessages.value.map { msg ->
            if (msg.actionProposal?.id == proposalId) {
                msg.copy(
                    actionProposal = msg.actionProposal.copy(
                        status = status,
                        resultText = resultText,
                        canUndo = canUndo ?: msg.actionProposal.canUndo
                    )
                )
            } else {
                msg
            }
        }
    }

    fun confirmActionProposal(proposal: ChatActionProposal) {
        if (proposal.status != ActionStatus.PENDING) return
        val liveMsg = _chatMessages.value.firstOrNull { it.actionProposal?.id == proposal.id }
        if (liveMsg?.actionProposal?.status != ActionStatus.PENDING) return
        viewModelScope.launch {
            updateProposalStatus(proposal.id, ActionStatus.EXECUTING, "Ejecutando acción...")
            vibrateDevice()

            val calls = proposal.allCalls.ifEmpty {
                listOf(GeminiFunctionCallItem(proposal.toolName, proposal.arguments, false))
            }

            val responseParts = mutableListOf<JSONObject>()
            val addedItemsSummary = mutableListOf<String>()
            val undoSteps = mutableListOf<ProposalUndoStep>()
            val currency = settingsState.value.currencySymbol
            var actionCount = 0
            var successCount = 0
            var lastError: String? = null
            var createdShoppingListId: Long? = null

            for (call in calls) {
                if (call.isQuery) {
                    val qResult = executeQueryTool(call.name, call.arguments)
                    responseParts.add(
                        JSONObject().apply {
                            put("functionResponse", JSONObject().apply {
                                put("name", call.name)
                                put("response", JSONObject().apply {
                                    put("resultado", qResult)
                                })
                            })
                        }
                    )
                } else {
                    actionCount++
                    val effectiveArgs = if (
                        call.name == "agregar_producto_compra" &&
                        createdShoppingListId != null &&
                        (call.arguments["listaId"]?.toString()?.toLongOrNull() ?: 0L) <= 0L
                    ) {
                        call.arguments + ("listaId" to createdShoppingListId)
                    } else {
                        call.arguments
                    }

                    val execResult = executeActionTool(call.name, effectiveArgs)
                    if (execResult.success) {
                        successCount++
                        execResult.undoStep?.let { undoSteps.add(it) }
                        if (call.name == "crear_lista_compras") {
                            createdShoppingListId = execResult.details["id"]?.toString()?.toLongOrNull()
                        } else if (call.name == "agregar_producto_compra") {
                            val prod = execResult.details["nombre"]?.toString()
                                ?: effectiveArgs["nombreProducto"]?.toString()
                                ?: "Producto"
                            val qty = GeminiService.formatQuantity(execResult.details["cantidad"] ?: effectiveArgs["cantidad"])
                            val price = (execResult.details["precio"] ?: effectiveArgs["precioEstimado"])
                                ?.toString()?.toDoubleOrNull() ?: 0.0
                            addedItemsSummary.add("• $qty x $prod — ${GeminiService.formatExactCurrency(price, currency)}")
                        }
                    } else if (lastError == null) {
                        lastError = execResult.errorMessage
                    }

                    val resultStatus = if (execResult.success) "ejecutado" else "error"
                    val resultMsg = if (execResult.success) {
                        "Acción ejecutada con éxito"
                    } else {
                        execResult.errorMessage ?: "Ocurrió un error al ejecutar la acción"
                    }

                    val respObj = JSONObject().apply {
                        put("status", resultStatus)
                        put("mensaje", resultMsg)
                        for ((k, v) in execResult.details) {
                            put(k, v)
                        }
                    }
                    responseParts.add(
                        JSONObject().apply {
                            put("functionResponse", JSONObject().apply {
                                put("name", call.name)
                                put("response", respObj)
                            })
                        }
                    )
                }
            }

            val finalStatus = if (successCount > 0) ActionStatus.CONFIRMED else ActionStatus.CANCELLED
            val finalMsg = when {
                successCount == actionCount && actionCount > 1 -> "$successCount acciones ejecutadas con éxito"
                successCount > 0 && successCount < actionCount -> "$successCount de $actionCount acciones ejecutadas"
                successCount > 0 -> "Acción ejecutada con éxito"
                else -> lastError ?: "Ocurrió un error al ejecutar la acción"
            }
            val canUndo = finalStatus == ActionStatus.CONFIRMED && undoSteps.isNotEmpty()
            if (canUndo) {
                proposalUndoSteps[proposal.id] = undoSteps.toList()
            }
            updateProposalStatus(proposal.id, finalStatus, finalMsg, canUndo = canUndo)

            if (proposal.hasPendingApiFunctionCall) {
                apiHistory.add(
                    GeminiMessage(
                        role = "user",
                        parts = responseParts
                    )
                )
                runGeminiChatTurn(isRetry = false)
            } else {
                val replyText = if (successCount > 0 && addedItemsSummary.isNotEmpty()) {
                    if (addedItemsSummary.size == 1) {
                        "Listo, agregué a tu lista de compras:\n${addedItemsSummary.first()}"
                    } else {
                        "Listo, agregué los ${addedItemsSummary.size} productos a tu lista de compras:\n" +
                            addedItemsSummary.joinToString("\n")
                    }
                } else if (successCount > 0) {
                    "Listo, $finalMsg."
                } else {
                    lastError ?: "No se pudo completar la acción."
                }
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    sender = MessageSender.ASSISTANT,
                    text = replyText
                )
                apiHistory.add(GeminiMessage(role = "user", parts = listOf(JSONObject().put("text", "Confirmar"))))
                apiHistory.add(GeminiMessage(role = "model", parts = listOf(JSONObject().put("text", replyText))))
            }
        }
    }

    fun undoActionProposal(proposal: ChatActionProposal, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val steps = proposalUndoSteps.remove(proposal.id)
            if (steps.isNullOrEmpty()) {
                updateProposalStatus(proposal.id, proposal.status, proposal.resultText, canUndo = false)
                onDone(false)
                return@launch
            }
            val reverted = withContext(Dispatchers.IO) {
                try {
                    for (step in steps.asReversed()) {
                        when (step) {
                            is ProposalUndoStep.DeleteTransaction -> database.transactionDao().deleteById(step.txId)
                            is ProposalUndoStep.RestoreTransaction -> database.transactionDao().updateTransaction(step.tx)
                            is ProposalUndoStep.ReinsertTransaction -> database.transactionDao().insertTransaction(step.tx)
                            is ProposalUndoStep.DeleteGoal -> database.goalDao().deleteGoalById(step.goalId)
                            is ProposalUndoStep.RestoreGoal -> database.goalDao().updateGoal(step.goal)
                            is ProposalUndoStep.ReinsertGoalWithTransactions -> {
                                database.goalDao().insertGoal(step.goal)
                                if (step.transactions.isNotEmpty()) {
                                    database.transactionDao().insertTransactions(step.transactions)
                                }
                            }
                            is ProposalUndoStep.DeleteShoppingList -> database.shoppingDao().deleteShoppingList(step.list)
                            is ProposalUndoStep.DeleteShoppingItem -> database.shoppingDao().deleteShoppingItem(step.item)
                            is ProposalUndoStep.RestoreShoppingItem -> database.shoppingDao().updateShoppingItem(step.item)
                            is ProposalUndoStep.ReinsertShoppingItem -> database.shoppingDao().insertShoppingItem(step.item)
                        }
                    }
                    true
                } catch (_: Exception) {
                    false
                }
            }
            if (reverted) {
                updateProposalStatus(proposal.id, ActionStatus.UNDONE, "Deshecho", canUndo = false)
                apiHistory.add(
                    GeminiMessage(
                        role = "user",
                        parts = listOf(JSONObject().put("text", "Deshacer última acción confirmada"))
                    )
                )
                apiHistory.add(
                    GeminiMessage(
                        role = "model",
                        parts = listOf(JSONObject().put("text", "Listo, deshice la acción anterior."))
                    )
                )
            } else {
                updateProposalStatus(proposal.id, proposal.status, proposal.resultText, canUndo = false)
            }
            onDone(reverted)
        }
    }

    fun cancelActionProposal(proposal: ChatActionProposal) {
        viewModelScope.launch {
            proposalUndoSteps.remove(proposal.id)
            updateProposalStatus(proposal.id, ActionStatus.CANCELLED, "Descartado", canUndo = false)
            vibrateDevice()

            if (proposal.hasPendingApiFunctionCall) {
                val calls = proposal.allCalls.ifEmpty {
                    listOf(GeminiFunctionCallItem(proposal.toolName, proposal.arguments, false))
                }
                val responseParts = calls.map {
                    GeminiHistorySanitizer.createCancelledResponse(it.name, "cancelado_por_el_usuario")
                }

                apiHistory.add(
                    GeminiMessage(
                        role = "user",
                        parts = responseParts
                    )
                )

                runGeminiChatTurn(isRetry = false)
            } else {
                val cancelText = "Entendido, acción cancelada."
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    sender = MessageSender.ASSISTANT,
                    text = cancelText
                )
                apiHistory.add(GeminiMessage(role = "user", parts = listOf(JSONObject().put("text", "Cancelar"))))
                apiHistory.add(GeminiMessage(role = "model", parts = listOf(JSONObject().put("text", cancelText))))
            }
        }
    }

    private suspend fun executeQueryTool(name: String, args: Map<String, Any?>): String = withContext(Dispatchers.IO) {
        when (name) {
            "consultar_movimientos" -> {
                val mes = args["mes"]?.toString()?.toIntOrNull()
                val anio = args["anio"]?.toString()?.toIntOrNull()
                val tipo = args["tipo"]?.toString()?.takeIf { it.isNotBlank() }
                val limite = args["limite"]?.toString()?.toIntOrNull() ?: 20

                val allList = database.transactionDao().getAllTransactionsList()
                val cal = Calendar.getInstance()
                val filtered = allList.filter { tx ->
                    cal.timeInMillis = tx.dateMillis
                    val txMes = cal.get(Calendar.MONTH) + 1
                    val txAnio = cal.get(Calendar.YEAR)
                    val matchMes = mes == null || txMes == mes
                    val matchAnio = anio == null || txAnio == anio
                    val matchTipo = tipo == null || tx.type.equals(tipo, ignoreCase = true)
                    matchMes && matchAnio && matchTipo
                }.take(limite)

                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val arr = JSONArray()
                for (tx in filtered) {
                    arr.put(JSONObject().apply {
                        put("id", tx.id)
                        put("fecha", sdf.format(Date(tx.dateMillis)))
                        put("tipo", tx.type)
                        put("monto", tx.amount)
                        put("nota", tx.note)
                    })
                }
                arr.toString()
            }
            "consultar_resumen" -> {
                val cal = Calendar.getInstance()
                val mes = args["mes"]?.toString()?.toIntOrNull() ?: (cal.get(Calendar.MONTH) + 1)
                val anio = args["anio"]?.toString()?.toIntOrNull() ?: cal.get(Calendar.YEAR)

                val allList = database.transactionDao().getAllTransactionsList()
                var inc = 0.0
                var exp = 0.0
                for (tx in allList) {
                    cal.timeInMillis = tx.dateMillis
                    if ((cal.get(Calendar.MONTH) + 1) == mes && cal.get(Calendar.YEAR) == anio) {
                        when (tx.type) {
                            "INCOME" -> inc += tx.amount
                            "EXPENSE" -> exp += tx.amount
                        }
                    }
                }
                JSONObject().apply {
                    put("mes", mes)
                    put("anio", anio)
                    put("totalIngresos", inc)
                    put("totalGastos", exp)
                    put("balance", inc - exp)
                }.toString()
            }
            "listar_metas" -> {
                val goals = database.goalDao().getAllGoalsSync()
                val arr = JSONArray()
                for (g in goals) {
                    val txs = database.transactionDao().getTransactionsForGoalSync(g.id)
                    var saved = 0.0
                    for (t in txs) {
                        if (t.type == "SAVING_DEPOSIT") saved += t.amount
                        else if (t.type == "SAVING_WITHDRAW") saved -= t.amount
                    }
                    arr.put(JSONObject().apply {
                        put("id", g.id)
                        put("nombre", g.name)
                        put("emoji", g.emoji)
                        put("montoObjetivo", g.targetAmount)
                        put("ahorrado", saved)
                    })
                }
                arr.toString()
            }
            "listar_compras" -> {
                val lists = database.shoppingDao().getAllShoppingListsSync()
                val arr = JSONArray()
                for (l in lists) {
                    val items = database.shoppingDao().getItemsForListSync(l.id)
                    val itemsArr = JSONArray()
                    for (it in items) {
                        itemsArr.put(JSONObject().apply {
                            put("id", it.id)
                            put("nombre", it.name)
                            put("cantidad", it.quantity)
                            put("precioEstimado", it.unitPrice)
                            put("comprado", it.isPurchased)
                        })
                    }
                    arr.put(JSONObject().apply {
                        put("id", l.id)
                        put("nombre", l.name)
                        put("productos", itemsArr)
                    })
                }
                arr.toString()
            }
            "planificar_meta" -> {
                val contextGoalId = _activeGoalChatContext.value?.goalId
                val metaId = args["metaId"]?.toString()?.toDoubleOrNull()?.toLong() ?: contextGoalId
                val goal = if (metaId != null) {
                    database.goalDao().getGoalById(metaId)
                } else {
                    database.goalDao().getAllGoalsSync().firstOrNull()
                }
                if (goal == null) {
                    JSONObject().apply {
                        put("estado", "error")
                        put("mensaje", "No se encontró la meta para planificar.")
                    }.toString()
                } else {
                    val txs = database.transactionDao().getTransactionsForGoalSync(goal.id)
                    var saved = 0.0
                    for (t in txs) {
                        if (t.type == "SAVING_DEPOSIT") saved += t.amount
                        else if (t.type == "SAVING_WITHDRAW") saved -= t.amount
                    }
                    saved = saved.coerceAtLeast(0.0)
                    val remaining = (goal.targetAmount - saved).coerceAtLeast(0.0)
                    val currency = settingsState.value.currencySymbol
                    if (remaining <= 0.005) {
                        JSONObject().apply {
                            put("estado", "completada")
                            put("meta", goal.name)
                            put("faltante", 0.0)
                            put("mensaje", "La meta '${goal.name}' ya está completada.")
                        }.toString()
                    } else {
                        val modo = args["modo"]?.toString()?.uppercase(Locale.US).orEmpty()
                        val periodo = args["periodo"]?.toString()?.uppercase(Locale.US).orEmpty()
                            .ifBlank { "SEMANAL" }
                        val dateFmt = SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale("es", "MX"))

                        when (modo) {
                            "CUANDO_LLEGO" -> {
                                val montoPeriodo = args["montoPorPeriodo"]?.toString()?.toDoubleOrNull()
                                if (montoPeriodo == null || montoPeriodo <= 0.0) {
                                    JSONObject().apply {
                                        put("estado", "falta_dato")
                                        put("mensaje", "¿Cuánto planeas ahorrar en cada periodo?")
                                    }.toString()
                                } else {
                                    val periodos = ceil(remaining / montoPeriodo).toInt().coerceAtLeast(1)
                                    val targetCal = Calendar.getInstance()
                                    val unidadTexto = when (periodo) {
                                        "DIARIO" -> {
                                            targetCal.add(Calendar.DAY_OF_YEAR, periodos)
                                            if (periodos == 1) "día" else "días"
                                        }
                                        "QUINCENAL" -> {
                                            targetCal.add(Calendar.DAY_OF_YEAR, periodos * 14)
                                            if (periodos == 1) "quincena" else "quincenas"
                                        }
                                        "MENSUAL" -> {
                                            targetCal.add(Calendar.MONTH, periodos)
                                            if (periodos == 1) "mes" else "meses"
                                        }
                                        else -> {
                                            targetCal.add(Calendar.DAY_OF_YEAR, periodos * 7)
                                            if (periodos == 1) "semana" else "semanas"
                                        }
                                    }
                                    val fechaStr = dateFmt.format(targetCal.time)
                                    val fmtFaltante = CurrencyUtils.formatCompact(remaining, currency)
                                    val fmtMonto = CurrencyUtils.formatCompact(montoPeriodo, currency)
                                    JSONObject().apply {
                                        put("estado", "ok")
                                        put("meta", goal.name)
                                        put("faltante", remaining)
                                        put("montoPorPeriodo", montoPeriodo)
                                        put("periodo", periodo)
                                        put("cantidadPeriodos", periodos)
                                        put("unidadTexto", unidadTexto)
                                        put("fechaEstimada", fechaStr)
                                        put("mensaje", "Con $fmtFaltante faltantes y ahorrando $fmtMonto por ${unidadTexto.removeSuffix("s")}, llegarás en $periodos $unidadTexto (aprox. $fechaStr).")
                                    }.toString()
                                }
                            }
                            "CUANTO_AHORRAR" -> {
                                val todayCal = Calendar.getInstance()
                                val targetCal: Calendar? = run {
                                    val fechaStr = args["fechaObjetivo"]?.toString()?.trim().orEmpty()
                                    val mesObj = args["mesObjetivo"]?.toString()?.toIntOrNull()
                                    val anioObj = args["anioObjetivo"]?.toString()?.toIntOrNull()
                                    when {
                                        fechaStr.isNotEmpty() -> try {
                                            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(fechaStr)
                                            if (parsed != null) Calendar.getInstance().apply { time = parsed } else null
                                        } catch (_: Exception) { null }
                                        mesObj != null && mesObj in 1..12 -> {
                                            val cal = Calendar.getInstance()
                                            val currentYear = cal.get(Calendar.YEAR)
                                            val currentMonth = cal.get(Calendar.MONTH) + 1
                                            val resolvedYear = anioObj ?: if (mesObj <= currentMonth) currentYear + 1 else currentYear
                                            cal.set(Calendar.YEAR, resolvedYear)
                                            cal.set(Calendar.MONTH, mesObj - 1)
                                            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
                                            cal
                                        }
                                        else -> null
                                    }
                                }
                                if (targetCal == null) {
                                    JSONObject().apply {
                                        put("estado", "falta_dato")
                                        put("mensaje", "¿Para qué mes o fecha quieres llegar a tu meta?")
                                    }.toString()
                                } else {
                                    val diffMillis = (targetCal.timeInMillis - todayCal.timeInMillis).coerceAtLeast(86_400_000L)
                                    val diffDays = ceil(diffMillis / 86_400_000.0).toInt().coerceAtLeast(1)
                                    val (periodosRestantes, unidadPeriodo) = when (periodo) {
                                        "DIARIO" -> max(1, diffDays) to "día"
                                        "QUINCENAL" -> max(1, ceil(diffDays / 14.0).toInt()) to "quincena"
                                        "MENSUAL" -> max(1, ceil(diffDays / 30.0).toInt()) to "mes"
                                        else -> max(1, ceil(diffDays / 7.0).toInt()) to "semana"
                                    }
                                    val montoExactoSubido = ceil((remaining / periodosRestantes) * 100.0) / 100.0
                                    val montoEnteroSubido = ceil(remaining / periodosRestantes)
                                    val fechaStr = dateFmt.format(targetCal.time)
                                    val fmtFaltante = CurrencyUtils.formatCompact(remaining, currency)
                                    val fmtMontoEntero = CurrencyUtils.formatCompact(montoEnteroSubido, currency)
                                    JSONObject().apply {
                                        put("estado", "ok")
                                        put("meta", goal.name)
                                        put("faltante", remaining)
                                        put("fechaObjetivo", fechaStr)
                                        put("periodo", periodo)
                                        put("periodosRestantes", periodosRestantes)
                                        put("montoPorPeriodo", montoExactoSubido)
                                        put("montoPorPeriodoRedondeado", montoEnteroSubido)
                                        put("mensaje", "Para juntar $fmtFaltante antes del $fechaStr ($periodosRestantes ${if (periodosRestantes == 1) unidadPeriodo else if (unidadPeriodo == "mes") "meses" else "${unidadPeriodo}s"}), ahorra $fmtMontoEntero por $unidadPeriodo.")
                                    }.toString()
                                }
                            }
                            else -> {
                                JSONObject().apply {
                                    put("estado", "falta_dato")
                                    put("mensaje", "¿Quieres saber cuándo llegas con un monto por periodo o cuánto ahorrar para una fecha?")
                                }.toString()
                            }
                        }
                    }
                }
            }
            else -> "{}"
        }
    }

    private data class ToolExecutionResult(
        val success: Boolean,
        val details: Map<String, Any?> = emptyMap(),
        val errorMessage: String? = null,
        val undoStep: ProposalUndoStep? = null
    )

    private suspend fun executeActionTool(name: String, args: Map<String, Any?>): ToolExecutionResult = withContext(Dispatchers.IO) {
        try {
            when (name) {
                "agregar_movimiento" -> {
                    val tipo = args["tipo"]?.toString() ?: "EXPENSE"
                    val monto = args["monto"]?.toString()?.toDoubleOrNull()
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Monto no válido")
                    val nota = args["nota"]?.toString() ?: ""
                    val fechaStr = args["fecha"]?.toString()?.trim()

                    val dateMillis = if (!fechaStr.isNullOrBlank()) {
                        try {
                            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(fechaStr)?.time ?: System.currentTimeMillis()
                        } catch (_: Exception) {
                            System.currentTimeMillis()
                        }
                    } else {
                        System.currentTimeMillis()
                    }

                    val tx = TransactionEntity(
                        type = tipo,
                        amount = monto,
                        categoryId = "",
                        categoryName = "",
                        categoryEmoji = "",
                        note = nota,
                        dateMillis = dateMillis
                    )
                    val insertedId = database.transactionDao().insertTransaction(tx)
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    ToolExecutionResult(
                        success = true,
                        details = mapOf(
                            "id" to insertedId,
                            "tipo" to tipo,
                            "monto" to monto,
                            "nota" to nota,
                            "fecha" to sdf.format(dateMillis)
                        ),
                        undoStep = ProposalUndoStep.DeleteTransaction(insertedId)
                    )
                }
                "editar_movimiento" -> {
                    val id = args["id"]?.toString()?.toLongOrNull()
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "ID de movimiento no proporcionado")
                    val tx = database.transactionDao().getById(id)
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Movimiento no encontrado")
                    val monto = args["monto"]?.toString()?.toDoubleOrNull() ?: tx.amount
                    val nota = args["nota"]?.toString() ?: tx.note

                    val updated = tx.copy(amount = monto, note = nota)
                    database.transactionDao().updateTransaction(updated)
                    ToolExecutionResult(
                        success = true,
                        details = mapOf(
                            "id" to id,
                            "monto" to monto,
                            "nota" to nota
                        ),
                        undoStep = ProposalUndoStep.RestoreTransaction(tx)
                    )
                }
                "eliminar_movimiento" -> {
                    val id = args["id"]?.toString()?.toLongOrNull()
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "ID no válido")
                    val existing = database.transactionDao().getById(id)
                    database.transactionDao().deleteById(id)
                    ToolExecutionResult(
                        success = true,
                        details = mapOf("id" to id, "eliminado" to true),
                        undoStep = existing?.let { ProposalUndoStep.ReinsertTransaction(it) }
                    )
                }
                "crear_lista_compras" -> {
                    val nombre = args["nombre"]?.toString()?.trim() ?: "Lista de compras"
                    val list = ShoppingListEntity(name = nombre)
                    val listId = database.shoppingDao().insertShoppingList(list)
                    ToolExecutionResult(
                        success = true,
                        details = mapOf("id" to listId, "nombre" to nombre),
                        undoStep = ProposalUndoStep.DeleteShoppingList(list.copy(id = listId))
                    )
                }
                "agregar_producto_compra" -> {
                    val prodName = args["nombreProducto"]?.toString()?.trim()
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Nombre de producto requerido")
                    val cant = args["cantidad"]?.toString()?.toDoubleOrNull() ?: 1.0
                    val precio = args["precioEstimado"]?.toString()?.toDoubleOrNull() ?: 0.0
                    val listIdArg = args["listaId"]?.toString()?.toLongOrNull()

                    val targetListId = if (listIdArg != null && listIdArg > 0) {
                        listIdArg
                    } else {
                        val lists = database.shoppingDao().getAllShoppingListsSync()
                        lists.firstOrNull()?.id ?: database.shoppingDao().insertShoppingList(ShoppingListEntity(name = "Despensa"))
                    }

                    val item = ShoppingItemEntity(
                        listId = targetListId,
                        name = prodName,
                        quantity = cant,
                        unitPrice = precio
                    )
                    val itemId = database.shoppingDao().insertShoppingItem(item)
                    ToolExecutionResult(
                        success = true,
                        details = mapOf("id" to itemId, "nombre" to prodName, "cantidad" to cant, "precio" to precio),
                        undoStep = ProposalUndoStep.DeleteShoppingItem(item.copy(id = itemId))
                    )
                }
                "crear_meta" -> {
                    val nombre = args["nombre"]?.toString()?.trim()
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Nombre de meta requerido")
                    val monto = args["montoObjetivo"]?.toString()?.toDoubleOrNull()
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Monto objetivo requerido")
                    val emoji = args["emoji"]?.toString()?.trim()?.ifBlank { "🎯" } ?: "🎯"
                    val fechaLimiteStr = args["fechaLimite"]?.toString()?.trim()
                    val deadline = if (!fechaLimiteStr.isNullOrBlank()) {
                        try {
                            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(fechaLimiteStr)?.time
                        } catch (_: Exception) { null }
                    } else null
                    val goal = GoalEntity(
                        name = nombre,
                        emoji = emoji,
                        targetAmount = monto,
                        deadlineDateMillis = deadline
                    )
                    val metaId = database.goalDao().insertGoal(goal)
                    ToolExecutionResult(
                        success = true,
                        details = mapOf("id" to metaId, "nombre" to nombre, "montoObjetivo" to monto, "emoji" to emoji),
                        undoStep = ProposalUndoStep.DeleteGoal(metaId)
                    )
                }
                "editar_meta" -> {
                    val metaId = args["id"]?.toString()?.toLongOrNull()
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "ID de meta requerido")
                    val goal = database.goalDao().getGoalById(metaId)
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Meta no encontrada")
                    val nuevoNombre = args["nuevoNombre"]?.toString()?.trim() ?: goal.name
                    val nuevoMonto = args["nuevoMontoObjetivo"]?.toString()?.toDoubleOrNull() ?: goal.targetAmount
                    val nuevoEmoji = args["nuevoEmoji"]?.toString()?.trim()?.ifBlank { goal.emoji } ?: goal.emoji
                    val nuevaFechaStr = args["nuevaFechaLimite"]?.toString()?.trim()
                    val deadline = if (!nuevaFechaStr.isNullOrBlank()) {
                        try {
                            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(nuevaFechaStr)?.time
                        } catch (_: Exception) { goal.deadlineDateMillis }
                    } else goal.deadlineDateMillis

                    val updated = goal.copy(
                        name = nuevoNombre,
                        emoji = nuevoEmoji,
                        targetAmount = nuevoMonto,
                        deadlineDateMillis = deadline
                    )
                    database.goalDao().updateGoal(updated)
                    ToolExecutionResult(
                        success = true,
                        details = mapOf("id" to metaId, "nombre" to nuevoNombre, "montoObjetivo" to nuevoMonto),
                        undoStep = ProposalUndoStep.RestoreGoal(goal)
                    )
                }
                "eliminar_meta" -> {
                    val metaId = args["id"]?.toString()?.toLongOrNull()
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "ID de meta requerido")
                    val goal = database.goalDao().getGoalById(metaId)
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Meta no encontrada")
                    val goalTxs = database.transactionDao().getTransactionsForGoalSync(metaId)
                    database.transactionDao().deleteTransactionsByGoalId(metaId)
                    database.goalDao().deleteGoal(goal)
                    ToolExecutionResult(
                        success = true,
                        details = mapOf("id" to metaId, "nombre" to goal.name, "eliminado" to true),
                        undoStep = ProposalUndoStep.ReinsertGoalWithTransactions(goal, goalTxs)
                    )
                }
                "aportar_a_meta" -> {
                    val metaId = args["metaId"]?.toString()?.toDoubleOrNull()?.toLong() ?: _activeGoalChatContext.value?.goalId
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "ID de meta requerido")
                    val monto = args["monto"]?.toString()?.toDoubleOrNull()
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Monto no válido")
                    val goals = database.goalDao().getAllGoalsSync()
                    val goal = goals.firstOrNull { it.id == metaId }
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Meta no encontrada")
                    val goalTxs = database.transactionDao().getTransactionsForGoalSync(goal.id)
                    val savedNow = goalTxs.sumOf {
                        when (it.type) {
                            "SAVING_DEPOSIT" -> it.amount
                            "SAVING_WITHDRAW" -> -it.amount
                            else -> 0.0
                        }
                    }.coerceAtLeast(0.0)
                    val availNow = financialSummaryState.value.balance
                    val currency = settingsState.value.currencySymbol
                    val validationError = validateGoalMovement(
                        isWithdrawal = false,
                        amount = monto,
                        savedAmount = savedNow,
                        availableBalance = availNow,
                        currencySymbol = currency
                    )
                    if (validationError != null) {
                        return@withContext ToolExecutionResult(false, emptyMap(), validationError)
                    }
                    val nota = args["nota"]?.toString()?.trim()?.ifBlank { "Aporte a meta: ${goal.name}" } ?: "Aporte a meta: ${goal.name}"

                    val tx = TransactionEntity(
                        type = "SAVING_DEPOSIT",
                        amount = monto,
                        categoryId = "ahorro",
                        categoryName = "Ahorro",
                        categoryEmoji = "💰",
                        note = nota,
                        dateMillis = System.currentTimeMillis(),
                        goalId = goal.id,
                        goalName = goal.name
                    )
                    val txId = database.transactionDao().insertTransaction(tx)
                    ToolExecutionResult(
                        success = true,
                        details = mapOf(
                            "id" to txId,
                            "metaId" to goal.id,
                            "metaNombre" to goal.name,
                            "montoAportado" to monto,
                            "nuevoAhorradoMeta" to (savedNow + monto),
                            "nuevoSaldoDisponible" to (availNow - monto)
                        ),
                        undoStep = ProposalUndoStep.DeleteTransaction(txId)
                    )
                }
                "retirar_de_meta" -> {
                    val metaId = args["metaId"]?.toString()?.toDoubleOrNull()?.toLong() ?: _activeGoalChatContext.value?.goalId
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "ID de meta requerido")
                    val monto = args["monto"]?.toString()?.toDoubleOrNull()
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Monto no válido")
                    val goals = database.goalDao().getAllGoalsSync()
                    val goal = goals.firstOrNull { it.id == metaId }
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Meta no encontrada")
                    val goalTxs = database.transactionDao().getTransactionsForGoalSync(goal.id)
                    val savedNow = goalTxs.sumOf {
                        when (it.type) {
                            "SAVING_DEPOSIT" -> it.amount
                            "SAVING_WITHDRAW" -> -it.amount
                            else -> 0.0
                        }
                    }.coerceAtLeast(0.0)
                    val availNow = financialSummaryState.value.balance
                    val currency = settingsState.value.currencySymbol
                    val validationError = validateGoalMovement(
                        isWithdrawal = true,
                        amount = monto,
                        savedAmount = savedNow,
                        availableBalance = availNow,
                        currencySymbol = currency
                    )
                    if (validationError != null) {
                        return@withContext ToolExecutionResult(false, emptyMap(), validationError)
                    }
                    val nota = args["nota"]?.toString()?.trim()?.ifBlank { "Retiro de meta: ${goal.name}" } ?: "Retiro de meta: ${goal.name}"

                    val tx = TransactionEntity(
                        type = "SAVING_WITHDRAW",
                        amount = monto,
                        categoryId = "ahorro",
                        categoryName = "Ahorro",
                        categoryEmoji = "💸",
                        note = nota,
                        dateMillis = System.currentTimeMillis(),
                        goalId = goal.id,
                        goalName = goal.name
                    )
                    val txId = database.transactionDao().insertTransaction(tx)
                    ToolExecutionResult(
                        success = true,
                        details = mapOf(
                            "id" to txId,
                            "metaId" to goal.id,
                            "metaNombre" to goal.name,
                            "montoRetirado" to monto,
                            "nuevoAhorradoMeta" to (savedNow - monto).coerceAtLeast(0.0),
                            "nuevoSaldoDisponible" to (availNow + monto)
                        ),
                        undoStep = ProposalUndoStep.DeleteTransaction(txId)
                    )
                }
                "editar_producto_compra" -> {
                    val id = args["id"]?.toString()?.toLongOrNull()
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "ID de producto requerido")
                    val item = database.shoppingDao().getItemById(id)
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Producto no encontrado")
                    val requestedRename = args["nuevoNombre"]?.toString()?.trim()
                        ?.takeIf { it.isNotBlank() && !it.equals("Producto", ignoreCase = true) }
                    val candidateName = (args["nombreProducto"] ?: args["productName"])?.toString()?.trim()
                        ?.takeIf { it.isNotBlank() && !it.equals("Producto", ignoreCase = true) }
                    val nuevoNombre = requestedRename ?: candidateName ?: item.name
                    val nuevaCant = (args["nuevaCantidad"] ?: args["cantidad"])?.toString()?.toDoubleOrNull() ?: item.quantity
                    val nuevoPrecio = (args["nuevoPrecio"] ?: args["precioEstimado"])?.toString()?.toDoubleOrNull() ?: item.unitPrice
                    val comprado = args["comprado"]?.toString()?.toBooleanStrictOrNull() ?: item.isPurchased

                    database.shoppingDao().updateShoppingItem(
                        item.copy(
                            name = nuevoNombre,
                            quantity = nuevaCant,
                            unitPrice = nuevoPrecio,
                            isPurchased = comprado
                        )
                    )
                    ToolExecutionResult(
                        success = true,
                        details = mapOf("id" to id, "nombre" to nuevoNombre, "cantidad" to nuevaCant, "precio" to nuevoPrecio, "comprado" to comprado),
                        undoStep = ProposalUndoStep.RestoreShoppingItem(item)
                    )
                }
                "eliminar_producto_compra" -> {
                    val id = args["id"]?.toString()?.toLongOrNull()
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "ID de producto requerido")
                    val item = database.shoppingDao().getItemById(id)
                        ?: return@withContext ToolExecutionResult(false, emptyMap(), "Producto no encontrado")
                    database.shoppingDao().deleteShoppingItem(item)
                    ToolExecutionResult(
                        success = true,
                        details = mapOf("id" to id, "eliminado" to true),
                        undoStep = ProposalUndoStep.ReinsertShoppingItem(item)
                    )
                }
                "borrar_todos_los_movimientos" -> {
                    val respaldar = args["crearRespaldoPrevio"]?.toString()?.toBooleanStrictOrNull() ?: true
                    if (respaldar) {
                        try {
                            backupManager.createBackupJson()
                        } catch (_: Exception) { }
                    }
                    database.transactionDao().clearAllTransactions()
                    ToolExecutionResult(success = true, details = mapOf("eliminados" to true))
                }
                "cambiar_moneda" -> {
                    val sym = args["nuevoSimbolo"]?.toString()?.trim() ?: "$"
                    val code = when (sym) {
                        "€" -> "EUR"
                        "$" -> "MXN"
                        "US$" -> "USD"
                        else -> "MXN"
                    }
                    settingsRepository.setCurrency(code, sym)
                    ToolExecutionResult(success = true, details = mapOf("nuevoSimbolo" to sym, "codigo" to code))
                }
                else -> ToolExecutionResult(false, emptyMap(), "Herramienta no reconocida")
            }
        } catch (e: Exception) {
            ToolExecutionResult(false, emptyMap(), e.message ?: "Error al ejecutar la acción")
        }
    }

    // Cache management
    fun getAppCacheSizeBytes(context: Context): Long {
        return try {
            fun dirSize(dir: File?): Long {
                if (dir == null || !dir.exists()) return 0L
                var size = 0L
                dir.listFiles()?.forEach { file ->
                    size += if (file.isDirectory) dirSize(file) else file.length()
                }
                return size
            }
            dirSize(context.cacheDir) + dirSize(context.externalCacheDir)
        } catch (_: Exception) {
            0L
        }
    }

    fun clearAppCache(context: Context, onResult: (Long) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val initialSize = getAppCacheSizeBytes(context)
            try {
                fun deleteDir(dir: File?) {
                    if (dir == null || !dir.exists()) return
                    dir.listFiles()?.forEach { file ->
                        if (file.isDirectory) deleteDir(file)
                        file.delete()
                    }
                }
                deleteDir(context.cacheDir)
                deleteDir(context.externalCacheDir)
            } catch (_: Exception) {
                // ignore
            }
            val freed = initialSize.coerceAtLeast(0L)
            withContext(Dispatchers.Main) {
                vibrateDevice()
                onResult(freed)
            }
        }
    }

    suspend fun createBackupJson(): String = backupManager.createBackupJson()

    fun saveBackupToUri(uri: Uri, json: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = backupManager.saveBackupToUri(uri, json)
            if (success) {
                refreshLastBackupDate()
                vibrateDevice()
            }
            onResult(success)
        }
    }

    fun validateBackup(uri: Uri, onResult: (Result<BackupSummary>) -> Unit) {
        viewModelScope.launch {
            val result = backupManager.parseAndValidateBackup(uri)
            onResult(result)
        }
    }

    fun applyRestore(data: BackupData, replaceAll: Boolean, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = backupManager.applyRestore(data, replaceAll)
            if (success) {
                refreshLastBackupDate()
                _isMovementsGridView.value = prefs.getBoolean("movements_grid_view", false)
                _isCategoriesGridView.value = prefs.getBoolean("categories_grid_view", false)
                _isGoalsGridView.value = prefs.getBoolean("goals_grid_view", false)
                _reminderCustomMessage.value = com.example.util.ReminderHelper.getReminderMessage(getApplication<Application>())
                vibrateDevice()
            }
            onResult(success)
        }
    }

    fun vibrateDevice(customIntensity: String? = null, ignoreSetting: Boolean = false) {
        if (!ignoreSetting && settingsState.value.hapticLevel == "OFF") return
        val level = customIntensity ?: settingsState.value.hapticLevel
        if (level == "OFF") return

        try {
            val context = getApplication<Application>()
            val durationMs: Long = when (level) {
                "LOW" -> 15L
                "HIGH" -> 50L
                else -> 25L // MEDIUM
            }
            val amplitude: Int = when (level) {
                "LOW" -> 60
                "HIGH" -> 255
                else -> 150 // MEDIUM
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                when (level) {
                    "LOW" -> vibratorManager?.defaultVibrator?.vibrate(
                        VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                    )
                    "HIGH" -> vibratorManager?.defaultVibrator?.vibrate(
                        VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
                    )
                    else -> vibratorManager?.defaultVibrator?.vibrate(
                        VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                    )
                }
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(durationMs)
                }
            }
        } catch (_: Exception) {
            // ignore
        }
    }

    suspend fun generatePendingRecurringTransactions() {
        withContext(Dispatchers.IO) {
            val allRepeating = financeRepository.getAllRepeatingTransactions()
            if (allRepeating.isEmpty()) return@withContext

            val groups = allRepeating.groupBy { it.repeatGroupId }
            val nowCal = Calendar.getInstance()
            val todayYear = nowCal.get(Calendar.YEAR)
            val todayMonth = nowCal.get(Calendar.MONTH)

            for ((groupId, txs) in groups) {
                if (groupId.isNullOrBlank()) continue
                val template = txs.minByOrNull { it.dateMillis } ?: continue
                val interval = template.repeatInterval
                if (interval == "NONE") continue

                val existingDatesSet = txs.map {
                    val c = Calendar.getInstance().apply { timeInMillis = it.dateMillis }
                    "${c.get(Calendar.YEAR)}_${c.get(Calendar.MONTH)}_${c.get(Calendar.DAY_OF_MONTH)}"
                }.toSet()

                val newTransactions = mutableListOf<TransactionEntity>()

                when (interval) {
                    "DAILY" -> {
                        val curCal = Calendar.getInstance().apply { timeInMillis = template.dateMillis }
                        curCal.add(Calendar.DAY_OF_YEAR, 1)
                        while (curCal.timeInMillis <= nowCal.timeInMillis) {
                            val key = "${curCal.get(Calendar.YEAR)}_${curCal.get(Calendar.MONTH)}_${curCal.get(Calendar.DAY_OF_MONTH)}"
                            if (!existingDatesSet.contains(key)) {
                                newTransactions.add(
                                    template.copy(
                                        id = 0L,
                                        dateMillis = curCal.timeInMillis,
                                        createdAt = System.currentTimeMillis()
                                    )
                                )
                            }
                            curCal.add(Calendar.DAY_OF_YEAR, 1)
                        }
                    }
                    "WEEKLY" -> {
                        val curCal = Calendar.getInstance().apply { timeInMillis = template.dateMillis }
                        curCal.add(Calendar.WEEK_OF_YEAR, 1)
                        while (curCal.timeInMillis <= nowCal.timeInMillis) {
                            val key = "${curCal.get(Calendar.YEAR)}_${curCal.get(Calendar.MONTH)}_${curCal.get(Calendar.DAY_OF_MONTH)}"
                            if (!existingDatesSet.contains(key)) {
                                newTransactions.add(
                                    template.copy(
                                        id = 0L,
                                        dateMillis = curCal.timeInMillis,
                                        createdAt = System.currentTimeMillis()
                                    )
                                )
                            }
                            curCal.add(Calendar.WEEK_OF_YEAR, 1)
                        }
                    }
                    "MONTHLY" -> {
                        val startCal = Calendar.getInstance().apply { timeInMillis = template.dateMillis }
                        val targetDay = startCal.get(Calendar.DAY_OF_MONTH)
                        val curCal = (startCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }

                        while (curCal.get(Calendar.YEAR) < todayYear || (curCal.get(Calendar.YEAR) == todayYear && curCal.get(Calendar.MONTH) <= todayMonth)) {
                            val maxDays = curCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                            val actualDay = minOf(targetDay, maxDays)
                            curCal.set(Calendar.DAY_OF_MONTH, actualDay)

                            if (curCal.timeInMillis <= nowCal.timeInMillis) {
                                val key = "${curCal.get(Calendar.YEAR)}_${curCal.get(Calendar.MONTH)}_${curCal.get(Calendar.DAY_OF_MONTH)}"
                                if (!existingDatesSet.contains(key)) {
                                    newTransactions.add(
                                        template.copy(
                                            id = 0L,
                                            dateMillis = curCal.timeInMillis,
                                            createdAt = System.currentTimeMillis()
                                        )
                                    )
                                }
                            }
                            curCal.add(Calendar.MONTH, 1)
                        }
                    }
                    "CUSTOM" -> {
                        val daysList = template.customRepeatDays.split(",").mapNotNull { it.trim().toIntOrNull() }
                        if (daysList.isNotEmpty()) {
                            val startCal = Calendar.getInstance().apply { timeInMillis = template.dateMillis }
                            val curCal = (startCal.clone() as Calendar)

                            while (curCal.get(Calendar.YEAR) < todayYear || (curCal.get(Calendar.YEAR) == todayYear && curCal.get(Calendar.MONTH) <= todayMonth)) {
                                val maxDays = curCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                                for (day in daysList) {
                                    val actualDay = minOf(day, maxDays)
                                    val dayCal = (curCal.clone() as Calendar).apply {
                                        set(Calendar.DAY_OF_MONTH, actualDay)
                                    }
                                    if (dayCal.timeInMillis > template.dateMillis && dayCal.timeInMillis <= nowCal.timeInMillis) {
                                        val key = "${dayCal.get(Calendar.YEAR)}_${dayCal.get(Calendar.MONTH)}_${dayCal.get(Calendar.DAY_OF_MONTH)}"
                                        if (!existingDatesSet.contains(key)) {
                                            newTransactions.add(
                                                template.copy(
                                                    id = 0L,
                                                    dateMillis = dayCal.timeInMillis,
                                                    createdAt = System.currentTimeMillis()
                                                )
                                            )
                                        }
                                    }
                                }
                                curCal.add(Calendar.MONTH, 1)
                            }
                        }
                    }
                }

                if (newTransactions.isNotEmpty()) {
                    financeRepository.insertTransactions(newTransactions)
                }
            }
        }
    }

    init {
        viewModelScope.launch {
            financeRepository.ensureDefaultCategories()
            val listId = shoppingRepository.ensureDefaultList()
            if (_selectedListId.value == null) {
                _selectedListId.value = listId
            }
            if (!prefs.getBoolean("material_you_default_migrated_v1", false)) {
                settingsRepository.setDynamicColors(true)
                prefs.edit().putBoolean("material_you_default_migrated_v1", true).apply()
            }
            val storedSettings = settingsRepository.getSettingsSync()
            if (com.example.util.PinHasher.isLegacyPlainPin(storedSettings.pinCode)) {
                try {
                    val hashed = withContext(Dispatchers.Default) {
                        com.example.util.PinHasher.hashPin(storedSettings.pinCode)
                    }
                    settingsRepository.setPinSecurity(storedSettings.isPinEnabled, hashed)
                } catch (_: Exception) {
                    // Never clear or log the existing PIN if migration fails
                }
            }
            generatePendingRecurringTransactions()
            val currentSettings = settingsState.value
            if (currentSettings.remindersEnabled) {
                com.example.util.ReminderHelper.scheduleSavingsReminder(
                    context = application.applicationContext,
                    enabled = true,
                    timeStr = currentSettings.reminderTime,
                    frequency = currentSettings.reminderFrequency
                )
            }
        }
    }

    companion object {
        const val GOAL_AMOUNT_EPSILON = 0.005

        /**
         * Shared goal deposit/withdraw validation used by both GoalKeypadBottomSheet
         * and the AI assistant so both enforce identical rules.
         * Returns a localized Spanish error message when invalid, or null when valid.
         */
        fun validateGoalMovement(
            isWithdrawal: Boolean,
            amount: Double,
            savedAmount: Double,
            availableBalance: Double,
            currencySymbol: String
        ): String? {
            val safeAvail = availableBalance.coerceAtLeast(0.0)
            val safeSaved = savedAmount.coerceAtLeast(0.0)
            return when {
                amount <= GOAL_AMOUNT_EPSILON ->
                    "Ingresa un monto mayor a ${CurrencyUtils.formatCompact(0.0, currencySymbol)}."
                !isWithdrawal && safeAvail <= GOAL_AMOUNT_EPSILON ->
                    "No tienes saldo disponible para aportar."
                !isWithdrawal && amount > safeAvail + GOAL_AMOUNT_EPSILON ->
                    "No puedes aportar ${CurrencyUtils.formatCompact(amount, currencySymbol)}: supera tu saldo disponible (${CurrencyUtils.formatCompact(safeAvail, currencySymbol)})."
                isWithdrawal && safeSaved <= GOAL_AMOUNT_EPSILON ->
                    "No hay ahorro disponible para retirar de esta meta."
                isWithdrawal && amount > safeSaved + GOAL_AMOUNT_EPSILON ->
                    "No puedes retirar ${CurrencyUtils.formatCompact(amount, currencySymbol)}: supera el ahorro de esta meta (${CurrencyUtils.formatCompact(safeSaved, currencySymbol)})."
                else -> null
            }
        }
    }
}

data class GoalChatContext(
    val goalId: Long,
    val goalName: String,
    val targetAmount: Double,
    val savedAmount: Double,
    val remainingAmount: Double,
    val availableBalance: Double
)

data class FinanceSummary(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val totalSavingsMonth: Double = 0.0,
    val balance: Double = 0.0,
    val groupedTransactions: List<DayGroupedTransactions> = emptyList(),
    val categoryBreakdown: List<CategorySpent> = emptyList()
)

private fun groupTransactionsByDay(transactions: List<TransactionEntity>): List<DayGroupedTransactions> {
    val dayFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    val labelFormat = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "MX"))
    val todayCal = Calendar.getInstance()
    val todayKey = dayFormat.format(todayCal.time)
    val yesterdayCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    val yesterdayKey = dayFormat.format(yesterdayCal.time)

    val map = linkedMapOf<String, MutableList<TransactionEntity>>()
    val dateMap = mutableMapOf<String, Long>()

    for (tx in transactions) {
        val key = dayFormat.format(Date(tx.dateMillis))
        if (!map.containsKey(key)) {
            map[key] = mutableListOf()
            dateMap[key] = tx.dateMillis
        }
        map[key]?.add(tx)
    }

    return map.map { (key, list) ->
        val dateMillis = dateMap[key] ?: list.first().dateMillis
        val label = when (key) {
            todayKey -> "Hoy, " + SimpleDateFormat("d 'de' MMMM", Locale("es", "MX")).format(Date(dateMillis))
            yesterdayKey -> "Ayer, " + SimpleDateFormat("d 'de' MMMM", Locale("es", "MX")).format(Date(dateMillis))
            else -> {
                val formatted = labelFormat.format(Date(dateMillis))
                formatted.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("es", "MX")) else it.toString() }
            }
        }
        DayGroupedTransactions(
            dayLabel = label,
            dateMillis = dateMillis,
            transactions = list
        )
    }
}
