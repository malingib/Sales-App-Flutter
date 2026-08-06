package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.LeadEntity
import com.example.data.MobiWaveRepository
import com.example.data.ProductEntity
import com.example.data.SaleEntity
import com.example.data.CommissionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

import com.example.data.ImeiEntity
import com.example.data.MovementLogEntity

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MobiWaveRepository

    val products: StateFlow<List<ProductEntity>>
    val leads: StateFlow<List<LeadEntity>>
    val sales: StateFlow<List<SaleEntity>>
    val commissions: StateFlow<List<CommissionEntity>>
    val imeiItems: StateFlow<List<ImeiEntity>>
    val movementLogs: StateFlow<List<MovementLogEntity>>
    
    val movementLogsProvider: StateFlow<List<MovementLogEntity>> get() = movementLogs

    // Simulated states to demonstrate all UI configurations (Loading, Error, Success, Empty)
    val isLoading = MutableStateFlow(false)
    val isErrorSimulated = MutableStateFlow(false)
    val currentRole = MutableStateFlow("Agent") // Roles: "Agent", "Team Manager", "Regional Manager", "Super Admin"

    // Authentication States
    val isLoggedIn = MutableStateFlow(false)
    val verificationPhone = MutableStateFlow("")
    val loginState = MutableStateFlow("idle") // idle, loading, error, success
    val otpState = MutableStateFlow("idle") // idle, typing, loading, error, success

    // Notification States
    data class NotificationItem(
        val id: String,
        val title: String,
        val message: String,
        val timestamp: String,
        val type: String, // "sale", "commission", "lead", "system"
        val isRead: Boolean = false
    )
    val notifications = MutableStateFlow<List<NotificationItem>>(emptyList())

    // Wallet States
    val withdrawnHistory = MutableStateFlow<List<HashMap<String, String>>>(emptyList())

    fun login(phone: String, pin: String) {
        viewModelScope.launch {
            loginState.value = "loading"
            kotlinx.coroutines.delay(1000)
            if (phone.isNotBlank() && pin.length >= 4) {
                verificationPhone.value = phone
                loginState.value = "success"
            } else {
                loginState.value = "error"
            }
        }
    }

    fun verifyOtp(code: String) {
        viewModelScope.launch {
            otpState.value = "loading"
            kotlinx.coroutines.delay(1000)
            if (code == "123456" || code.length == 6) {
                otpState.value = "success"
                isLoggedIn.value = true
                loginState.value = "idle"
                otpState.value = "idle"
            } else {
                otpState.value = "error"
            }
        }
    }

    fun logout() {
        isLoggedIn.value = false
        loginState.value = "idle"
        otpState.value = "idle"
        verificationPhone.value = ""
    }

    fun markAllNotificationsRead() {
        notifications.value = notifications.value.map { it.copy(isRead = true) }
    }

    fun requestWithdrawal(amount: Double, method: String): Boolean {
        if (amount <= 0) return false
        val date = getCurrentDate()
        val newTx = HashMap<String, String>().apply {
            put("id", UUID.randomUUID().toString())
            put("amount", amount.toString())
            put("method", method)
            put("date", date)
            put("status", "Completed")
        }
        withdrawnHistory.value = listOf(newTx) + withdrawnHistory.value
        addNotification(
            title = "Withdrawal Dispatched",
            message = "Your transfer of KSh ${"%,.0f".format(amount * 130)} ($$amount) via $method was successful.",
            type = "system"
        )
        return true
    }

    fun addNotification(title: String, message: String, type: String) {
        val date = getCurrentDate()
        val item = NotificationItem(
            id = UUID.randomUUID().toString(),
            title = title,
            message = message,
            timestamp = date,
            type = type,
            isRead = false
        )
        notifications.value = listOf(item) + notifications.value
    }

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MobiWaveRepository(database.dao())

        products = repository.allProducts.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        leads = repository.allLeads.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        sales = repository.allSales.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        commissions = repository.allCommissions.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        imeiItems = repository.allImeis.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        movementLogs = repository.allMovementLogs.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        viewModelScope.launch {
            // Seed mock data if empty
            kotlinx.coroutines.delay(500)
            if (products.value.isEmpty()) {
                seedData()
            }
        }
    }

    private fun getCurrentDate(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
    }

    private suspend fun seedData() {
        val p1 = ProductEntity(
            id = "prod-s23", brand = "Samsung", model = "Galaxy S23 Ultra",
            price = 1299.00, commissionAgent = 80.00, commissionManager = 20.00,
            dailyPayment = 3.50, weeklyPayment = 24.50,
            imeiNumbers = "358249103948501, 358249103948502, 358249103948503",
            assignedTeamManager = "Sarah Manager", assignedAgent = "Samuel Agent", isCollected = true
        )
        val p2 = ProductEntity(
            id = "prod-phantom", brand = "Tecno", model = "Phantom V Fold",
            price = 1099.00, commissionAgent = 60.00, commissionManager = 15.00,
            dailyPayment = 3.00, weeklyPayment = 21.00,
            imeiNumbers = "358249103948504, 358249103948505",
            assignedTeamManager = "Sarah Manager", assignedAgent = "", isCollected = false
        )
        val p3 = ProductEntity(
            id = "prod-zero", brand = "Infinix", model = "Zero 30 5G",
            price = 349.00, commissionAgent = 25.00, commissionManager = 7.50,
            dailyPayment = 1.00, weeklyPayment = 7.00,
            imeiNumbers = "358249103948506, 358249103948507",
            assignedTeamManager = "Sarah Manager", assignedAgent = "Samuel Agent", isCollected = false
        )
        val p4 = ProductEntity(
            id = "prod-redmi", brand = "Xiaomi", model = "Redmi Note 12",
            price = 210.00, commissionAgent = 15.00, commissionManager = 5.00,
            dailyPayment = 0.60, weeklyPayment = 4.20,
            imeiNumbers = "358249103948510",
            assignedTeamManager = "", assignedAgent = "", isCollected = false
        )
        val p5 = ProductEntity(
            id = "prod-reno", brand = "Oppo", model = "Reno 10 Pro",
            price = 499.00, commissionAgent = 35.00, commissionManager = 10.00,
            dailyPayment = 1.50, weeklyPayment = 10.50,
            imeiNumbers = "358249103948511, 358249103948512",
            assignedTeamManager = "", assignedAgent = "", isCollected = false
        )
        
        repository.insertProduct(p1)
        repository.insertProduct(p2)
        repository.insertProduct(p3)
        repository.insertProduct(p4)
        repository.insertProduct(p5)

        val l1 = LeadEntity("lead-1", "John Kuria", "0712345678", "New", "Interested in premium Samsung model", "Samsung", "Nairobi", "2026-06-18", "2026-06-25")
        val l2 = LeadEntity("lead-2", "Jane Mwangi", "0787654321", "Negotiating", "Requested discount on Tecno", "Tecno", "Mombasa", "2026-06-19", "2026-06-26")
        val l3 = LeadEntity("lead-3", "David Ochieng", "0722334455", "Won", "Completed purchase", "Tecno", "Kisumu", "2026-06-20", "2026-06-20")
        val l4 = LeadEntity("lead-4", "Mary Atieno", "0733556677", "New", "Wants Infinix details", "Infinix", "Nakuru", "2026-06-21", "2026-06-28")
        val l5 = LeadEntity("lead-5", "Nixon Kiprop", "0755998811", "Lost", "Budget too low", "Xiaomi", "Eldoret", "2026-06-21", "2026-06-21")
        
        repository.insertLead(l1)
        repository.insertLead(l2)
        repository.insertLead(l3)
        repository.insertLead(l4)
        repository.insertLead(l5)

        // Seed initial sale
        val saleId = UUID.randomUUID().toString()
        val s1 = SaleEntity(saleId, "lead-3", p2.id, p2.price, "Completed", getCurrentDate())
        repository.insertSale(s1)

        val saleId2 = UUID.randomUUID().toString()
        val s2 = SaleEntity(saleId2, "lead-2", p3.id, p3.price, "Approved", getCurrentDate())
        repository.insertSale(s2)

        // Seed automated commissions
        val c1 = CommissionEntity(
            UUID.randomUUID().toString(),
            saleId,
            "Samuel Agent",
            "Agent",
            p2.commissionAgent,
            "Paid",
            getCurrentDate()
        )
        val c2 = CommissionEntity(
            UUID.randomUUID().toString(),
            saleId,
            "Sarah Manager",
            "Team Manager",
            p2.commissionManager,
            "Pending",
            getCurrentDate()
        )
        val c3 = CommissionEntity(
            UUID.randomUUID().toString(),
            saleId2,
            "Samuel Agent",
            "Agent",
            p3.commissionAgent,
            "Approved",
            getCurrentDate()
        )
        val c4 = CommissionEntity(
            UUID.randomUUID().toString(),
            saleId2,
            "Sarah Manager",
            "Team Manager",
            p3.commissionManager,
            "Approved",
            getCurrentDate()
        )
        repository.insertCommission(c1)
        repository.insertCommission(c2)
        repository.insertCommission(c3)
        repository.insertCommission(c4)

        // Seed corresponding IMEIs and Movement logs
        val productsList = listOf(p1, p2, p3, p4, p5)
        productsList.forEach { prod ->
            val imeis = prod.imeiNumbers.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            imeis.forEach { imei ->
                val status = when {
                    prod.isCollected -> "With Agent"
                    prod.assignedAgent.isNotEmpty() -> "With Agent"
                    prod.assignedTeamManager.isNotEmpty() -> "With TM"
                    else -> "In Stock"
                }
                
                val imeiEntity = ImeiEntity(
                    imei = imei,
                    serialNumber = "SN-" + imei.takeLast(6),
                    productId = prod.id,
                    brand = prod.brand,
                    model = prod.model,
                    status = status,
                    assignedTeamManager = prod.assignedTeamManager,
                    assignedAgent = prod.assignedAgent,
                    addedByUserId = "Regional Manager"
                )
                repository.insertImei(imeiEntity)

                // Log movement tracking actions
                // 1. added
                logMovement(imei, "added", "", "", "Regional Manager")
                
                // 2. assigned to TM
                if (prod.assignedTeamManager.isNotEmpty()) {
                    logMovement(imei, "assigned", "Regional Manager", prod.assignedTeamManager, "Regional Manager")
                }
                
                // 3. assigned to Agent
                if (prod.assignedAgent.isNotEmpty()) {
                    logMovement(imei, "assigned", prod.assignedTeamManager, prod.assignedAgent, prod.assignedTeamManager)
                }

                // 4. collected
                if (prod.isCollected) {
                    logMovement(imei, "collected", prod.assignedAgent, prod.assignedAgent, prod.assignedAgent)
                }
            }
        }

        // Seed some mock notifications
        addNotification(
            title = "Welcome to MobiWave Sales OS",
            message = "Your account is active. Start logging smartphone customer leads to unlock automatic payouts.",
            type = "system"
        )
        addNotification(
            title = "New Smartphone Sale Recorded",
            message = "Sale of Tecno Phantom V Fold recorded for David Ochieng. Commissions automatically computed.",
            type = "sale"
        )
        addNotification(
            title = "Commission Wallet Credited",
            message = "KSh 10,400 ($80.00) credited from sale completed by Samuel Agent.",
            type = "commission"
        )
    }

    fun addLead(
        name: String,
        phone: String,
        status: String,
        notes: String,
        phoneType: String = "Samsung",
        location: String = "Nairobi",
        dateCreated: String = "",
        promiseDate: String = ""
    ) {
        viewModelScope.launch {
            val date = if (dateCreated.isBlank()) {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                sdf.format(Date())
            } else {
                dateCreated
            }
            repository.insertLead(
                LeadEntity(
                    id = UUID.randomUUID().toString(),
                    customerName = name,
                    customerPhone = phone,
                    status = status,
                    notes = notes,
                    phoneType = phoneType,
                    location = location,
                    dateCreated = date,
                    promiseDate = promiseDate
                )
            )
            addNotification(
                title = "Lead Logged Successfully",
                message = "New customer lead $name ($phone) has been added to our cache.",
                type = "lead"
            )
        }
    }

    fun addSale(leadId: String, productId: String, amount: Double, pStatus: String, imei: String = "") {
        viewModelScope.launch {
            val saleId = UUID.randomUUID().toString()
            val date = getCurrentDate()
            val sale = SaleEntity(saleId, leadId, productId, amount, pStatus, date)
            repository.insertSale(sale)

            val lead = leads.value.find { it.id == leadId }
            val customerName = lead?.customerName ?: "Unknown Customer"

            // BIND IMEI AND MARK SOLD
            if (imei.isNotBlank()) {
                markSoldInline(imei, saleId, customerName, "Samuel Agent")
            }

            // Automate commissions based on role factors
            val product = products.value.find { it.id == productId }
            if (product != null) {
                // Agent gets their standard commission
                val agentComm = CommissionEntity(
                    id = UUID.randomUUID().toString(),
                    saleId = saleId,
                    recipientName = "Samuel Agent",
                    role = "Agent",
                    amount = product.commissionAgent,
                    status = if (pStatus == "Completed") "Paid" else "Pending",
                    dateString = date
                )
                repository.insertCommission(agentComm)

                // Team Manager gets regional/team margin
                val managerComm = CommissionEntity(
                    id = UUID.randomUUID().toString(),
                    saleId = saleId,
                    recipientName = "Sarah Manager",
                    role = "Team Manager",
                    amount = product.commissionManager,
                    status = "Pending",
                    dateString = date
                )
                repository.insertCommission(managerComm)

                addNotification(
                    title = "New Smartphone Sale Logged",
                    message = "Sold a ${product.brand} ${product.model} to $customerName. Agent commission: KSh ${"%,.0f".format(product.commissionAgent * 130)} ($${product.commissionAgent}).",
                    type = "sale"
                )
            }

            // Update lead status to Won if completed
            if (lead != null && pStatus == "Completed") {
                repository.insertLead(lead.copy(status = "Won"))
            }
        }
    }

    fun updateSaleStatus(sale: SaleEntity, newStatus: String) {
        viewModelScope.launch {
            repository.insertSale(sale.copy(paymentStatus = newStatus))
            
            // If completed or paid, update commission status to Approved / Paid
            val relatedCommissions = commissions.value.filter { it.saleId == sale.id }
            relatedCommissions.forEach { comm ->
                val updatedStatus = if (newStatus == "Completed") "Paid" else "Approved"
                repository.insertCommission(comm.copy(status = updatedStatus))
            }

            addNotification(
                title = "Sale Pipeline Status Updated",
                message = "The status for Sale ${sale.id.take(8).uppercase()} is now updated to $newStatus.",
                type = "sale"
            )
        }
    }

    fun simulateLoadingState() {
        viewModelScope.launch {
            isLoading.value = true
            kotlinx.coroutines.delay(2000)
            isLoading.value = false
        }
    }

    fun toggleSimulatedError() {
        isErrorSimulated.value = !isErrorSimulated.value
    }

    fun changeActiveRole(role: String) {
        currentRole.value = role
    }

    fun deleteLead(lead: LeadEntity) {
        // Simple update status for safety
        viewModelScope.launch {
            repository.insertLead(lead.copy(status = "Lost"))
        }
    }

    fun addProduct(
        brand: String,
        model: String,
        priceUsd: Double,
        commissionAgentUsd: Double,
        commissionManagerUsd: Double,
        dailyPaymentUsd: Double,
        weeklyPaymentUsd: Double,
        imeiNumbersList: String,
        assignedTeamManager: String = ""
    ) {
        viewModelScope.launch {
            val productId = UUID.randomUUID().toString()
            val product = ProductEntity(
                id = productId,
                brand = brand,
                model = model,
                price = priceUsd,
                commissionAgent = commissionAgentUsd,
                commissionManager = commissionManagerUsd,
                dailyPayment = dailyPaymentUsd,
                weeklyPayment = weeklyPaymentUsd,
                imeiNumbers = imeiNumbersList,
                assignedTeamManager = assignedTeamManager,
                assignedAgent = "",
                isCollected = false
            )
            repository.insertProduct(product)

            // Log IMEIs dynamically!
            val imeis = imeiNumbersList.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            imeis.forEach { imei ->
                addItemInline(imei, productId, brand, model, "Regional Manager", assignedTeamManager)
            }

            addNotification(
                title = "New Product Logged by RM",
                message = "$brand $model has been created and assigned to TM: ${assignedTeamManager.ifBlank { "Unassigned" }}.",
                type = "system"
            )
        }
    }

    fun assignProductToAgent(product: ProductEntity, agentName: String) {
        viewModelScope.launch {
            repository.insertProduct(product.copy(assignedAgent = agentName))

            // Automatically assign any of its IMEIs with this TM to this agent!
            val imeis = imeiItems.value.filter { it.productId == product.id && it.assignedTeamManager == "Sarah Manager" && it.status == "With TM" }
            imeis.forEach { imeiItem ->
                assignToInline(imeiItem.imei, agentName, "Sarah Manager", "Sarah Manager")
            }

            addNotification(
                title = "Product Assigned to Agent",
                message = "${product.brand} ${product.model} was successfully assigned to Agent: $agentName.",
                type = "system"
            )
        }
    }

    fun collectProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.insertProduct(product.copy(isCollected = true))

            // Automatically mark any of its IMEIs currently with Samuel Agent as collected/active!
            val imeis = imeiItems.value.filter { it.productId == product.id && it.assignedAgent == "Samuel Agent" && it.status == "With Agent" }
            imeis.forEach { imeiItem ->
                logMovement(imeiItem.imei, "collected", "Samuel Agent", "Samuel Agent", "Samuel Agent")
            }

            addNotification(
                title = "Stock Collected",
                message = "You have collected ${product.brand} ${product.model} (IMEI: ${product.imeiNumbers.split(",").firstOrNull()?.trim() ?: "N/A"}).",
                type = "system"
            )
        }
    }

    suspend fun addItemInline(
        imei: String,
        productId: String,
        brand: String,
        model: String,
        addedBy: String = "Regional Manager",
        assignedTM: String = ""
    ) {
        val status = if (assignedTM.isNotBlank()) "With TM" else "In Stock"
        val entity = ImeiEntity(
            imei = imei,
            serialNumber = "SN-" + imei.takeLast(6),
            productId = productId,
            brand = brand,
            model = model,
            status = status,
            assignedTeamManager = assignedTM,
            addedByUserId = addedBy
        )
        repository.insertImei(entity)
        logMovement(
            imei = imei,
            action = "added",
            fromUserId = "",
            toUserId = assignedTM,
            performedByUserId = addedBy
        )
    }

    fun addItem(
        imei: String,
        productId: String,
        brand: String,
        model: String,
        addedBy: String = "Regional Manager",
        assignedTM: String = ""
    ) {
        viewModelScope.launch {
            addItemInline(imei, productId, brand, model, addedBy, assignedTM)
        }
    }

    suspend fun assignToInline(
        imei: String,
        toUser: String,
        fromUser: String,
        performedBy: String
    ) {
        val item = imeiItems.value.find { it.imei == imei } ?: return
        val isAgent = toUser.contains("Agent", ignoreCase = true)
        val newStatus = if (isAgent) "With Agent" else "With TM"
        val updated = item.copy(
            status = newStatus,
            assignedAgent = if (isAgent) toUser else item.assignedAgent,
            assignedTeamManager = if (!isAgent) toUser else item.assignedTeamManager
        )
        repository.insertImei(updated)
        logMovement(
            imei = imei,
            action = "assigned",
            fromUserId = fromUser,
            toUserId = toUser,
            performedByUserId = performedBy
        )
    }

    fun assignTo(
        imei: String,
        toUser: String,
        fromUser: String,
        performedBy: String
    ) {
        viewModelScope.launch {
            assignToInline(imei, toUser, fromUser, performedBy)
        }
    }

    fun transferItem(
        imei: String,
        fromUserId: String,
        toUserId: String,
        performedByUserId: String
    ) {
        viewModelScope.launch {
            val item = imeiItems.value.find { it.imei == imei } ?: return@launch
            val updated = item.copy(
                status = "With Agent",
                assignedAgent = toUserId
            )
            repository.insertImei(updated)
            logMovement(
                imei = imei,
                action = "transferred",
                fromUserId = fromUserId,
                toUserId = toUserId,
                performedByUserId = performedByUserId
            )
        }
    }

    fun updateStatus(
        imei: String,
        newStatus: String,
        notes: String,
        performedBy: String
    ) {
        viewModelScope.launch {
            val item = imeiItems.value.find { it.imei == imei } ?: return@launch
            val updated = item.copy(
                status = newStatus,
                notes = notes
            )
            repository.insertImei(updated)
            logMovement(
                imei = imei,
                action = newStatus.lowercase(),
                fromUserId = "",
                toUserId = "",
                performedByUserId = performedBy
            )
        }
    }

    suspend fun markSoldInline(
        imei: String,
        saleId: String,
        customerName: String,
        agentName: String
    ) {
        val item = imeiItems.value.find { it.imei == imei } ?: return
        val updated = item.copy(
            status = "Sold",
            saleId = saleId
        )
        repository.insertImei(updated)
        logMovement(
            imei = imei,
            action = "sold",
            fromUserId = agentName,
            toUserId = customerName,
            performedByUserId = agentName
        )
    }

    fun markSold(
        imei: String,
        saleId: String,
        customerName: String,
        agentName: String
    ) {
        viewModelScope.launch {
            markSoldInline(imei, saleId, customerName, agentName)
        }
    }

    suspend fun logMovement(
        imei: String,
        action: String,
        fromUserId: String,
        toUserId: String,
        performedByUserId: String
    ) {
        val log = MovementLogEntity(
            id = UUID.randomUUID().toString(),
            imei = imei,
            action = action,
            fromUserId = fromUserId,
            toUserId = toUserId,
            performedByUserId = performedByUserId,
            timestamp = getCurrentDate()
        )
        repository.insertMovementLog(log)
    }
}
