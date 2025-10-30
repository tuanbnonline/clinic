package vn.vietlife.utils.feign.dto.request.pharma

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StorageStockQuantityFeignRequest(
    var storageId: UUID? = null, //sys_storage.id
    var pharmaId: UUID? = null, //sys_pharma.id
    var batchNumber: String? = null, //storage_stock_quantity
    var docRef: UUID? = null, //storage_stock_quantity.doc_ref
    var pricePurchase: BigDecimal? = null, //storage_stock_quantity
    var priceCost: BigDecimal? = null, //storage_stock_quantity
    var priceSell: BigDecimal? = null, //storage_stock_quantity
    var quantity: Double? = null, //storage_stock_quantity
    var expireDate: LocalDate? = null, //storage_stock_quantity
    var docDate: LocalDate? = null, //storage_stock_quantity
    var status: String? = null,
)