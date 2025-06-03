package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.utils.feign.dto.request.CustomerFeignRequest

data class ResponseLinkToCustomerRequest(
    val surveyResponseId: Long,
    val customerId: Long? = null,
    val customerRequest: CustomerFeignRequest? = null,
)
