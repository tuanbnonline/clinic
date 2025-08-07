package vn.vietlife.outpatientservice.business.event
//EVENT XN
class LisPrescribedService() : ClsPrescribedService()
class LisPrescribedServiceEvent(
    val prescribedServices: List<LisPrescribedService>
)


class CytologyPrescribedService(val serviceHeaderId: Long, val serviceId: Long)
class CytologyPrescribedServiceEvent(
    val prescribedServices: List<CytologyPrescribedService>
)

class PathologyPrescribedService(val serviceHeaderId: Long, val serviceId: Long)
class PathologyPrescribedServiceEvent(
    val prescribedServices: List<PathologyPrescribedService>
)

class MicrobiologyPrescribedService(
    val serviceHeaderId: Long,
    val serviceId: Long,
    val serviceGroupCode: String
)

class MicrobiologyPrescribedServiceEvent(
    val prescribedServices: List<MicrobiologyPrescribedService>
)

