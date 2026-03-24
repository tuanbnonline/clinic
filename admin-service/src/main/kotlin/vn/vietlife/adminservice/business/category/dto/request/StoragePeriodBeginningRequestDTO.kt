package vn.vietlife.adminservice.business.category.dto.request

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import vn.vietlife.core.constant.admin.StoragePeriodBeginningStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StoragePeriodBeginningRequestDTO(
    var id: UUID? = null,
    var storagePeriodId: UUID? = null,
    var storageId: UUID? = null,
//    var pharmaId: UUID? = null,
    var pharmaCode: String? = null,
//    var pharmaName: String? = null,
//    var unitId: UUID? = null,
//    var unitName: String? = null,
    var batchNumber: String? = null,
//    var docRef: UUID? = null,
    @field:NotNull
    var docCode: String,
    @field:DecimalMin("0", message = "Giá mua không được âm")
    var pricePurchase: BigDecimal? = null,
    @field:DecimalMin("0", message = "Giá vốn không được âm")
    var priceCost: BigDecimal? = null,
    @field:DecimalMin("0", message = "Giá bán không được âm")
    var priceSell: BigDecimal? = null,
    var quantity: Double? = null,
    var expireDate: LocalDate? = null,
//    var docDate: LocalDate? = null,
    var status: StoragePeriodBeginningStatus? = null,
    var isActive: Boolean? = false,
)