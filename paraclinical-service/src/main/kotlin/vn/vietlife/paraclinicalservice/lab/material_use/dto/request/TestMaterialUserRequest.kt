package vn.vietlife.paraclinicalservice.lab.material_use.dto.request

import java.util.*

data class TestMaterialUsedRequest(
    //Chỉ những resultHeader chưa được kê vtth
    val resultHeaderIds: List<UUID>,
    val items: List<TestMaterialUsedItemRequest>,
)

data class TestMaterialUsedItemRequest(
    val pharmaId: UUID,
    val unitId: UUID,
    val quantityBase: Double,
    val quantity: Double,
    val count: Int
)
