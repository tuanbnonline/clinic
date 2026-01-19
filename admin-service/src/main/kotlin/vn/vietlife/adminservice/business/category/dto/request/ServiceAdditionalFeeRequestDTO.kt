package vn.vietlife.adminservice.business.category.dto.request

import jakarta.validation.constraints.DecimalMin
import java.math.BigDecimal
import java.util.*

data class ServiceAdditionalFeeRequestDTO(
    var serviceId: UUID? = null,
    var additionalFeeList: List<AdditionalFee> = emptyList()
)

data class AdditionalFee(
    var id: UUID? = null,
    var step: Int? = null,
    @field:DecimalMin("0", message = "Phí bổ sung không được âm")
    var additionalFee: BigDecimal? = null
)