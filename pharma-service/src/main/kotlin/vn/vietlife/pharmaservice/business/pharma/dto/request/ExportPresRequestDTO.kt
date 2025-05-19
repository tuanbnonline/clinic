package vn.vietlife.pharmaservice.business.pharma.dto.request

import vn.vietlife.pharmaservice.business.pharma.constant.PresType

data class ExportPresRequestDTO(
    val psdId: Long,
    val type: PresType,
)
