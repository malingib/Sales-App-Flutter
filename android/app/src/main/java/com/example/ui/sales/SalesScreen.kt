package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.MobiWaveBlue
import com.example.data.LeadEntity
import com.example.data.ProductEntity
import com.example.data.SaleEntity
import com.example.data.ImeiEntity
import com.example.ui.shared.ControlsHeader
import com.example.ui.shared.StateWrapper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(
    viewModel: MainViewModel,
    preselectedLeadId: String? = null,
    onSaleClick: (String) -> Unit = {}
) {
    val sales by viewModel.sales.collectAsStateWithLifecycle()
    val leads by viewModel.leads.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val imeiItems by viewModel.imeiItems.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isError by viewModel.isErrorSimulated.collectAsStateWithLifecycle()

    var showAddSaleSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Trigger showing add sale sheet if a pre-selected lead id is forwarded
    LaunchedEffect(preselectedLeadId) {
        if (!preselectedLeadId.isNullOrEmpty()) {
            showAddSaleSheet = true
        }
    }

    if (showAddSaleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSaleSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            AddSaleSheetContent(
                leads = leads,
                products = products,
                imeiItems = imeiItems,
                preselectedLeadId = preselectedLeadId,
                onSave = { leadId, productId, amount, paymentStatus, imei ->
                    viewModel.addSale(leadId, productId, amount, paymentStatus, imei)
                    showAddSaleSheet = false
                },
                onCancel = { showAddSaleSheet = false }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Closed Sales", fontWeight = FontWeight.Bold, fontSize = 24.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.testTag("sales_top_app_bar")
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSaleSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_sale_fab")
            ) {
                Icon(Icons.Filled.Add, "Close Sale")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        StateWrapper(
            isLoading = isLoading,
            isError = isError,
            isEmpty = sales.isEmpty(),
            emptyTitle = "No Phone Sales Logged",
            emptyDescription = "Record a closed smartphone sale with an agent to view here.",
            emptyIcon = Icons.Filled.PointOfSale,
            onErrorRetry = { viewModel.toggleSimulatedError() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                ControlsHeader(viewModel)

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(sales) { sale ->
                        val lead = leads.find { it.id == sale.leadId }
                        val product = products.find { it.id == sale.productId }
                        SaleCard(
                            sale = sale,
                            lead = lead,
                            product = product,
                            onClick = { onSaleClick(sale.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SaleCard(
    sale: SaleEntity,
    lead: LeadEntity?,
    product: ProductEntity?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("sale_card_${sale.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MobiWaveBlue.copy(alpha = 0.02f),
                            Color.Transparent
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.2f)) {
                    Text(
                        text = lead?.customerName ?: "Unknown Customer",
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        letterSpacing = (-0.25).sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Phone: ${lead?.customerPhone ?: "No Phone"}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
                PaymentStatusChip(sale.paymentStatus)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1.2f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MobiWaveBlue.copy(alpha = 0.12f))
                            .padding(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Smartphone,
                            contentDescription = null,
                            tint = MobiWaveBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = product?.let { "${it.brand} ${it.model}" } ?: "Unknown Phone Model",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "KSh ${"%,.0f".format(sale.amount * 130)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = MobiWaveBlue,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "$${"%,.2f".format(sale.amount)} USD",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            androidx.compose.material3.HorizontalDivider(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                    )
                    Text(
                        text = "MobiWave SMS active dispatch",
                        fontSize = 11.sp,
                        color = Color(0xFF10B981),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.1.sp
                    )
                }
                Text(
                    text = sale.dateString.ifBlank { "Just now" },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun PaymentStatusChip(status: String) {
    val (bgColor, textColor) = when (status.lowercase()) {
        "completed", "paid", "delivered", "success" -> Color(0xFF10B981).copy(alpha = 0.12f) to Color(0xFF10B981)
        "pending", "confirmed", "partial" -> Color(0xFFF59E0B).copy(alpha = 0.12f) to Color(0xFFF59E0B)
        else -> Color(0xFFF43F5E).copy(alpha = 0.12f) to Color(0xFFF43F5E)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = status.uppercase(),
            color = textColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSaleSheetContent(
    leads: List<LeadEntity>,
    products: List<ProductEntity>,
    imeiItems: List<ImeiEntity>,
    preselectedLeadId: String?,
    onSave: (String, String, Double, String, String) -> Unit,
    onCancel: () -> Unit
) {
    // Attempt automatic initial selection based on forwarded lead parameter
    val initialLead = leads.find { it.id == preselectedLeadId }
    
    var selectedLead by remember { mutableStateOf<LeadEntity?>(initialLead) }
    var selectedProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var selectedImeiEntity by remember { mutableStateOf<ImeiEntity?>(null) }
    var paymentStatus by remember { mutableStateOf("Pending") }
    var leadExpanded by remember { mutableStateOf(false) }
    var productExpanded by remember { mutableStateOf(false) }
    var imeiExpanded by remember { mutableStateOf(false) }

    // Filter available IMEI units for the selected model
    val availableImeis = imeiItems.filter { 
        it.model.equals(selectedProduct?.model, ignoreCase = true) && 
        it.status != "Sold" 
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Record Closed Phone Sale", fontSize = 20.sp, fontWeight = FontWeight.Bold)

        // Lead drop down selection
        Text("Select Lead Persona", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        ExposedDropdownMenuBox(
            expanded = leadExpanded,
            onExpandedChange = { leadExpanded = !leadExpanded }
        ) {
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor().testTag("sale_lead_select"),
                value = selectedLead?.customerName ?: "Select lead...",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = leadExpanded) }
            )
            ExposedDropdownMenu(
                expanded = leadExpanded,
                onDismissRequest = { leadExpanded = false }
            ) {
                if (leads.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No active leads found") },
                        onClick = {}
                    )
                } else {
                    leads.forEach { lead ->
                        DropdownMenuItem(
                            text = { Text("${lead.customerName} (${lead.status})") },
                            onClick = {
                                selectedLead = lead
                                leadExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Product drop down selection
        Text("Select Phone Catalog Model", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        ExposedDropdownMenuBox(
            expanded = productExpanded,
            onExpandedChange = { productExpanded = !productExpanded }
        ) {
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor().testTag("sale_product_select"),
                value = selectedProduct?.let { "${it.brand} ${it.model}" } ?: "Select phone model...",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = productExpanded) }
            )
            ExposedDropdownMenu(
                expanded = productExpanded,
                onDismissRequest = { productExpanded = false }
            ) {
                products.forEach { p ->
                    DropdownMenuItem(
                        text = { Text("${p.brand} ${p.model} - $${"%.2f".format(p.price)}") },
                        onClick = {
                            selectedProduct = p
                            selectedImeiEntity = null // Reset selection on change
                            productExpanded = false
                        }
                    )
                }
            }
        }

        // Physical IMEI unit selection
        if (selectedProduct != null) {
            Text("Select Physical IMEI (From Product Stock)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            ExposedDropdownMenuBox(
                expanded = imeiExpanded,
                onExpandedChange = { imeiExpanded = !imeiExpanded }
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor().testTag("sale_imei_select"),
                    value = selectedImeiEntity?.let { "IMEI: ${it.imei} (${it.status})" } ?: "Select trackable unit...",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = imeiExpanded) }
                )
                ExposedDropdownMenu(
                    expanded = imeiExpanded,
                    onDismissRequest = { imeiExpanded = false }
                ) {
                    if (availableImeis.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No available IMEI units for this model") },
                            onClick = {}
                        )
                    } else {
                        availableImeis.forEach { item ->
                            val label = buildString {
                                append("IMEI: ${item.imei}")
                                if (item.assignedAgent.isNotEmpty()) append(" (Agent: ${item.assignedAgent})")
                                else if (item.assignedTeamManager.isNotEmpty()) append(" (TM: ${item.assignedTeamManager})")
                            }
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedImeiEntity = item
                                    imeiExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Payment status selection
        Text("Initial Payment Progress Status", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Pending", "Confirmed", "Paid").forEach { status ->
                val isSelected = paymentStatus == status
                val color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color)
                        .clickable { paymentStatus = status }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = status,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Pricing card
        Spacer(modifier = Modifier.height(4.dp))
        selectedProduct?.let { p ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Auto Commission Calculation", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Agent Payout: $${"%.2f".format(p.commissionAgent)} (KSh ${"%,.0f".format(p.commissionAgent * 130)})", fontSize = 13.sp)
                    Text("Manager Margin: $${"%.2f".format(p.commissionManager)} (KSh ${"%,.0f".format(p.commissionManager * 130)})", fontSize = 13.sp)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            androidx.compose.material3.OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            androidx.compose.material3.Button(
                onClick = {
                    val l = selectedLead
                    val p = selectedProduct
                    if (l != null && p != null) {
                        onSave(l.id, p.id, p.price, paymentStatus, selectedImeiEntity?.imei ?: "")
                    }
                },
                enabled = selectedLead != null && selectedProduct != null,
                modifier = Modifier.weight(1f).testTag("save_sale_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Save Sale")
            }
        }
    }
}
