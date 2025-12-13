package vn.vietlife.pharmaservice.business.pharma.dto.request.storagestockquantity

import java.util.*

data class GetAllByStorageAndPharmaIdsRequest(
    val storageId: UUID,
    val pharmaIds: List<UUID> = emptyList(),
)
