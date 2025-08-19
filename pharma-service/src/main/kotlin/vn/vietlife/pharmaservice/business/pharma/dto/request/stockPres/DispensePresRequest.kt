package vn.vietlife.pharmaservice.business.pharma.dto.request.stockPres

import java.util.*

data class DispensePresRequest(
    var psdIds: List<UUID>,
    var storageId: UUID,
)
