package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.components.MoneyAnimationOverlay
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import com.example.ui.screens.DebtTabContent
import com.example.ui.components.RetroCalculatorDialog
import com.example.ui.components.playRetroClickSound
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CashTransaction
import com.example.ui.CashViewModel
import com.example.ui.components.AddTransactionDialog
import com.example.ui.components.DenominationCounterDialog
import com.example.ui.components.DoodleCard
import com.example.ui.components.DoodleHeader
import com.example.ui.components.NotebookDoodleCard
import com.example.ui.components.triggerPowerfulHaptic
import com.example.ui.components.scribblyBorder
import com.example.ui.components.ScribbleHighlight
import com.example.ui.components.ScribbleLineUnder
import com.example.ui.components.HandDrawnStar
import com.example.ui.components.HandDrawnHeart
import com.example.ui.components.HandDrawnSmiley
import com.example.ui.components.HandDrawnCurlyLoop
import com.example.ui.theme.RetroBurgundy
import com.example.ui.theme.RetroCoral
import com.example.ui.theme.RetroOutline
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.RetroYellow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: CashViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val balance by viewModel.totalBalance.collectAsStateWithLifecycle()
    val monthInflow by viewModel.cashInThisMonth.collectAsStateWithLifecycle()
    val monthOutflow by viewModel.cashOutThisMonth.collectAsStateWithLifecycle()

    val debts by viewModel.debts.collectAsStateWithLifecycle()
    val totalOwedToMe by viewModel.totalOwedToMe.collectAsStateWithLifecycle()
    val totalIOwe by viewModel.totalIOwe.collectAsStateWithLifecycle()

    // Smoothly animate counting up/down numbers
    val animatedBalance by animateFloatAsState(
        targetValue = balance.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "balance_counter"
    )
    val animatedInflow by animateFloatAsState(
        targetValue = monthInflow.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "inflow_counter"
    )
    val animatedOutflow by animateFloatAsState(
        targetValue = monthOutflow.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "outflow_counter"
    )

    var activeTab by remember { mutableStateOf("wallet") } // "wallet" or "history"
    var showAddDialog by remember { mutableStateOf(false) }
    var addIsIncomeByDefault by remember { mutableStateOf(false) } // Open directly as cash out or cash in
    var showCountDialog by remember { mutableStateOf(false) }
    var showCalculatorDialog by remember { mutableStateOf(false) }
    var transactionToDelete by remember { mutableStateOf<CashTransaction?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    // Money Add/Deduct celebrate animations state
    var activeAnimationType by remember { mutableStateOf<String?>(null) } // "income" or "expense"
    var lastAddedAmount by remember { mutableStateOf(0.0) }

    // Physical squishy-button-press interactions
    val cashInInteractionSource = remember { MutableInteractionSource() }
    val cashInPressed by cashInInteractionSource.collectIsPressedAsState()
    val cashInTranslation by animateDpAsState(
        targetValue = if (cashInPressed) 6.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "cash_in_press"
    )

    val cashOutInteractionSource = remember { MutableInteractionSource() }
    val cashOutPressed by cashOutInteractionSource.collectIsPressedAsState()
    val cashOutTranslation by animateDpAsState(
        targetValue = if (cashOutPressed) 6.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "cash_out_press"
    )

    val haptic = LocalHapticFeedback.current
    val context = androidx.compose.ui.platform.LocalContext.current

    Scaffold(
        bottomBar = {
            // Retro Doodle bottom navigation tab selector
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .border(
                            width = 2.5.dp,
                            color = RetroOutline,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .background(color = Color.White, shape = RoundedCornerShape(18.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // WALLET TAB BUTTON
                    val isWalletActive = activeTab == "wallet"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                color = if (isWalletActive) RetroYellow else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .border(
                                width = if (isWalletActive) 2.dp else 0.dp,
                                color = if (isWalletActive) RetroOutline else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                triggerPowerfulHaptic(haptic)
                                activeTab = "wallet"
                            }
                            .testTag("tab_wallet"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = RetroOutline,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "WALLET",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp
                                ),
                                color = RetroOutline
                            )
                        }
                    }

                    // DEBT TAB BUTTON
                    val isDebtActive = activeTab == "debt"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                color = if (isDebtActive) RetroYellow else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .border(
                                width = if (isDebtActive) 2.dp else 0.dp,
                                color = if (isDebtActive) RetroOutline else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                triggerPowerfulHaptic(haptic)
                                activeTab = "debt"
                            }
                            .testTag("tab_debt"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Handshake,
                                contentDescription = null,
                                tint = RetroOutline,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "DEBT",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp
                                ),
                                color = RetroOutline
                            )
                        }
                    }

                    // HISTORY TAB BUTTON
                    val isHistoryActive = activeTab == "history"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                color = if (isHistoryActive) RetroYellow else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .border(
                                width = if (isHistoryActive) 2.dp else 0.dp,
                                color = if (isHistoryActive) RetroOutline else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                triggerPowerfulHaptic(haptic)
                                activeTab = "history"
                            }
                            .testTag("tab_history"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = RetroOutline,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "LOGS",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp
                                ),
                                color = RetroOutline
                            )
                        }
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Main Content Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeTab == "wallet",
                    enter = fadeIn(animationSpec = tween(350)) + slideInHorizontally(animationSpec = tween(350)) { -it / 3 },
                    exit = fadeOut(animationSpec = tween(350)) + slideOutHorizontally(animationSpec = tween(350)) { -it / 3 }
                ) {
                    // WALLET COMPONENT VIEW (MAIN DASHBOARD)
                    Box(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
                        ) {
                    // Header Title
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                ScribbleHighlight(
                                    highlightColor = RetroYellow.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                ) {
                                    Text(
                                        text = "CASH NOTEBOOK",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 24.sp
                                        ),
                                        color = RetroOutline
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "100% PRIVATE • OFFLINE ONLY",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RetroOutline.copy(alpha = 0.5f)
                                )
                            }
                            
                            // Highly custom scribbly doodles next to the main title
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(start = 8.dp)
                            ) {
                                HandDrawnStar(
                                    modifier = Modifier.size(24.dp),
                                    color = RetroYellow
                                )
                                HandDrawnCurlyLoop(
                                    modifier = Modifier.size(28.dp),
                                    color = RetroOutline
                                )
                            }
                        }
                    }

                    // Big Playful Notebook Balance Banner Card
                    item {
                        NotebookDoodleCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "CASH IN HAND",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    color = RetroOutline.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "₹${formatCurrency(animatedBalance.toDouble())}",
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = RetroOutline,
                                    modifier = Modifier.testTag("total_balance_text")
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(RetroOutline)
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            // Custom exact labels at the end of the month
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Deposited Item
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "money deposited this month",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = RetroOutline.copy(alpha = 0.6f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "₹${formatCurrency(animatedInflow.toDouble())}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black
                                        ),
                                        color = RetroTeal
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Used Item
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "money used this month",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = RetroOutline.copy(alpha = 0.6f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "₹${formatCurrency(animatedOutflow.toDouble())}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black
                                        ),
                                        color = RetroCoral
                                    )
                                }
                            }
                        }
                    }

                    // GIGANTIC BUTTONS FOR CASH IN AND CASH OUT
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                Text(
                                    text = "TAP TO RECORD CASH",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = RetroOutline
                                )
                                HandDrawnStar(
                                    modifier = Modifier.size(18.dp),
                                    color = RetroYellow
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // GIANT CASH IN (+) BUTTON
                                Box(modifier = Modifier.weight(1f)) {
                                    // 3D Shadow
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(96.dp)
                                            .offset(6.dp, 6.dp)
                                            .background(
                                                color = RetroOutline,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                    )
                                    // Foreground button
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(96.dp)
                                            .offset(cashInTranslation, cashInTranslation)
                                            .background(
                                                color = RetroTeal,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .scribblyBorder(
                                                color = RetroOutline,
                                                strokeWidth = 2.5.dp,
                                                cornerRadius = 16.dp
                                            )
                                            .clickable(
                                                interactionSource = cashInInteractionSource,
                                                indication = null
                                            ) {
                                                triggerPowerfulHaptic(haptic)
                                                addIsIncomeByDefault = true
                                                showAddDialog = true
                                            }
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowDownward,
                                            contentDescription = "Cash In",
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "CASH IN (+)",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Black,
                                                fontSize = 14.sp
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }

                                // GIANT CASH OUT (-) BUTTON
                                Box(modifier = Modifier.weight(1f)) {
                                    // 3D Shadow
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(96.dp)
                                            .offset(6.dp, 6.dp)
                                            .background(
                                                color = RetroOutline,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                    )
                                    // Foreground button
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(96.dp)
                                            .offset(cashOutTranslation, cashOutTranslation)
                                            .background(
                                                color = RetroCoral,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .scribblyBorder(
                                                color = RetroOutline,
                                                strokeWidth = 2.5.dp,
                                                cornerRadius = 16.dp
                                            )
                                            .clickable(
                                                interactionSource = cashOutInteractionSource,
                                                indication = null
                                            ) {
                                                triggerPowerfulHaptic(haptic)
                                                addIsIncomeByDefault = false
                                                showAddDialog = true
                                            }
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowUpward,
                                            contentDescription = "Cash Out",
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "CASH OUT (-)",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Black,
                                                fontSize = 14.sp
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                        // FLOATING CALCULATOR ICON BUTTON AT BOTTOM RIGHT ABOVE TASKBAR
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(bottom = 16.dp, end = 20.dp)
                        ) {
                            // 3D Retro Shadow
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .offset(3.dp, 3.dp)
                                    .background(RetroOutline, shape = RoundedCornerShape(14.dp))
                            )
                            // Main Button
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(RetroYellow, shape = RoundedCornerShape(14.dp))
                                    .border(2.dp, RetroOutline, shape = RoundedCornerShape(14.dp))
                                    .clickable {
                                        triggerPowerfulHaptic(haptic)
                                        playRetroClickSound()
                                        showCalculatorDialog = true
                                    }
                                    .testTag("wallet_calculator_fab"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Calculate,
                                    contentDescription = "Quick Calculator",
                                    tint = RetroOutline,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }

            androidx.compose.animation.AnimatedVisibility(
                visible = activeTab == "debt",
                enter = fadeIn(animationSpec = tween(350)) + slideInHorizontally(animationSpec = tween(350)) { it / 3 },
                exit = fadeOut(animationSpec = tween(350)) + slideOutHorizontally(animationSpec = tween(350)) { it / 3 }
            ) {
                DebtTabContent(
                    debts = debts,
                    totalOwedToMe = totalOwedToMe,
                    totalIOwe = totalIOwe,
                    onAddDebt = { personName, amount, type, note, dueDate ->
                        viewModel.addDebt(personName, amount, type, note, dueDate)
                    },
                    onToggleSettled = { debt, recordAsCash ->
                        viewModel.toggleDebtSettled(debt, recordAsCash)
                    },
                    onDeleteDebt = { debt ->
                        viewModel.deleteDebt(debt)
                    }
                )
            }

            androidx.compose.animation.AnimatedVisibility(
                    visible = activeTab == "history",
                    enter = fadeIn(animationSpec = tween(350)) + slideInHorizontally(animationSpec = tween(350)) { it / 3 },
                    exit = fadeOut(animationSpec = tween(350)) + slideOutHorizontally(animationSpec = tween(350)) { it / 3 }
                ) {
                    // HISTORY COMPONENT VIEW (SEPARATE TAB FOR LOGS)
                var searchQuery by remember { mutableStateOf("") }
                
                val filteredTransactions = remember(transactions, searchQuery) {
                    if (searchQuery.isBlank()) {
                        transactions
                    } else {
                        transactions.filter {
                            it.category.contains(searchQuery, ignoreCase = true) ||
                            it.note.contains(searchQuery, ignoreCase = true)
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
                ) {
                    // Header with Clear All Reset button
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DoodleHeader(
                                text = "CASH LOGS",
                                fontSize = 24
                            )

                            if (transactions.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        triggerPowerfulHaptic(haptic)
                                        showClearConfirm = true
                                    },
                                    modifier = Modifier
                                        .border(
                                            width = 2.dp,
                                            color = RetroOutline,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .background(Color.White, shape = RoundedCornerShape(10.dp))
                                        .size(40.dp)
                                        .testTag("clear_all_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Clear All",
                                        tint = RetroCoral
                                    )
                                }
                            }
                        }
                    }

                    // Playful doodle search text field
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    "Search by note or category...",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = RetroOutline.copy(alpha = 0.4f))
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = RetroOutline
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Clear search",
                                            tint = RetroOutline
                                        )
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RetroOutline,
                                unfocusedBorderColor = RetroOutline,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                                .border(width = 0.5.dp, color = Color.Transparent, shape = RoundedCornerShape(12.dp))
                                .testTag("search_input"),
                            singleLine = true
                        )
                    }

                    // Dynamic transaction list rows
                    if (filteredTransactions.isEmpty()) {
                        item {
                            EmptyLogsView(searchQuery = searchQuery)
                        }
                    } else {
                        items(filteredTransactions, key = { it.id }) { transaction ->
                            TransactionDoodleRow(
                                transaction = transaction,
                                onDeleteClick = {
                                    triggerPowerfulHaptic(haptic)
                                    transactionToDelete = transaction
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

    // Modal Add Transaction
    if (showAddDialog) {
        AddTransactionDialog(
            onDismissRequest = { showAddDialog = false },
            initialIsIncome = addIsIncomeByDefault,
            onSaveTransaction = { amount, type, category, note ->
                viewModel.addTransaction(amount, type, category, note)
                lastAddedAmount = amount
                activeAnimationType = if (type == "IN") "income" else "expense"
                com.example.ui.components.triggerCoinFeedback(context)
            }
        )
    }

    // Modal Denomination Counter
    if (showCountDialog) {
        DenominationCounterDialog(
            onDismissRequest = { showCountDialog = false },
            onSaveAndReconcile = { totalComputed ->
                viewModel.reconcileBalance(totalComputed)
                com.example.ui.components.triggerCoinFeedback(context)
            }
        )
    }

    // Modal Retro Quick Calculator
    if (showCalculatorDialog) {
        RetroCalculatorDialog(
            onDismissRequest = { showCalculatorDialog = false }
        )
    }

    // Interactive custom delete dialog
    transactionToDelete?.let { transaction ->
        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            title = {
                Text(
                    text = "DELETE LOG ENTRY?",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = RetroOutline
                )
            },
            text = {
                Text(
                    text = "Confirm removal of physical cash log for ₹${transaction.amount} (${transaction.category})? Your cash balance will be updated.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = RetroOutline
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        triggerPowerfulHaptic(haptic)
                        viewModel.deleteTransaction(transaction)
                        transactionToDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text(
                        "DELETE",
                        fontWeight = FontWeight.Black,
                        color = RetroCoral
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionToDelete = null }) {
                    Text(
                        "CANCEL",
                        fontWeight = FontWeight.Bold,
                        color = RetroOutline.copy(alpha = 0.6f)
                    )
                }
            },
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .border(width = 2.5.dp, color = RetroOutline, shape = RoundedCornerShape(18.dp))
                .testTag("delete_confirm_dialog")
        )
    }

    // Interactive custom clear all database reset dialog
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = {
                Text(
                    text = "RESET ALL DATA?",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = RetroOutline
                )
            },
            text = {
                Text(
                    text = "This will permanently wipe all local cash registers, physical logs, and transaction history. This cannot be undone.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = RetroOutline
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        triggerPowerfulHaptic(haptic)
                        viewModel.clearAllData()
                        showClearConfirm = false
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text(
                        "RESET ALL",
                        fontWeight = FontWeight.Black,
                        color = RetroCoral
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(
                        "CANCEL",
                        fontWeight = FontWeight.Bold,
                        color = RetroOutline.copy(alpha = 0.6f)
                    )
                }
            },
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.border(
                width = 2.5.dp,
                color = RetroOutline,
                shape = RoundedCornerShape(18.dp)
            )
        )
    }

    // Animated Money Celebration Overlay!
    activeAnimationType?.let { animationType ->
        MoneyAnimationOverlay(
            amount = lastAddedAmount,
            isIncome = animationType == "income",
            onFinished = { activeAnimationType = null }
        )
    }
}

@Composable
fun TransactionDoodleRow(
    transaction: CashTransaction,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isIncome = transaction.type == "IN"
    val amountColor = if (isIncome) RetroTeal else RetroCoral
    val amountSign = if (isIncome) "+ ₹" else "- ₹"

    // Smooth subtle entry slide & scale animation
    val scale = remember { Animatable(0.85f) }
    val alpha = remember { Animatable(0f) }
    
    LaunchedEffect(transaction.id) {
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300)
            )
        }
    }

    DoodleCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .graphicsLayer(
                scaleX = scale.value,
                scaleY = scale.value,
                alpha = alpha.value
            )
            .testTag("transaction_item_${transaction.id}"),
        backgroundColor = Color.White
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Playful Rounded Category Badge
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            color = amountColor.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(width = 1.8.dp, color = RetroOutline, shape = RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getCategoryIcon(transaction.category),
                        contentDescription = transaction.category,
                        tint = RetroOutline,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Log description details using typewriter typography
                Column {
                    Text(
                        text = if (transaction.note.isNotBlank()) transaction.note.uppercase() else transaction.category.uppercase(),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = RetroOutline
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (transaction.note.isNotBlank()) {
                            Text(
                                text = transaction.category.uppercase(),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = amountColor,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                        Text(
                            text = formatTimestamp(transaction.timestamp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = RetroOutline.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            // Price badge and delete control
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "$amountSign${formatCurrency(transaction.amount)}",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = amountColor,
                    modifier = Modifier.padding(end = 4.dp)
                )

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("delete_transaction_button_${transaction.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete entry",
                        tint = RetroOutline.copy(alpha = 0.35f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyLogsView(
    searchQuery: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(color = RetroYellow.copy(alpha = 0.15f), shape = RoundedCornerShape(16.dp))
                .border(width = 2.dp, color = RetroOutline, shape = RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = RetroOutline,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (searchQuery.isNotEmpty()) "NO MATCHES FOUND" else "NO TRANSACTIONS LOGGED",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = RetroOutline,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (searchQuery.isNotEmpty()) {
                "We couldn't find any transactions Matching \"$searchQuery\" in your offline records."
            } else {
                "Your physical notebook logbook is completely clean! Switch back to WALLET and tap Cash In/Out to create entries."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = RetroOutline.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}

// Category Icon matching with keyword parsing for typed entries
fun getCategoryIcon(category: String): ImageVector {
    val clean = category.trim().lowercase()
    return when {
        // Inflows
        clean.contains("salary") || clean.contains("pay") || clean.contains("bonus") || clean.contains("wage") || clean.contains("income") || clean.contains("job") -> Icons.Default.Payments
        clean.contains("allowance") || clean.contains("gift") || clean.contains("present") || clean.contains("reward") -> Icons.Default.CardGiftcard
        clean.contains("atm") || clean.contains("withdrawal") || clean.contains("withdraw") || clean.contains("bank") -> Icons.Default.LocalAtm
        clean.contains("refund") || clean.contains("cashback") || clean.contains("return") -> Icons.AutoMirrored.Filled.Undo
        
        // Outflows
        clean.contains("food") || clean.contains("drink") || clean.contains("cafe") || clean.contains("coffee") || clean.contains("restaurant") || clean.contains("lunch") || clean.contains("dinner") || clean.contains("tea") || clean.contains("chai") || clean.contains("pizza") || clean.contains("burger") || clean.contains("eat") || clean.contains("snack") || clean.contains("maggi") -> Icons.Default.Restaurant
        clean.contains("grocery") || clean.contains("groceries") || clean.contains("milk") || clean.contains("vegetables") || clean.contains("fruit") || clean.contains("market") || clean.contains("egg") || clean.contains("bread") -> Icons.Default.ShoppingCart
        clean.contains("fuel") || clean.contains("petrol") || clean.contains("diesel") || clean.contains("gas") || clean.contains("transport") || clean.contains("taxi") || clean.contains("cab") || clean.contains("uber") || clean.contains("ola") || clean.contains("auto") || clean.contains("car") || clean.contains("bike") || clean.contains("metro") || clean.contains("bus") -> Icons.Default.DirectionsCar
        clean.contains("shopping") || clean.contains("clothes") || clean.contains("shirt") || clean.contains("pant") || clean.contains("shoe") || clean.contains("dress") || clean.contains("mall") || clean.contains("bag") || clean.contains("buy") -> Icons.Default.LocalMall
        clean.contains("entertainment") || clean.contains("movie") || clean.contains("netflix") || clean.contains("ticket") || clean.contains("game") || clean.contains("show") || clean.contains("play") || clean.contains("concert") || clean.contains("fun") -> Icons.Default.ConfirmationNumber
        clean.contains("medical") || clean.contains("health") || clean.contains("doctor") || clean.contains("medicine") || clean.contains("med") || clean.contains("pill") || clean.contains("hospital") || clean.contains("clinic") -> Icons.Default.MedicalServices
        clean.contains("rent") || clean.contains("bill") || clean.contains("electricity") || clean.contains("water") || clean.contains("wifi") || clean.contains("house") || clean.contains("flat") || clean.contains("utility") -> Icons.Default.HomeWork
        clean.contains("reconciliation") || clean.contains("adjust") || clean.contains("count") || clean.contains("scale") -> Icons.Default.Scale
        else -> Icons.Default.Money
    }
}

// Formats
fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun formatCurrency(amount: Double): String {
    return if (amount % 1.0 == 0.0) {
        String.format(Locale.getDefault(), "%,.0f", amount)
    } else {
        String.format(Locale.getDefault(), "%,.2f", amount)
    }
}
