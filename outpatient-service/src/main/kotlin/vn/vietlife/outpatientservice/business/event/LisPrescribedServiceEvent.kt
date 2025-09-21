package vn.vietlife.outpatientservice.business.event

import java.util.*

//EVENT XN
class LisPrescribedService() : ClsPrescribedService()
class LisPrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)

class HBUPrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)

class CytologyPrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)

class PathologyPrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)


class MicrobiologyPrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)


class TriplePrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)

class DoublePrescribedServiceEvent(
    val prescribedServices: List<ClsPrescribedService>
)
