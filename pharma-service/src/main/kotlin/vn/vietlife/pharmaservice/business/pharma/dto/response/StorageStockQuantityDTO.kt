package vn.vietlife.pharmaservice.business.pharma.dto.response

import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import java.io.Serializable
import java.math.BigDecimal
import java.time.LocalDateTime

data class StorageStockQuantityDTO(
    var id: Long? = null,
    var storageId: Long? = null,
    var pharmaId: Long? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var activeIngredient: String? = null,
    var batchNumber: String? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var quantity: Double? = null,
    var expireDate: LocalDateTime? = null,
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
    )
}