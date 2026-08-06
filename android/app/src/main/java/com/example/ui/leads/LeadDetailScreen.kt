package com.example.ui.leads

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SpeakerNotes
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewModelScope
import com.example.MainViewModel
import com.example.data.LeadEntity
import com.example.ui.theme.MobiWaveBlue
import com.example.ui.theme.SalesCorpGold
import com.example.ui.theme.StatusSuccess
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LeadDetailScreen(
    viewModel: MainViewModel,
    leadId: String,
    onNavigateBack: () -> Unit,
    onNavigateToCreateSale: (String) -> Unit
) {
    val leads by viewModel.leads.collectAsState()
    val lead = leads.find { it.id == leadId }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var showMenu by remember { mutableStateOf(false) }
    var showSmsSheet by remember { mutableStateOf(false) }

    if (lead == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Lead not found or loading", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onNavigateBack) {
                    Text("Go Back")
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lead Details", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Options")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Convert to Sale") },
                            onClick = {
                                showMenu = false
                                onNavigateToCreateSale(lead.id)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete / Move to Lost") },
                            onClick = {
                                showMenu = false
                                viewModel.deleteLead(lead)
                                Toast.makeText(context, "Lead moved to Lost status", Toast.LENGTH_SHORT).show()
                                onNavigateBack()
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.testTag("lead_detail_app_bar")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MobiWaveBlue.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = MobiWaveBlue
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = lead.customerName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = lead.customerPhone,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp
                                )
                            }
                        }
                        
                        // Status Chip
                        val statusColor = when (lead.status) {
                            "New" -> MobiWaveBlue
                            "Won" -> StatusSuccess
                            "Lost" -> Color.Gray
                            else -> MaterialTheme.colorScheme.secondary
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(statusColor.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = lead.status,
                                color = statusColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MobiWaveBlue, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Location: ${lead.location}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.SpeakerNotes, contentDescription = null, tint = MobiWaveBlue, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Product: ${lead.phoneType}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (lead.promiseDate.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = SalesCorpGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Promise Date: ${lead.promiseDate}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MobiWaveBlue
                            )
                        }
                    }
                }
            }

            // Quick Actions section
            Text(
                text = "Quick Contact",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Call
                Button(
                    onClick = {
                        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${lead.customerPhone}"))
                        context.startActivity(dialIntent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.3f)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Target", color = Color.White, fontSize = 12.sp)
                }

                // SMS
                Button(
                    onClick = { showSmsSheet = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MobiWaveBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.3f)
                ) {
                    Icon(Icons.Filled.Message, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SMS (Atk)", color = Color.White, fontSize = 12.sp)
                }

                // WhatsApp
                Button(
                    onClick = {
                        val url = "https://api.whatsapp.com/send?phone=${lead.customerPhone.replace("+", "")}"
                        val wpIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(wpIntent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.4f)
                ) {
                    Icon(Icons.Filled.Comment, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", color = Color.White, fontSize = 12.sp)
                }
            }

            // Status updates section
            Text(
                text = "Set Current Status Pipeline",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val pipelineStatuses = listOf("New", "Contacted", "Negotiating", "Qualified", "Won", "Lost")
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pipelineStatuses.forEach { status ->
                    val isSelected = lead.status == status
                    val chipColors = if (isSelected) {
                        SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MobiWaveBlue.copy(alpha = 0.12f),
                            labelColor = MobiWaveBlue
                        )
                    } else {
                        SuggestionChipDefaults.suggestionChipColors()
                    }
                    val border = if (isSelected) {
                        androidx.compose.foundation.BorderStroke(1.5.dp, MobiWaveBlue)
                    } else {
                        null
                    }

                    SuggestionChip(
                        onClick = {
                            viewModel.viewModelScope.launch {
                                viewModel.addLead(
                                    name = lead.customerName,
                                    phone = lead.customerPhone,
                                    status = status,
                                    notes = lead.notes,
                                    phoneType = lead.phoneType,
                                    location = lead.location,
                                    dateCreated = lead.dateCreated,
                                    promiseDate = lead.promiseDate
                                )
                                Toast.makeText(context, "Pipeline updated to $status", Toast.LENGTH_SHORT).show()
                            }
                        },
                        label = { Text(status, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        colors = chipColors,
                        border = border,
                        modifier = Modifier.testTag("status_chip_$status")
                    )
                }
            }

            // Lead Notes
            Text(
                text = "Customer Notes",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Filled.SpeakerNotes, contentDescription = null, tint = MobiWaveBlue, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (lead.notes.isNotBlank()) lead.notes else "No specific comments added yet. Use Notes to describe buyer budget or favorite smartphone brands.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Timeline Tracker
            Text(
                text = "Activity Timeline Tracker (Offline Cache)",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp)
            ) {
                TimelineItem(
                    title = "Lead Synchronized",
                    subtitle = "Stored locally on device and queued with row-level safety.",
                    time = "Just Now",
                    isLast = false
                )
                TimelineItem(
                    title = "Database Trigger Fired",
                    subtitle = "Offline sandbox listener updated CRM metrics.",
                    time = "10 minutes ago",
                    isLast = false
                )
                TimelineItem(
                    title = "Target Customer Evaluated",
                    subtitle = "Automated Kenya-based Africa's Talking logs registered successfully.",
                    time = "1 hour ago",
                    isLast = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onNavigateToCreateSale(lead.id) },
                colors = ButtonDefaults.buttonColors(containerColor = MobiWaveBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("convert_lead_to_sale_btn")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Convert to Completed Smartphone Sale", fontWeight = FontWeight.Bold)
            }
        }
    }

    // Africa's Talking Simulated Send SMS bottom sheet
    if (showSmsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSmsSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .safeContentPadding() // avoid key overlaps
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Send SMS to ${lead.customerName}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "To: ${lead.customerPhone} (ATK Rate: KES 0.40/SMS)",
                    fontSize = 12.sp,
                    color = MobiWaveBlue,
                    fontWeight = FontWeight.Bold
                )

                var messageText by remember { mutableStateOf("") }
                val characterMax = 160

                // Quick Templates selector
                Text("Choose Africa's Talking Template:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val templates = listOf(
                        "Welcome" to "Hi ${lead.customerName}, thanks for choosing MobiWave Sales. How can I help you pick your new smartphone?",
                        "Promo" to "Special Offer: Buy Samsung Galaxy S23 Ultra today from us and earn cashback! Let me know if interested.",
                        "Reminder" to "Hi ${lead.customerName}, confirming our appointment today regarding Tecno/Infinix smartphone catalog."
                    )
                    
                    templates.forEach { (name, text) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { messageText = text }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(name, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = messageText,
                    onValueChange = {
                        if (it.length <= characterMax) messageText = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Type custom Africa's Talking SMS body here...") },
                    maxLines = 4,
                    supportingText = {
                        Text(
                            text = "${messageText.length} / $characterMax characters",
                            modifier = Modifier.fillMaxWidth(),
                            fontSize = 11.sp
                        )
                    }
                )

                Button(
                    onClick = {
                        showSmsSheet = false
                        viewModel.addNotification(
                            title = "Africa's Talking SMS Dispatched",
                            message = "SMS sent to ${lead.customerName} (${lead.customerPhone}): \"$messageText\"",
                            type = "system"
                        )
                        Toast.makeText(context, "MobiWave GSM: Dispatching SMS successfully via KES gateway provider", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MobiWaveBlue),
                    shape = RoundedCornerShape(12.dp),
                    enabled = messageText.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send SMS via Gateway", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TimelineItem(
    title: String,
    subtitle: String,
    time: String,
    isLast: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(MobiWaveBlue)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(40.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(time, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// Utility extension for helper margins
@Composable
fun Modifier.safeContentPadding(): Modifier = this.padding(bottom = 16.dp)
