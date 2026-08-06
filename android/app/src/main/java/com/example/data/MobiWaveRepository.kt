package com.example.data

import kotlinx.coroutines.flow.Flow

class MobiWaveRepository(private val dao: MobiWaveDao) {
    val allProducts: Flow<List<ProductEntity>> = dao.getProducts()
    val allLeads: Flow<List<LeadEntity>> = dao.getLeads()
    val allSales: Flow<List<SaleEntity>> = dao.getSales()
    val allCommissions: Flow<List<CommissionEntity>> = dao.getCommissions()
    val allImeis: Flow<List<ImeiEntity>> = dao.getImeis()
    val allMovementLogs: Flow<List<MovementLogEntity>> = dao.getMovementLogs()

    suspend fun insertProduct(product: ProductEntity) {
        dao.insertProduct(product)
    }

    suspend fun insertLead(lead: LeadEntity) {
        dao.insertLead(lead)
    }

    suspend fun insertSale(sale: SaleEntity) {
        dao.insertSale(sale)
    }

    suspend fun insertCommission(commission: CommissionEntity) {
        dao.insertCommission(commission)
    }

    suspend fun insertImei(imei: ImeiEntity) {
        dao.insertImei(imei)
    }

    suspend fun insertMovementLog(log: MovementLogEntity) {
        dao.insertMovementLog(log)
    }
}
