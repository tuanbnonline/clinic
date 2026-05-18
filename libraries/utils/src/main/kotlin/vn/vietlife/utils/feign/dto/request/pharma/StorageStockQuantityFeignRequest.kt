package vn.vietlife.utils.feign.dto.request.pharma

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

//Gửi sang biên pharma để tạo tồn kho
data class StorageStockQuantityFeignRequest(
    var storageId: UUID, //sys_storage.id
    var pharmaId: UUID, //sys_pharma.id
    var unitId: UUID,
    var batchNumber: String, //storage_stock_quantity
    var docRef: UUID? = null, //storage_stock_quantity.doc_ref
    var docCode: String,
    var pricePurchase: BigDecimal, //storage_stock_quantity
    var priceCost: BigDecimal, //storage_stock_quantity
    var priceSell: BigDecimal, //storage_stock_quantity
    var quantity: Double, //storage_stock_quantity
    var expireDate: LocalDate, //storage_stock_quantity
)