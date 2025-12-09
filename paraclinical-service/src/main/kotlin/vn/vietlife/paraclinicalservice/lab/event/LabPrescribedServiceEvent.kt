package vn.vietlife.paraclinicalservice.lab.event

import java.util.*

class LabPrescribedService(
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var serviceTypeCode: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupCode: String? = null,
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var testParameter: Boolean? = null,
    var separatePrint: Boolean? = null,
    var registerServiceId: UUID? = null,
    var registerOrderId: UUID? = null,
    var registerOrderNumber: String? = null,
    var deptOrder: UUID? = null,
    var userOrder: UUID? = null,
    var deptService: UUID? = null,
    var isSentOut: Boolean? = false,
    var resultHeaderId: UUID? = null,
)

class LabDeletedPrescribedService(
    var resultHeaderId: UUID? = null,
    var registerServiceId: UUID? = null,
    var registerOrderId: UUID? = null,
    var serviceTypeCode: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupCode: String? = null,
)


//EVENT XN
class LabPrescribedServiceEvent(
    val prescribedServices: List<LabPrescribedService>
)

class LabPrescribedServiceDeletedEvent(
    val deletedPrescribedServices: List<LabDeletedPrescribedService>
)


class RoutinePrescribedService(
    val resultHeaderId: UUID,
    val sid: String,
    val serviceId: UUID,
    val separatePrint: Boolean
)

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

//Deleted
class RoutinePrescribedServiceDeletedEvent(
    val prescribedServices: List<LabDeletedPrescribedService>
)

class CytologyPrescribedServiceDeletedEvent(
    val prescribedServices: List<LabDeletedPrescribedService>
)

class PathologyPrescribedServiceDeletedEvent(
    val prescribedServices: List<LabDeletedPrescribedService>
)

class MicrobiologyPrescribedServiceDeletedEvent(
    val prescribedServices: List<LabDeletedPrescribedService>
)

class TriplePrescribedServiceDeletedEvent(
    val prescribedServices: List<LabDeletedPrescribedService>
)

class DoublePrescribedServiceDeletedEvent(
    val prescribedServices: List<LabDeletedPrescribedService>
)