package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val brand: String,
    val model: String,
    val price: Double,
    val commissionAgent: Double,
    val commissionManager: Double,
    val dailyPayment: Double = 0.0,
    val weeklyPayment: Double = 0.0,
    val imeiNumbers: String = "",
    val assignedTeamManager: String = "",
    val assignedAgent: String = "",
    val isCollected: Boolean = false
)

@Entity(tableName = "leads")
data class LeadEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val customerPhone: String,
    val status: String,
    val notes: String = "",
    val phoneType: String = "",
    val location: String = "",
    val dateCreated: String = "",
    val promiseDate: String = ""
)

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey val id: String,
    val leadId: String,
    val productId: String,
    val amount: Double,
    val paymentStatus: String,
    val dateString: String = ""
)

@Entity(tableName = "commissions")
data class CommissionEntity(
    @PrimaryKey val id: String,
    val saleId: String,
    val recipientName: String,
    val role: String,
    val amount: Double,
    val status: String,
    val dateString: String = ""
)

@Entity(tableName = "imei_items")
data class ImeiEntity(
    @PrimaryKey val imei: String,
    val serialNumber: String = "",
    val productId: String,
    val brand: String,
    val model: String,
    val status: String, // "In Stock", "With TM", "With Agent", "Sold", "Defective"
    val assignedTeamManager: String = "",
    val assignedAgent: String = "",
    val addedByUserId: String = "Regional Manager",
    val notes: String = "",
    val saleId: String = ""
)

@Entity(tableName = "movement_logs")
data class MovementLogEntity(
    @PrimaryKey val id: String,
    val imei: String,
    val action: String, // "added", "assigned", "transferred", "sold", "defective"
    val fromUserId: String = "",
    val toUserId: String = "",
    val performedByUserId: String = "",
    val timestamp: String = ""
)

