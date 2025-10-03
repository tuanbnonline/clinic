package vn.vietlife.reportservice.form.payload.dataobject.serviceresult

import vn.vietlife.reportservice.form.payload.projection.serviceresult.ServiceResultRadiologyProjection
import vn.vietlife.utils.payload.IAttachmentResponse

data class ServiceResultRadiologyData(
    val data: ServiceResultRadiologyProjection? = null,
    val attachments: List<IAttachmentResponse>? = listOf(),
)
