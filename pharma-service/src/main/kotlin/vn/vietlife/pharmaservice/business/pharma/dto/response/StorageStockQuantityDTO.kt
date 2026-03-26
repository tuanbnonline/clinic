package vn.vietlife.pharmaservice.business.pharma.dto.response

import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import java.io.Serializable
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StorageStockQuantityDTO(
    var id: UUID? = null,
    var storageId: UUID? = null,
    var pharmaId: UUID? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var activeIngredient: String? = null,
    var batchNumber: String? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var quantity: Double? = null,
    var expireDate: LocalDate? = null,

    var priceSell: BigDecimal? = null,
    var docRef: UUID? = null,
    var docCode: String? = null,
    var docDate: LocalDate? = null,
) : Serializable {
    constructor(entity: StorageStockQuantity) : this(
        id = entity.id,
        storageId = entity.storageId,
        pharmaId = entity.pharmaId,
        batchNumber = entity.batchNumber,
        pricePurchase = entity.pricePurchase,
        priceCost = entity.priceCost,
        quantity = entity.quantity,
        expireDate = entity.expireDate,
        priceSell = entity.priceSell,
        docRef = entity.docRef,
        docDate = entity.docDate,
    )

    constructor(entity: StorageStockQuantity, docReceipt: StockDocument?) : this(
        id = entity.id,
        storageId = entity.storageId,
        pharmaId = entity.pharmaId,
        batchNumber = entity.batchNumber,
        pricePurchase = entity.pricePurchase,
        priceCost = entity.priceCost,
        quantity = entity.quantity,
        expireDate = entity.expireDate,
        priceSell = entity.priceSell,
        docRef = entity.docRef,
        docDate = entity.docDate,
        docCode = docReceipt?.code,
    )
}