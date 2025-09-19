package vn.vietlife.outpatientservice.business.event

import java.util.*

//EVENT XN
class LisPrescribedService() : ClsPrescribedService()
class LisPrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)

class HBUPrescribedService(val registerOrderId: UUID, val resultHeaderId: UUID, val sid: String)
class HBUPrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)

class CytologyPrescribedService(val resultHeaderId: UUID, val serviceId: UUID)
class CytologyPrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)

class PathologyPrescribedService(val resultHeaderId: UUID, val serviceId: UUID)
class PathologyPrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)

class MicrobiologyPrescribedService(
    val resultHeaderId: UUID,
    val serviceId: UUID,
    val serviceGroupCode: String
)

class MicrobiologyPrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)

