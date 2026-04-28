package vn.vietlife.utils.feign.dto.request.pharma

import java.util.*

data class StockWastageByTestFeignRequest(
    val storageId: UUID,
    val patientId: UUID?,
    //Nhóm theo pharmaType
    val items: List<StockWastageByTestItemsFeignRequest>
)

data class StockWastageByTestItemsFeignRequest(
    val quantity: Double,
    val pharmaId: UUID,
    val unitId: UUID,
    val quantityBase: Double?,
)

