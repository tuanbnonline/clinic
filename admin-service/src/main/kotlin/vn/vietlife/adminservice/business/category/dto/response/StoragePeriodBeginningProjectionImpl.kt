package vn.vietlife.adminservice.business.category.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StoragePeriodBeginningProjectionImpl(
    private val storageId: UUID? = null,
    private val pharmaId: UUID? = null,
    private val pharmaCode: String? = null,
    private val pharmaName: String? = null,
    private val unitId: UUID? = null,
    private val unitCode: String? = null,
    private val unitName: String? = null,
    private val batchNumber: String? = null,
    private val docRef: UUID? = null,
    private val expireDate: LocalDate? = null,
    private val docDate: LocalDate? = null,
    private val pharmaStockDocumentCode: String? = null,
    private val pricePurchase: BigDecimal? = null,
    private val priceCost: BigDecimal? = null,
    private val priceSell: BigDecimal? = null,
    private val quantity: Double? = null
) : StoragePeriodBeginningProjection {

    override fun getStorageId() = storageId
    override fun getPharmaId() = pharmaId
    override fun getPharmaCode() = pharmaCode
    override fun getPharmaName() = pharmaName
    override fun getUnitId() = unitId
    override fun getUnitCode() = unitCode
    override fun getUnitName() = unitName
    override fun getBatchNumber() = batchNumber
    override fun getDocRef() = docRef
    override fun getExpireDate() = expireDate
    override fun getDocDate() = docDate
    override fun getPharmaStockDocumentCode() = pharmaStockDocumentCode
    override fun getPricePurchase() = pricePurchase
    override fun getPriceCost() = priceCost
    override fun getPriceSell() = priceSell
    override fun getQuantity() = quantity
}
