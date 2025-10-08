package vn.vietlife.reportservice.paraclinical.dto.serviceresult

import vn.vietlife.utils.payload.IAttachmentResponse

data class ServiceResultRadiologyData(
    val data: ServiceResultRadiologyProjection? = null,
    val attachments: List<IAttachmentResponse>? = listOf(),
)
data class ServiceResultFunctionTestData(
    val data: ServiceResultFunctionTestProjection? = null,
    val attachments: List<IAttachmentResponse>? = listOf(),
)
