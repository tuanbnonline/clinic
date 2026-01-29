package vn.vietlife.pharmaservice.business.pharma.dto.response

import vn.vietlife.pharmaservice.business.pharma.dto.DistributedBatchPharma
import java.util.*

data class CanBookResponse(
    val pharmaId: UUID,
    val quantity: Double,
    val lackQuantity: Double,
)

interface RemainProjection {
    fun getPharmaId(): UUID
    fun getRemain(): Double
}

data class PharmaAllocation(
    val pharmaId: UUID,
    val allocations: List<DistributedBatchPharma>
)
