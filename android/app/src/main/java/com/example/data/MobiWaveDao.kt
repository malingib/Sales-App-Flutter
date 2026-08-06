package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MobiWaveDao {
    @Query("SELECT * FROM products")
    fun getProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Query("SELECT * FROM leads ORDER BY status ASC")
    fun getLeads(): Flow<List<LeadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: LeadEntity)

    @Query("SELECT * FROM sales")
    fun getSales(): Flow<List<SaleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: SaleEntity)

    @Query("SELECT * FROM commissions ORDER BY dateString DESC")
    fun getCommissions(): Flow<List<CommissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommission(commission: CommissionEntity)

    @Query("SELECT * FROM imei_items")
    fun getImeis(): Flow<List<ImeiEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImei(imei: ImeiEntity)

    @Query("SELECT * FROM movement_logs ORDER BY timestamp DESC")
    fun getMovementLogs(): Flow<List<MovementLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovementLog(log: MovementLogEntity)
}
