package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.utils.feign.dto.request.outpatient.CustomerFeignRequest
import java.util.*

data class ResponseLinkToCustomerRequest(
    val surveyResponseId: UUID,
    val customerId: UUID? = null,
    val customerRequest: CustomerFeignRequest? = null,
)
