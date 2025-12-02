package vn.vietlife.adminservice.business.category.dto.request

import java.math.BigDecimal
import java.util.UUID

data class ServiceAdditionalFeeRequestDTO(
    var serviceId: UUID? = null,
    var additionalFeeList: List<AdditionalFee> = emptyList()
)

data class AdditionalFee(
    var id: UUID? = null,
    var step: Int? = null,
    var additionalFee: BigDecimal? = null
)