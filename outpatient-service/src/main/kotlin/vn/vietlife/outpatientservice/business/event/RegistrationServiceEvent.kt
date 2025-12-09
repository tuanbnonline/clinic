package vn.vietlife.outpatientservice.business.event

import vn.vietlife.utils.feign.dto.request.paraclinical.DeletedParaclinicalService
import java.util.UUID

class RegistrationServicePendingEvent(
    val registerServiceIds: List<UUID>
)

class RegistrationServiceDeletedEvent(
    val deletedParaclinicalService: List<DeletedParaclinicalService>
)
