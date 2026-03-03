package vn.vietlife.customerservice.business.pricePolicy.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class ExportPricePolicyResponseDTO(

    var index: Int? = 0,

    var id: UUID? = null,

    var siteId: UUID? = null,
    var siteName: String? = null,

    var code: String? = null,
    var name: String? = null,

    var effectiveDate: LocalDate? = null,
    var expireDate: LocalDate? = null,

    var documentNumber: String? = null,

    var registerTypeId: UUID? = null,
    var registerTypeName: String? = null,

    var priceTypeId: UUID? = null,
    var priceTypeName: String? = null,

    var scope: String? = null,

    var maxLimitOutpatient: BigDecimal? = null,
    var maxLimitInpatient: BigDecimal? = null,

    var description: String? = null,

    var isActive: Boolean? = null,
    var isDeleted: Boolean? = null,

    var effectiveDateString: String? = null,
    var expireDateString: String? = null,

    var maxLimitOutpatientString: String? = null,
    var maxLimitInpatientString: String? = null,
    var statusIsActiveString: String? = null,
)