package com.example

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CommissionEntity
import com.example.ui.leads.safeContentPadding
import com.example.ui.shared.ControlsHeader
import com.example.ui.shared.StateWrapper
import com.example.ui.shared.bounceClick
import com.example.ui.theme.MobiWaveBlue
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommissionsScreen(viewModel: MainViewModel) {
    val commissions by viewModel.commissions.collectAsStateWithLifecycle()
    val activeRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isError by viewModel.isErrorSimulated.collectAsStateWithLifecycle()
    val withdrawnHistory by viewModel.withdrawnHistory.collectAsState()

    val context = LocalContext.current
    var showWithdrawSheet by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Earned Commissions, 1 = Redemptions

    // Filter commissions by role for the active views
    val filteredCommissions = commissions.filter {
        when (activeRole) {
            "Super Admin", "Regional Manager" -> true
            "Team Manager" -> it.role == "Team Manager" || it.role == "Agent"
            "Agent" -> it.role == "Agent"
            else -> it.role == activeRole
        }
    }

    val totalPaid = filteredCommissions.filter { it.status == "Paid" }.sumOf { it.amount }
    val totalPending = filteredCommissions.filter { it.status == "Pending" }.sumOf { it.amount }
    val totalApproved = filteredCommissions.filter { it.status == "Approved" }.sumOf { it.amount }

    // Deduct completed withdrawals from available approved balance
    val totalWithdrawnUsd = withdrawnHistory.sumOf { it["amount"]?.toDoubleOrNull() ?: 0.0 }
    val availableToWithdrawUsd = (totalApproved - totalWithdrawnUsd).coerceAtLeast(0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Wallet & Commissions", fontWeight = FontWeight.Bold, fontSize = 22.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.testTag("commissions_app_bar")
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        StateWrapper(
            isLoading = isLoading,
            isError = isError,
            isEmpty = filteredCommissions.isEmpty() && withdrawnHistory.isEmpty(),
            emptyTitle = "No Ledger Balance Found",
            emptyDescription = "Record Sales first to accrue pending/paid commissions.",
            emptyIcon = Icons.Filled.AccountBalanceWallet,
            onErrorRetry = { viewModel.toggleSimulatedError() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                ControlsHeader(viewModel)

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Earned Ledgers", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Wallet Claims (${withdrawnHistory.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        DetailedWalletCard(
                            role = activeRole,
                            totalPaid = totalPaid,
                            totalPending = totalPending,
                            totalApproved = totalApproved,
                            available = availableToWithdrawUsd,
                            onWithdrawnClick = { showWithdrawSheet = true }
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(16.dp)
                            ) {
                                SegmentedProportionIndicator(
                                    pendingAmount = totalPending,
                                    approvedAmount = totalApproved,
                                    paidAmount = totalPaid
                                )
                            }
                        }
                    }

                    if (selectedTab == 0) {
                        item {
                            Text(
                                text = "Automated Commission Income Stream",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        items(filteredCommissions) { commission ->
                            TransactionListItem(commission)
                        }
                    } else {
                        item {
                            Text(
                                text = "M-Pesa B2C Cashout History Logs",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        if (withdrawnHistory.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Filled.History, contentDescription = null, tint = MobiWaveBlue, modifier = Modifier.size(40.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("No cash transfers on file", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Text("Press ‘Withdraw’ inside wallet card to run sandbox API payouts.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        } else {
                            items(withdrawnHistory) { tx ->
                                WithdrawalHistoryItem(tx)
                            }
                        }
                    }
                }
            }
        }
    }

    // Cash Out Bottom Sheet dialog
    if (showWithdrawSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWithdrawSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .safeContentPadding() // avoid overlapping on view limits
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Withdraw Funds to M-Pesa",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Available Balance: KSh ${"%,.0f".format(availableToWithdrawUsd * 130)} ($${"%.2f".format(availableToWithdrawUsd)})",
                    fontSize = 13.sp,
                    color = MobiWaveBlue,
                    fontWeight = FontWeight.Bold
                )

                var amountText by remember { mutableStateOf("") }
                var selectedMethod by remember { mutableStateOf("M-Pesa B2C") }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount to withdraw (KES)") },
                    placeholder = { Text("e.g. 5000") },
                    prefix = { Text("KSh ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Select Payout Destination API:", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Mpesa
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedMethod = "M-Pesa B2C" },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedMethod == "M-Pesa B2C") Color(0xFFDCFCE7) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        border = if (selectedMethod == "M-Pesa B2C") androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF16A34A)) else null
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("M-Pesa B2C", fontWeight = FontWeight.Bold, color = if (selectedMethod == "M-Pesa B2C") Color(0xFF15803D) else MaterialTheme.colorScheme.onSurface)
                            Text("Instant Airtime/Cash", fontSize = 10.sp)
                        }
                    }

                    // Bank
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedMethod = "Equity Bank Transfer" },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedMethod == "Equity Bank Transfer") MobiWaveBlue.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        border = if (selectedMethod == "Equity Bank Transfer") androidx.compose.foundation.BorderStroke(2.dp, MobiWaveBlue) else null
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Bank Cashout", fontWeight = FontWeight.Bold, color = if (selectedMethod == "Equity Bank Transfer") MobiWaveBlue else MaterialTheme.colorScheme.onSurface)
                            Text("1-2 hours routing", fontSize = 10.sp)
                        }
                    }
                }

                Button(
                    onClick = {
                        val parsedUsd = (amountText.toDoubleOrNull() ?: 0.0) / 130.0
                        if (parsedUsd <= 0) {
                            Toast.makeText(context, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                        } else if (parsedUsd > availableToWithdrawUsd) {
                            Toast.makeText(context, "Amount exceeds your available balances!", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.requestWithdrawal(parsedUsd, selectedMethod)
                            showWithdrawSheet = false
                            Toast.makeText(context, "Withdrawal processed. Funds credited successfully!", Toast.LENGTH_LONG).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MobiWaveBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_withdrawal")
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Acquire Direct Cash Transfer", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun DetailedWalletCard(
    role: String,
    totalPaid: Double,
    totalPending: Double,
    totalApproved: Double,
    available: Double,
    onWithdrawnClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MobiWaveBlue, MobiWaveBlue.copy(alpha = 0.82f))
                    )
                )
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MobiWave Field Wallet Balance",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ROLE: $role",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "AVAILABLE FOR CASHOUT",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            
            // Available balance
            Text(
                text = "KSh ${"%,.0f".format(available * 130)}",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "$${"%,.2f".format(available)} USD",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Withdraw Button
            Button(
                onClick = onWithdrawnClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                enabled = available > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("withdraw_trigger_btn")
            ) {
                Text(
                    text = if (available > 0) "Withdraw Funds with M-Pesa Hook" else "Balances Cleared / Withdrawn",
                    color = MobiWaveBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(12.dp))

            // Paid, Pending and Approved Stats Row (Breakdown)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PENDING APPROVAL",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "KSh ${"%,.0f".format(totalPending * 130)}",
                        color = Color(0xFFFBBF24),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Column(modifier = Modifier.weight(1.2f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "APPROVED UNPAID",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "KSh ${"%,.0f".format(totalApproved * 130)}",
                        color = Color(0xFF93C5FD),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        text = "TOTAL PAID",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "KSh ${"%,.0f".format(totalPaid * 130)}",
                        color = Color(0xFF4ADE80),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun SegmentedProportionIndicator(
    pendingAmount: Double,
    approvedAmount: Double,
    paidAmount: Double,
    modifier: Modifier = Modifier
) {
    val total = pendingAmount + approvedAmount + paidAmount
    val pPct = if (total > 0) (pendingAmount / total).toFloat() else 0f
    val aPct = if (total > 0) (approvedAmount / total).toFloat() else 0f
    val paidPct = if (total > 0) (paidAmount / total).toFloat() else 0f

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Wallet Portfolio Breakdown",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
        ) {
            if (paidPct > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(paidPct.coerceAtLeast(0.01f))
                        .background(Color(0xFF16A34A))
                )
            }
            if (aPct > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(aPct.coerceAtLeast(0.01f))
                        .background(MobiWaveBlue)
                )
            }
            if (pPct > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(pPct.coerceAtLeast(0.01f))
                        .background(Color(0xFFFBBF24))
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Small legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendChip(color = Color(0xFF16A34A), label = "Paid (${"%.0f%%".format(paidPct * 100)})")
            LegendChip(color = MobiWaveBlue, label = "Approved (${"%.0f%%".format(aPct * 100)})")
            LegendChip(color = Color(0xFFFBBF24), label = "Pending (${"%.0f%%".format(pPct * 100)})")
        }
    }
}

@Composable
fun LegendChip(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun WithdrawalHistoryItem(tx: HashMap<String, String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDCFCE7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = tx["method"] ?: "M-Pesa B2C Payout",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = tx["date"] ?: "",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                val amount = tx["amount"]?.toDoubleOrNull() ?: 0.0
                Text(
                    text = "- KSh ${"%,.0f".format(amount * 130)}",
                    fontWeight = FontWeight.Black,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
                Text(
                    text = "Status: ${tx["status"]}",
                    color = StatusSuccess,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TransactionListItem(commission: CommissionEntity) {
    val statusColor = when (commission.status.lowercase()) {
        "paid" -> Color(0xFF16A34A)
        "approved" -> MobiWaveBlue
        else -> Color(0xFFF59E0B) // Pending
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick { },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(16.dp)
                )
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // High-contrast vertical accent strip on left
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(72.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(statusColor, statusColor.copy(alpha = 0.5f))
                        )
                    )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (commission.status == "Paid" || commission.status == "Approved") Icons.Filled.CheckCircle else Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = commission.recipientName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(statusColor.copy(alpha = 0.12f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = commission.status.uppercase(),
                                    color = statusColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Role: ${commission.role}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "KSh ${"%,.0f".format(commission.amount * 130)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$${"%.2f".format(commission.amount)}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
