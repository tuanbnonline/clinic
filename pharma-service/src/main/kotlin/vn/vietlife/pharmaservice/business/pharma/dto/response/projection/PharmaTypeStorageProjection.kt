package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface PharmaTypeStorageProjection {
    val pharmaId: UUID?
    val pharmaName: String?
    val pharmaCode: String?
    val remainQuantity: Long?
    val unitId: UUID?
}