package vn.vietlife.pharmaservice.business.pharma.dto.request

import java.util.*

data class CanBookRequest(
    val pharmaId: UUID, val quantity: Double
)