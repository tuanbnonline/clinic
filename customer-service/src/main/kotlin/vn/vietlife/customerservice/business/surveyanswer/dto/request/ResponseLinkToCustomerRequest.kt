package vn.vietlife.customerservice.business.surveyanswer.dto.request

import vn.vietlife.utils.feign.dto.request.outpatient.CustomerFeignRequest
import java.util.*


data class ResponseLinkToCustomerRequest(
    var surveyResponseId: UUID? = null,
    var customerId: UUID? = null,
    var customerRequest: CustomerFeignRequest? = null,
)