package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.constant.StoragePeriodBeginningStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class StoragePeriodBeginningRequestDTO(
    var id: UUID? = null,
    var storagePeriodId: UUID? = null,
    var storageId: UUID? = null,
    var pharmaId: UUID? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var unitId: UUID? = null,
    var unitName: String? = null,
    var batchNumber: String? = null,
    var docRef: UUID? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var quantity: Double? = null,
    var expireDate: LocalDate? = null,
    var docDate: LocalDate? = null,
    var status: StoragePeriodBeginningStatus? = null,
    var isActive: Boolean? = false,
)