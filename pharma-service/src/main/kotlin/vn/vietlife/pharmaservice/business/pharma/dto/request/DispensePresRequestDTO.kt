package vn.vietlife.pharmaservice.business.pharma.dto.request

import vn.vietlife.pharmaservice.business.constant.PresType

data class DispensePresRequestDTO(
    val psdId: Long,
    val type: PresType,
)
