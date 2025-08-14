package vn.vietlife.pharmaservice.business.pharma.dto.request

import vn.vietlife.pharmaservice.business.constant.PresType
import java.util.*

data class DispensePresRequestDTO(
    val psdId: UUID,
    val type: PresType,
)
