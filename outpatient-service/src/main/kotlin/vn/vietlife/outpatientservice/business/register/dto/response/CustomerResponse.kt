package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.outpatientservice.business.register.dto.request.AdditionalInformation
import vn.vietlife.outpatientservice.business.register.dto.request.AdministrativeInformation
import java.util.*

data class CustomerResponse(
    val id: UUID? = null,
    var administrativeInfo: AdministrativeInformation = AdministrativeInformation(),

    var additionalInfo: AdditionalInformation = AdditionalInformation(),
)