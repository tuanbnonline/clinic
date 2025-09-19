package vn.vietlife.outpatientservice.business.event

import java.util.*

//EVENT XN
class LisPrescribedService() : ClsPrescribedService()
class LisPrescribedServiceEvent(
    val prescribedServices: List<LisPrescribedService>
)

class HBUPrescribedService(val registerOrderId: UUID, val resultHeaderId: UUID, val sid: String)
class HBUPrescribedServiceEvent(
    val prescribedServices: List<HBUPrescribedService>
)

class CytologyPrescribedService(val resultHeaderId: UUID, val serviceId: UUID)
class CytologyPrescribedServiceEvent(
    val prescribedServices: List<CytologyPrescribedService>
)

class PathologyPrescribedService(val resultHeaderId: UUID, val serviceId: UUID)
class PathologyPrescribedServiceEvent(
    val prescribedServices: List<PathologyPrescribedService>
)

class MicrobiologyPrescribedService(
    val resultHeaderId: UUID,
    val serviceId: UUID,
    val serviceGroupCode: String
)

class MicrobiologyPrescribedServiceEvent(
    val prescribedServices: List<MicrobiologyPrescribedService>
)

