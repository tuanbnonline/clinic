package vn.vietlife.paraclinicalservice.lab.event

import java.util.UUID

class LabDeletedService(
    var resultHeaderId: UUID? = null,
    var registerServiceId: UUID? = null,
    var registerOrderId: UUID? = null,
    var serviceTypeCode: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupCode: String? = null,
)
class LabServiceDeletedEvent(
    val deletedPrescribedServices: List<LabDeletedService>
)