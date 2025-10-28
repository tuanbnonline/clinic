package vn.vietlife.outpatientservice.business.event

import java.util.*

//EVENT XN
class LabPrescribedServiceEvent(
    val prescribedServices: List<PrescribedService>
)

class RoutinePrescribedService(val resultHeaderId: UUID, val sid: String, val serviceId: UUID, val separatePrint: Boolean)
class RoutinePrescribedServiceEvent(
    val prescribedServices: List<RoutinePrescribedService>


)

class CytologyPrescribedService(val resultHeaderId: UUID, val serviceId: UUID)
class CytologyPrescribedServiceEvent(
    val prescribedServices: List<CytologyPrescribedService>
)

class PathologyPrescribedService(val resultHeaderId: UUID, val serviceId: UUID)
class PathologyPrescribedServiceEvent(
    val prescribedServices: List<PathologyPrescribedService>
)

class MicrobiologyPrescribedService(val resultHeaderId: UUID, val serviceId: UUID)
class MicrobiologyPrescribedServiceEvent(
    val prescribedServices: List<MicrobiologyPrescribedService>
)

class TriplePrescribedService(val resultHeaderId: UUID, val serviceId: UUID)
class TriplePrescribedServiceEvent(
    val prescribedServices: List<TriplePrescribedService>
)


class DoublePrescribedService(val resultHeaderId: UUID, val serviceId: UUID)
class DoublePrescribedServiceEvent(
    val prescribedServices: List<DoublePrescribedService>
)
