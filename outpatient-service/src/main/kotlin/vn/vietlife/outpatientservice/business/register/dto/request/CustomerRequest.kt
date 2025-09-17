package vn.vietlife.outpatientservice.business.register.dto.request

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull

data class CustomerRequest(
    //Hanh chinh
    @field:Valid
    @field:NotNull
    var administrativeInfo: AdministrativeInformation,
    @field:Valid
    var additionalInfo: AdditionalInformation? = null,
    @field:Valid
    var relativeInfo: RelativeInformation? = null,
)
