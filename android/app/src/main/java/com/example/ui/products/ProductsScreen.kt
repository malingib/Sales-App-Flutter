package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.MainViewModel
import com.example.data.ProductEntity
import com.example.data.ImeiEntity
import com.example.data.MovementLogEntity
import com.example.ui.shared.ControlsHeader
import com.example.ui.shared.StateWrapper
import com.example.ui.theme.MobiWaveBlue
import com.example.ui.theme.SalesCorpGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(viewModel: MainViewModel) {
    val products by viewModel.products.collectAsStateWithLifecycle()
    val imeiItems by viewModel.imeiItems.collectAsStateWithLifecycle()
    val movementLogs by viewModel.movementLogs.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isError by viewModel.isErrorSimulated.collectAsStateWithLifecycle()
    val activeRole by viewModel.currentRole.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) } // 0 = Catalog, 1 = IMEI Inventory

    // Model Catalog Filters
    var selectedBrandFilter by remember { mutableStateOf("All") }
    val brands = listOf("All", "Samsung", "Tecno", "Infinix", "Xiaomi", "Oppo")

    // Filter products based on active role and selected brand
    val roleFilteredProducts = when (activeRole) {
        "Agent" -> products.filter { it.assignedAgent == "Samuel Agent" || it.assignedAgent.isBlank() }
        "Team Manager" -> products.filter { it.assignedTeamManager == "Sarah Manager" || it.assignedTeamManager.isBlank() }
        else -> products
    }

    val filteredProducts = if (selectedBrandFilter == "All") {
        roleFilteredProducts
    } else {
        roleFilteredProducts.filter { it.brand.equals(selectedBrandFilter, ignoreCase = true) }
    }

    // IMEI Inventory Filters
    var imeiSearchQuery by remember { mutableStateOf("") }
    var imeiStatusFilter by remember { mutableStateOf("All") }
    val imeiStatuses = listOf("All", "In Stock", "With TM", "With Agent", "Sold", "Defective")

    val roleFilteredImeis = when (activeRole) {
        "Agent" -> imeiItems.filter { it.assignedAgent == "Samuel Agent" }
        "Team Manager" -> imeiItems.filter { it.assignedTeamManager == "Sarah Manager" }
        else -> imeiItems
    }

    val filteredImeis = roleFilteredImeis.filter { item ->
        val matchesStatus = if (imeiStatusFilter == "All") {
            true
        } else {
            item.status.equals(imeiStatusFilter, ignoreCase = true)
        }
        
        val matchesSearch = if (imeiSearchQuery.isBlank()) {
            true
        } else {
            item.imei.contains(imeiSearchQuery, ignoreCase = true) ||
            item.serialNumber.contains(imeiSearchQuery, ignoreCase = true) ||
            item.brand.contains(imeiSearchQuery, ignoreCase = true) ||
            item.model.contains(imeiSearchQuery, ignoreCase = true)
        }
        
        matchesStatus && matchesSearch
    }

    var selectedProductForDetail by remember { mutableStateOf<ProductEntity?>(null) }
    var selectedImeiForDetail by remember { mutableStateOf<ImeiEntity?>(null) }
    var showAddProductDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = if (selectedTab == 0) "Smartphone Catalog" else "IMEI Inventory Tracker", 
                        fontWeight = FontWeight.Black, 
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ) 
                },
                actions = {
                    if (activeRole == "Regional Manager" || activeRole == "Super Admin") {
                        Button(
                            onClick = { showAddProductDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MobiWaveBlue),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Product", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            if (activeRole == "Regional Manager" || activeRole == "Super Admin") {
                FloatingActionButton(
                    onClick = { showAddProductDialog = true },
                    containerColor = MobiWaveBlue,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_product_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add New Catalog Product")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        val emptyCheck = if (selectedTab == 0) filteredProducts.isEmpty() else filteredImeis.isEmpty()
        val emptyTitleString = if (selectedTab == 0) "No Smartphones Found" else "No IMEI Stock Found"
        val emptyDescString = if (selectedTab == 0) "No models currently logged under the brand: $selectedBrandFilter." else "No units match your search or filters."

        StateWrapper(
            isLoading = isLoading,
            isError = isError,
            isEmpty = emptyCheck,
            emptyTitle = emptyTitleString,
            emptyDescription = emptyDescString,
            emptyIcon = Icons.Filled.ShoppingCart,
            onErrorRetry = { viewModel.toggleSimulatedError() }
        ) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                ControlsHeader(viewModel)

                // Sub tabs selection
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MobiWaveBlue
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Model Catalog", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("IMEI Inventory", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                    )
                }

                if (selectedTab == 0) {
                    // MODEL CATALOG TAB
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        brands.forEach { brand ->
                            val isSelected = selectedBrandFilter == brand
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        if (isSelected) MobiWaveBlue else MaterialTheme.colorScheme.surface
                                            .copy(alpha = 0.5f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { selectedBrandFilter = brand }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = brand,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredProducts) { product ->
                            ProductListItem(
                                product = product,
                                activeRole = activeRole,
                                onClick = { selectedProductForDetail = product }
                            )
                        }
                    }
                } else {
                    // IMEI INVENTORY TAB
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = imeiSearchQuery,
                            onValueChange = { imeiSearchQuery = it },
                            placeholder = { Text("Search IMEI, Serial, Model...", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = MobiWaveBlue, modifier = Modifier.size(18.dp)) },
                            trailingIcon = {
                                if (imeiSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { imeiSearchQuery = "" }) {
                                        Icon(Icons.Default.Clear, null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("mw_search_bar"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MobiWaveBlue,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                            )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        imeiStatuses.forEach { status ->
                            val isSelected = imeiStatusFilter == status
                            val chipBg = when (status) {
                                "In Stock" -> Color(0xFFE8F5E9)
                                "With TM" -> Color(0xFFFFF3E0)
                                "With Agent" -> Color(0xFFE3F2FD)
                                "Sold" -> Color(0xFFF3E5F5)
                                "Defective" -> Color(0xFFFFEBEE)
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val chipTextCol = when (status) {
                                "In Stock" -> Color(0xFF2E7D32)
                                "With TM" -> Color(0xFFE65100)
                                "With Agent" -> Color(0xFF1565C0)
                                "Sold" -> Color(0xFF6A1B9A)
                                "Defective" -> Color(0xFFC62828)
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) MobiWaveBlue else chipBg.copy(alpha = 0.5f))
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) Color.Transparent else chipTextCol.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { imeiStatusFilter = status }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = status,
                                    color = if (isSelected) Color.White else chipTextCol,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredImeis) { imeiItem ->
                            ImeiItemCard(
                                item = imeiItem,
                                activeRole = activeRole,
                                onCardClick = { selectedImeiForDetail = imeiItem },
                                onAssignToAgent = { agentName ->
                                    viewModel.assignTo(imeiItem.imei, agentName, "Sarah Manager", "Sarah Manager")
                                },
                                onTransferToAgent = { agentName ->
                                    viewModel.transferItem(imeiItem.imei, imeiItem.assignedAgent, agentName, "Sarah Manager")
                                },
                                onAssignToTM = { tmName ->
                                    viewModel.assignTo(imeiItem.imei, tmName, "Regional Manager", "Regional Manager")
                                },
                                onMarkDefective = {
                                    viewModel.updateStatus(imeiItem.imei, "Defective", "Marked defective in stock check", "Sarah Manager")
                                },
                                onRepairItem = {
                                    viewModel.updateStatus(imeiItem.imei, "In Stock", "Returned to stock after review", "Sarah Manager")
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedImeiForDetail != null) {
        val imeiObj = selectedImeiForDetail!!
        val filteredLogs = movementLogs.filter { it.imei == imeiObj.imei }
        _ItemDetailSheet(
            item = imeiObj,
            logsList = filteredLogs,
            onDismiss = { selectedImeiForDetail = null }
        )
    }

    // Add Product Modal Sheet Dialogue for Regional Manager
    if (showAddProductDialog) {
        AddProductDialog(
            onDismiss = { showAddProductDialog = false },
            onSave = { brand, model, priceKsh, dailyKsh, weeklyKsh, agentCommKsh, managerCommKsh, imeiText, assignedTM ->
                // Convert back from Ksh to standard baseline USD
                val priceUsd = priceKsh / 130.0
                val dailyUsd = dailyKsh / 130.0
                val weeklyUsd = weeklyKsh / 130.0
                val agentUsd = agentCommKsh / 130.0
                val managerUsd = managerCommKsh / 130.0
                viewModel.addProduct(
                    brand = brand,
                    model = model,
                    priceUsd = priceUsd,
                    commissionAgentUsd = agentUsd,
                    commissionManagerUsd = managerUsd,
                    dailyPaymentUsd = dailyUsd,
                    weeklyPaymentUsd = weeklyUsd,
                    imeiNumbersList = imeiText,
                    assignedTeamManager = assignedTM
                )
                showAddProductDialog = false
            }
        )
    }

    // Detail Specification Dialog
    if (selectedProductForDetail != null) {
        val product = selectedProductForDetail!!
        AlertDialog(
            onDismissRequest = { selectedProductForDetail = null },
            confirmButton = {
                TextButton(onClick = { selectedProductForDetail = null }) {
                    Text("Close", color = MobiWaveBlue, fontWeight = FontWeight.Bold)
                }
            },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Device Specs & Assignments",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = MobiWaveBlue
                    )
                }
            },
            text = {
                ProductDetailContent(
                    product = product,
                    activeRole = activeRole,
                    onAssignAgent = { agentName ->
                        viewModel.assignProductToAgent(product, agentName)
                        selectedProductForDetail = null
                    },
                    onCollectStock = {
                        viewModel.collectProduct(product)
                        selectedProductForDetail = null
                    }
                )
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun ProductListItem(
    product: ProductEntity,
    activeRole: String,
    onClick: () -> Unit
) {
    // Parse IMEIs count for stock badge
    val imeiList = product.imeiNumbers.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    val stockCount = imeiList.size

    val kshPrice = product.price * 130
    val dailyKsh = if (product.dailyPayment > 0.0) product.dailyPayment * 130 else (kshPrice / 300)
    val weeklyKsh = if (product.weeklyPayment > 0.0) product.weeklyPayment * 130 else (dailyKsh * 7)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("product_list_item_${product.model.replace(" ", "_")}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // First Row: Device Logo + Name & Stock Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MobiWaveBlue.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = product.brand.take(1).uppercase(),
                            color = MobiWaveBlue,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = product.model,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = product.brand,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // STOCK BADGE
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (stockCount > 0) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (stockCount > 0) "$stockCount In Stock" else "Out of Stock",
                        color = if (stockCount > 0) Color(0xFF2E7D32) else Color(0xFFC62828),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(14.dp))

            // Pricing Row: Big blue for Total, small side-by-side below for daily / weekly
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Total Cash Payout label
                Text(
                    text = "TOTAL CLIENT WILL PAY",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                
                // Real cash all in Ksh. Big blue.
                Text(
                    text = "KSh ${"%,.0f".format(kshPrice)}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = MobiWaveBlue,
                    modifier = Modifier.testTag("big_blue_payout")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Daily & Weekly payment layouts row below
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Daily
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "DAILY PLAN",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "KSh ${"%,.0f".format(dailyKsh)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Weekly
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "WEEKLY PLAN",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "KSh ${"%,.0f".format(weeklyKsh)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Quick Role context feedback showing who's got assignment
            val hasTM = product.assignedTeamManager.isNotEmpty()
            val hasAgent = product.assignedAgent.isNotEmpty()
            if (hasTM || hasAgent) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.TurnedIn,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = buildString {
                            if (hasTM) append("TM: ${product.assignedTeamManager}")
                            if (hasAgent) append(" ➔ Agent: ${product.assignedAgent}")
                            if (product.isCollected) append(" (Collected)") else if (hasAgent) append(" (Pending Collection)")
                        },
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun ProductDetailContent(
    product: ProductEntity,
    activeRole: String,
    onAssignAgent: (String) -> Unit,
    onCollectStock: () -> Unit
) {
    val imeiList = product.imeiNumbers.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    val stockCount = imeiList.size

    val kshPrice = product.price * 130
    val dailyKsh = if (product.dailyPayment > 0.0) product.dailyPayment * 130 else (kshPrice / 300)
    val weeklyKsh = if (product.weeklyPayment > 0.0) product.weeklyPayment * 130 else (dailyKsh * 7)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Specifications Heading Card style
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MobiWaveBlue.copy(alpha = 0.04f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, MobiWaveBlue.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "${product.brand} ${product.model}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Stock Badger
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SalesCorpGold.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "STOCK COUNT: $stockCount UNITS",
                            color = SalesCorpGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                    if (product.isCollected) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE8F5E9))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "COLLECTED BY AGENT",
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Cash Prices
        Column {
            Text(
                text = "PAYMENT PLAN SCHEME:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Total Price: KSh ${"%,.0f".format(kshPrice)}",
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = MobiWaveBlue
            )
            Text(
                text = "Daily Instalment: KSh ${"%,.0f".format(dailyKsh)} per day",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Weekly instalment: KSh ${"%,.0f".format(weeklyKsh)} per week",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // IMEI Number catalog
        Column {
            Text(
                text = "INVENTORY IMEI CODE LISTING:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (imeiList.isEmpty()) {
                Text("No IMEIs allocated to this card.", fontSize = 13.sp, color = Color.Red)
            } else {
                imeiList.forEachIndexed { i, imei ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "${i + 1}. IMEI unit: $imei", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = "Available", color = Color(0xFF2E7D32), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

        // Commissions Layout
        Column {
            Text(
                text = "SALES COMMISSIONS STRUCTURE:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Agent Payout: KSh ${"%,.0f".format(product.commissionAgent * 130)}",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Manager Margin: KSh ${"%,.0f".format(product.commissionManager * 130)}",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }

        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

        // Ownership and Action assignments based on active Sandbox Roles
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "LOGISTICS CHAIN STATUS:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Assigned Team Manager: ${product.assignedTeamManager.ifBlank { "Unassigned" }}",
                fontSize = 13.sp
            )
            Text(
                text = "Assigned Field Agent: ${product.assignedAgent.ifBlank { "Waiting for assignation" }}",
                fontSize = 13.sp
            )

            // Dynamic Action Button to Assign to Agent (Visible only to Team Manager role)
            if (activeRole == "Team Manager" || activeRole == "Super Admin") {
                Spacer(modifier = Modifier.height(8.dp))
                var selectedAgent by remember { mutableStateOf("Samuel Agent") }
                val agents = listOf("Samuel Agent", "Grace Agent", "Alex Agent")
                var expanded by remember { mutableStateOf(false) }

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Selected Agent: $selectedAgent")
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        agents.forEach { agent ->
                            DropdownMenuItem(
                                text = { Text(agent) },
                                onClick = {
                                    selectedAgent = agent
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = { onAssignAgent(selectedAgent) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MobiWaveBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Assign Smartphone to $selectedAgent", fontWeight = FontWeight.Bold)
                }
            }

            // Dynamic Action Button to Collect Stock (Visible only to Agent role)
            if (activeRole == "Agent" || activeRole == "Super Admin") {
                if (product.assignedAgent.isNotEmpty()) {
                    if (!product.isCollected) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onCollectStock,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MobiWaveBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = "Collect", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Collect This Stock & Sell", color = Color.White, fontWeight = FontWeight.Black)
                        }
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE8F5E9))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Stock Collected. Active in your Sales inventory.",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "This smartphone has not been assigned to you by your Team Manager yet. Ask Sarah Manager to assign it.",
                        color = Color.Red,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductDialog(
    onDismiss: () -> Unit,
    onSave: (
        brand: String, model: String, priceKsh: Double,
        dailyKsh: Double, weeklyKsh: Double, agentCommKsh: Double, managerCommKsh: Double,
        imeiText: String, assignedTM: String
    ) -> Unit
) {
    var brand by remember { mutableStateOf("Samsung") }
    val brands = listOf("Samsung", "Tecno", "Infinix", "Xiaomi", "Oppo")
    var isBrandExpanded by remember { mutableStateOf(false) }

    var model by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var dailyText by remember { mutableStateOf("") }
    var weeklyText by remember { mutableStateOf("") }
    var agentCommText by remember { mutableStateOf("") }
    var managerCommText by remember { mutableStateOf("") }
    var imeiText by remember { mutableStateOf("") }

    var assignedTM by remember { mutableStateOf("Sarah Manager") }
    val managersList = listOf("Sarah Manager", "David Team_Lead", "George TM", "None")
    var isTmExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Add New Smartphone Stock",
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = MobiWaveBlue
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Fill specifications. All values will automatically translate to regional databases.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Brand Picker
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Brand") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                        modifier = Modifier.fillMaxWidth().clickable { isBrandExpanded = true }
                    )
                    DropdownMenu(
                        expanded = isBrandExpanded,
                        onDismissRequest = { isBrandExpanded = false }
                    ) {
                        brands.forEach { b ->
                            DropdownMenuItem(text = { Text(b) }, onClick = {
                                brand = b
                                isBrandExpanded = false
                            })
                        }
                    }
                }

                // Model name
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Product Model name") },
                    placeholder = { Text("e.g. Galaxy A55 5G") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Price in Ksh
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Total Retail Price (KSh)") },
                    placeholder = { Text("e.g. 45000") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                // Installments (Daily)
                OutlinedTextField(
                    value = dailyText,
                    onValueChange = { dailyText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Daily Installment Plan (KSh)") },
                    placeholder = { Text("e.g. 150") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                // Installments (Weekly)
                OutlinedTextField(
                    value = weeklyText,
                    onValueChange = { weeklyText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Weekly Installment Plan (KSh)") },
                    placeholder = { Text("e.g. 1050") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                // Agent and TM commission KSh
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = agentCommText,
                        onValueChange = { agentCommText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Agent Comm. (KSh)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = managerCommText,
                        onValueChange = { managerCommText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("TM Margin (KSh)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                // IMEI numbers comma separated
                OutlinedTextField(
                    value = imeiText,
                    onValueChange = { imeiText = it },
                    label = { Text("Allocated IMEIs (Comma-separated)") },
                    placeholder = { Text("e.g. 351234567, 351234568") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                // Assign to Team Manager
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = assignedTM,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assign to Team Manager") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                        modifier = Modifier.fillMaxWidth().clickable { isTmExpanded = true }
                    )
                    DropdownMenu(
                        expanded = isTmExpanded,
                        onDismissRequest = { isTmExpanded = false }
                    ) {
                        managersList.forEach { tm ->
                            DropdownMenuItem(text = { Text(tm) }, onClick = {
                                assignedTM = if (tm == "None") "" else tm
                                isTmExpanded = false
                            })
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pKsh = priceText.toDoubleOrNull() ?: 0.0
                    val dKsh = dailyText.toDoubleOrNull() ?: 0.0
                    val wKsh = weeklyText.toDoubleOrNull() ?: 0.0
                    val agKsh = agentCommText.toDoubleOrNull() ?: 0.0
                    val mgKsh = managerCommText.toDoubleOrNull() ?: 0.0

                    if (model.isNotBlank() && pKsh > 0) {
                        onSave(brand, model, pKsh, dKsh, wKsh, agKsh, mgKsh, imeiText, assignedTM)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MobiWaveBlue),
                modifier = Modifier.testTag("submit_product_button")
            ) {
                Text("Save & Seed", color = Color.White)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun ImeiItemCard(
    item: ImeiEntity,
    activeRole: String,
    onCardClick: () -> Unit,
    onAssignToAgent: (String) -> Unit,
    onTransferToAgent: (String) -> Unit,
    onAssignToTM: (String) -> Unit,
    onMarkDefective: () -> Unit,
    onRepairItem: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    
    val badgeColors = when (item.status) {
        "In Stock" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "With TM" -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        "With Agent" -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
        "Sold" -> Color(0xFFF3E5F5) to Color(0xFF6A1B9A)
        "Defective" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        else -> Color.LightGray to Color.DarkGray
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.model,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeColors.first)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(item.status, color = badgeColors.second, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "IMEI: ${item.imei} | SN: ${item.serialNumber.ifBlank { "N/A" }}",
                    fontSize = 12.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Assignment summaries
                if (item.assignedTeamManager.isNotEmpty() || item.assignedAgent.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = buildString {
                            if (item.assignedTeamManager.isNotEmpty()) append("TM: ${item.assignedTeamManager}")
                            if (item.assignedAgent.isNotEmpty()) append(" ➔ Agent: ${item.assignedAgent}")
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Options drop down
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Item Options", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    if (activeRole == "Regional Manager" && item.status == "In Stock") {
                        DropdownMenuItem(
                            text = { Text("Assign to Sarah Manager") },
                            onClick = {
                                onAssignToTM("Sarah Manager")
                                menuExpanded = false
                            }
                        )
                    }

                    if (activeRole == "Team Manager") {
                        if (item.status == "With TM") {
                            DropdownMenuItem(
                                text = { Text("Assign to Samuel Agent") },
                                onClick = {
                                    onAssignToAgent("Samuel Agent")
                                    menuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Assign to Alex Agent") },
                                onClick = {
                                    onAssignToAgent("Alex Agent")
                                    menuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Assign to Grace Agent") },
                                onClick = {
                                    onAssignToAgent("Grace Agent")
                                    menuExpanded = false
                                }
                            )
                        } else if (item.status == "With Agent") {
                            DropdownMenuItem(
                                text = { Text("Transfer to Alex Agent") },
                                onClick = {
                                    onTransferToAgent("Alex Agent")
                                    menuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Transfer to Samuel Agent") },
                                onClick = {
                                    onTransferToAgent("Samuel Agent")
                                    menuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Transfer to Grace Agent") },
                                onClick = {
                                    onTransferToAgent("Grace Agent")
                                    menuExpanded = false
                                }
                            )
                        }
                    }

                    if (item.status != "Sold" && item.status != "Defective") {
                        DropdownMenuItem(
                            text = { Text("Mark as Defective", color = Color(0xFFC62828)) },
                            onClick = {
                                onMarkDefective()
                                menuExpanded = false
                            }
                        )
                    }

                    if (item.status == "Defective") {
                        DropdownMenuItem(
                            text = { Text("Return to In Stock") },
                            onClick = {
                                onRepairItem()
                                menuExpanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun _ItemDetailSheet(
    item: ImeiEntity,
    logsList: List<MovementLogEntity>,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 36.dp)
        ) {
            Text(
                text = "${item.brand} ${item.model}",
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = MobiWaveBlue
            )
            Text(
                text = "IMEI Traceable Identification",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Specs grid
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("IMEI Number", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(item.imei, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Serial Number", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(item.serialNumber.ifBlank { "N/A" }, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Added By", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(item.addedByUserId, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Assigned TM", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(item.assignedTeamManager.ifBlank { "Unassigned" }, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Assigned Agent", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(item.assignedAgent.ifBlank { "Unassigned" }, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    if (item.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Notes:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        Text(item.notes, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Timeline header
            Text(
                text = "Movement History Timeline",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Vertical list corresponding logsList
            if (logsList.isEmpty()) {
                Text("No logged movements for this item.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .weight(1f, fill = false)
                ) {
                    logsList.forEachIndexed { index, log ->
                        TimelineLogItem(
                            log = log,
                            isLast = index == logsList.size -1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineLogItem(log: MovementLogEntity, isLast: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Vertical Timeline line & Dot
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val icon = when (log.action.lowercase()) {
                "added" -> Icons.Default.Add
                "assigned" -> Icons.Default.Person
                "transferred" -> Icons.Default.SwapHoriz
                "sold" -> Icons.Default.Check
                "defective" -> Icons.Default.Warning
                else -> Icons.Default.History
            }
            val color = when (log.action.lowercase()) {
                "added" -> Color(0xFF2E7D32)
                "assigned" -> Color(0xFF1565C0)
                "transferred" -> Color(0xFFE65100)
                "sold" -> Color(0xFF6A1B9A)
                "defective" -> Color(0xFFC62828)
                else -> MobiWaveBlue
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(12.dp))
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                )
            }
        }

        // Action info & detail text layouts
        Column {
            Text(
                text = buildString {
                    append(log.action.replaceFirstChar { it.uppercase() })
                    if (log.toUserId.isNotBlank()) append(" ➔ ${log.toUserId}")
                },
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Performed by: ${log.performedByUserId} | ${log.timestamp}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
