package vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres

import java.util.*

data class DispensePresRequest(
    var psdIds: List<UUID>,
    var storageId: UUID,
)
