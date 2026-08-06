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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LeadEntity
import com.example.data.ProductEntity
import com.example.ui.shared.ControlsHeader
import com.example.ui.shared.StateWrapper
import com.example.ui.theme.MobiWaveBlue
import com.example.ui.theme.SalesCorpGold
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import com.example.ui.shared.bounceClick
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.TextButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadsScreen(
    viewModel: MainViewModel,
    onLeadClick: (String) -> Unit = {}
) {
    val leads by viewModel.leads.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isError by viewModel.isErrorSimulated.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var displaySheet by remember { mutableStateOf(false) }

    var selectedDateFilter by remember { mutableStateOf("All Dates") }
    var selectedPhoneTypeFilter by remember { mutableStateOf("All Phones") }
    var selectedLocationFilter by remember { mutableStateOf("All Locations") }

    var isDateExpanded by remember { mutableStateOf(false) }
    var isPhoneExpanded by remember { mutableStateOf(false) }
    var isLocationExpanded by remember { mutableStateOf(false) }

    val filteredLeads = leads.filter {
        val matchesSearch = it.customerName.contains(searchQuery, ignoreCase = true) ||
                it.customerPhone.contains(searchQuery, ignoreCase = true)

        val matchesDate = when (selectedDateFilter) {
            "All Dates" -> true
            "Today" -> it.dateCreated == "2026-06-21"
            "Yesterday" -> it.dateCreated == "2026-06-20"
            "Earlier" -> it.dateCreated == "2026-06-18" || it.dateCreated == "2026-06-19"
            else -> true
        }

        val matchesPhone = when (selectedPhoneTypeFilter) {
            "All Phones" -> true
            else -> it.phoneType.equals(selectedPhoneTypeFilter, ignoreCase = true)
        }

        val matchesLocation = when (selectedLocationFilter) {
            "All Locations" -> true
            else -> it.location.equals(selectedLocationFilter, ignoreCase = true)
        }

        matchesSearch && matchesDate && matchesPhone && matchesLocation
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (displaySheet) {
        ModalBottomSheet(
            onDismissRequest = { displaySheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            AddLeadContent(
                productsList = products,
                onSave = { name, phone, status, notes, phoneType, location, dateCreated, promiseDate ->
                    viewModel.addLead(
                        name = name,
                        phone = phone,
                        status = status,
                        notes = notes,
                        phoneType = phoneType,
                        location = location,
                        dateCreated = dateCreated,
                        promiseDate = promiseDate
                    )
                    displaySheet = false
                },
                onCancel = { displaySheet = false }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customer Leads", fontWeight = FontWeight.Bold, fontSize = 24.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.testTag("leads_top_bar")
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { displaySheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_lead_fab")
            ) {
                Icon(Icons.Filled.Add, "Add Lead")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        StateWrapper(
            isLoading = isLoading,
            isError = isError,
            isEmpty = filteredLeads.isEmpty(),
            emptyTitle = "No Leads Found",
            emptyDescription = "No smartphone purchase leads match your search criteria.",
            emptyIcon = Icons.Filled.People,
            onErrorRetry = { viewModel.toggleSimulatedError() }
        ) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                ControlsHeader(viewModel)

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name or phone...") },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("leads_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    ),
                    singleLine = true
                )

                // Interactive Filters row for Date, Phone Type, and Location
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filters",
                            tint = MobiWaveBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // 1. Date filter Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { isDateExpanded = true }
                                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedDateFilter,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedDateFilter == "All Dates") MaterialTheme.colorScheme.onSurfaceVariant else MobiWaveBlue
                            )
                            Icon(Icons.Default.KeyboardArrowDown, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                        }
                        DropdownMenu(
                            expanded = isDateExpanded,
                            onDismissRequest = { isDateExpanded = false }
                        ) {
                            listOf("All Dates", "Today", "Yesterday", "Earlier").forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option, fontSize = 12.sp) },
                                    onClick = {
                                        selectedDateFilter = option
                                        isDateExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 2. Phone Type filter Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { isPhoneExpanded = true }
                                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedPhoneTypeFilter,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedPhoneTypeFilter == "All Phones") MaterialTheme.colorScheme.onSurfaceVariant else MobiWaveBlue
                            )
                            Icon(Icons.Default.KeyboardArrowDown, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                        }
                        DropdownMenu(
                            expanded = isPhoneExpanded,
                            onDismissRequest = { isPhoneExpanded = false }
                        ) {
                            listOf("All Phones", "Samsung", "Tecno", "Infinix", "Xiaomi", "Oppo").forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option, fontSize = 12.sp) },
                                    onClick = {
                                        selectedPhoneTypeFilter = option
                                        isPhoneExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 3. Location filter Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { isLocationExpanded = true }
                                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedLocationFilter,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedLocationFilter == "All Locations") MaterialTheme.colorScheme.onSurfaceVariant else MobiWaveBlue
                            )
                            Icon(Icons.Default.KeyboardArrowDown, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                        }
                        DropdownMenu(
                            expanded = isLocationExpanded,
                            onDismissRequest = { isLocationExpanded = false }
                        ) {
                            listOf("All Locations", "Nairobi", "Mombasa", "Kisumu", "Nakuru", "Eldoret").forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option, fontSize = 12.sp) },
                                    onClick = {
                                        selectedLocationFilter = option
                                        isLocationExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredLeads) { lead ->
                        LeadListItem(
                            lead = lead,
                            onClick = { onLeadClick(lead.id) },
                            onDelete = { viewModel.deleteLead(lead) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LeadListItem(
    lead: LeadEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val statusColor = when (lead.status.lowercase()) {
        "new" -> MobiWaveBlue
        "won" -> Color(0xFF10B981)
        "lost" -> Color(0xFFF43F5E)
        else -> SalesCorpGold
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .bounceClick { expanded = !expanded }
            .testTag("lead_item_${lead.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .border(
                    width = 1.2.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(16.dp)
                )
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left border subscription tile stripe with round ends
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(72.dp)
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(statusColor, statusColor.copy(alpha = 0.4f))
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Name Section
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(statusColor.copy(alpha = 0.12f)),
                             contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lead.customerName.take(1).uppercase(),
                                color = statusColor,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = lead.customerName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                letterSpacing = (-0.25).sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = lead.location.ifEmpty { "No Location Assigned" },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
 
                    // Pill Status tag + Expand indicators
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(statusColor.copy(alpha = 0.12f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = lead.status.uppercase(),
                                color = statusColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
 
                        Spacer(modifier = Modifier.width(12.dp))

                        Icon(
                            imageVector = if (expanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
                            contentDescription = "Expand details",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Progressive Micro-Disclosure sliding panel
            if (expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.015f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp) // Consistent 12dp multiple of 4
                ) {
                    androidx.compose.material3.HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                    )

                    Spacer(modifier = Modifier.height(4.dp)) // Multiple of 4

                    Text(
                        text = "LEAD DETAILED CONVERSATION REPORT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Phone Contact", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(lead.customerPhone, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        if (lead.promiseDate.isNotEmpty()) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Promise Purchase Date", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(lead.promiseDate, fontSize = 13.sp, fontWeight = FontWeight.Black, color = MobiWaveBlue)
                            }
                        }
                    }

                    if (lead.notes.isNotEmpty()) {
                        Column {
                            Text("Active Sales Conversation Notes", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                lead.notes,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (lead.status != "Lost" && lead.status != "Won") {
                            TextButton(
                                onClick = onDelete,
                                colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.testTag("delete_lead_btn_${lead.id}")
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Archive Lead", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                        }

                        Button(
                            onClick = onClick,
                            colors = ButtonDefaults.buttonColors(containerColor = MobiWaveBlue),
                            shape = RoundedCornerShape(8.dp), // Unified 8.dp corner shape
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("Open Details Screen", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddLeadContent(
    productsList: List<ProductEntity>,
    onSave: (name: String, phone: String, status: String, notes: String, phoneType: String, location: String, dateCreated: String, promiseDate: String) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todaySdf = sdf.format(Date())
    var dateCreated by remember { mutableStateOf(todaySdf) }
    
    val calendar = java.util.Calendar.getInstance()
    calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
    val defaultPromiseStr = sdf.format(calendar.time)
    var promiseDate by remember { mutableStateOf(defaultPromiseStr) }
    
    var selectedProduct by remember { mutableStateOf<ProductEntity?>(productsList.firstOrNull()) }
    var location by remember { mutableStateOf("Nairobi") }
    var status by remember { mutableStateOf("New") }
    
    var isProductExpanded by remember { mutableStateOf(false) }
    var isLocationExpanded by remember { mutableStateOf(false) }
    var isStatusExpanded by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val datePickerDialog = android.app.DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val formattedMonth = String.format("%02d", month + 1)
            val formattedDay = String.format("%02d", dayOfMonth)
            promiseDate = "$year-$formattedMonth-$formattedDay"
        },
        calendar.get(java.util.Calendar.YEAR),
        calendar.get(java.util.Calendar.MONTH),
        calendar.get(java.util.Calendar.DAY_OF_MONTH)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(bottom = 32.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Add New Lead", fontSize = 20.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)

        // 1. Full name
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Customer Full Name") },
            placeholder = { Text("e.g. John Kamau") },
            modifier = Modifier.fillMaxWidth().testTag("add_lead_name_input"),
            singleLine = true
        )

        // 2. Phone number with auto uneditable country code
        OutlinedTextField(
            value = phone,
            onValueChange = { input ->
                // Clean input to digits only
                phone = input.filter { it.isDigit() }
            },
            label = { Text("Safaricom/Airtel Phone Number") },
            placeholder = { Text("7XXXXXXXX") },
            prefix = { Text("+254 ") },
            modifier = Modifier.fillMaxWidth().testTag("add_lead_phone_input"),
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
            )
        )

        // 3. Product (Brand & Variant Picker)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedProduct?.let { "${it.brand} ${it.model}" } ?: "Select Smartphone",
                onValueChange = {},
                readOnly = true,
                label = { Text("Product (Brand & Variant)") },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand product list",
                        modifier = Modifier.clickable { isProductExpanded = true }
                    )
                },
                modifier = Modifier.fillMaxWidth().clickable { isProductExpanded = true }
            )
            DropdownMenu(
                expanded = isProductExpanded,
                onDismissRequest = { isProductExpanded = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                if (productsList.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No products available", fontSize = 13.sp) },
                        onClick = { isProductExpanded = false }
                    )
                } else {
                    productsList.forEach { product ->
                        DropdownMenuItem(
                            text = { 
                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text("${product.brand} ${product.model}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        text = "KSh ${"%,.0f".format(product.price * 130)} • Commission: KSh ${"%,.0f".format(product.commissionAgent * 130)}", 
                                        fontSize = 11.sp, 
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                selectedProduct = product
                                isProductExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // 4. Location and 5. Date Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = location,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Location") },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Expand location list",
                            modifier = Modifier.clickable { isLocationExpanded = true }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().clickable { isLocationExpanded = true }
                )
                DropdownMenu(
                    expanded = isLocationExpanded,
                    onDismissRequest = { isLocationExpanded = false }
                ) {
                    listOf("Nairobi", "Mombasa", "Kisumu", "Nakuru", "Eldoret", "Thika", "Nyeri").forEach { loc ->
                        DropdownMenuItem(
                            text = { Text(loc) },
                            onClick = {
                                location = loc
                                isLocationExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = dateCreated,
                onValueChange = { dateCreated = it },
                label = { Text("Date Created") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        // 5. Promise Date - Date Picker
        OutlinedTextField(
            value = promiseDate,
            onValueChange = {},
            readOnly = true,
            label = { Text("Promise Date") },
            placeholder = { Text("Tap to select date...") },
            trailingIcon = {
                Text(
                    text = "📅",
                    modifier = Modifier
                        .clickable { datePickerDialog.show() }
                        .padding(end = 8.dp),
                    fontSize = 18.sp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { datePickerDialog.show() }
                .testTag("add_lead_promise_date_input")
        )

        // 6. Pipeline Status Choose dropdown
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = status,
                onValueChange = {},
                readOnly = true,
                label = { Text("Stage (of engagement)") },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand pipeline status list",
                        modifier = Modifier.clickable { isStatusExpanded = true }
                    )
                },
                modifier = Modifier.fillMaxWidth().clickable { isStatusExpanded = true }
            )
            DropdownMenu(
                expanded = isStatusExpanded,
                onDismissRequest = { isStatusExpanded = false }
            ) {
                listOf("New", "Negotiating", "Won", "Lost").forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            status = item
                            isStatusExpanded = false
                        }
                    )
                }
            }
        }

        // 7. Notes
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Customer Preferences & Notes") },
            placeholder = { Text("Describe specific color preferences, payment interest, etc.") },
            modifier = Modifier.fillMaxWidth().testTag("add_lead_notes_input"),
            minLines = 3
        )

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
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        val cleanPhone = if (phone.startsWith("0")) phone.substring(1) else phone
                        val fullPhoneNum = "+254 $cleanPhone"
                        val brandAndModel = selectedProduct?.let { "${it.brand} ${it.model}" } ?: "Samsung"
                        onSave(name, fullPhoneNum, status, notes, brandAndModel, location, dateCreated, promiseDate)
                    }
                },
                modifier = Modifier.weight(1f).testTag("save_lead_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Save Lead")
            }
        }
    }
}
