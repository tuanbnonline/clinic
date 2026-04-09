package vn.vietlife.paraclinicalservice.lab.event

import java.util.*


class PrescribedService {
    var serviceGroupId: UUID? = null
    var serviceGroupCode: String? = null
    var serviceId: UUID? = null
    var isLis: Boolean? = null
    var testParameter: Boolean? = null
    var separatePrint: Boolean? = null
    var registerServiceId: UUID? = null
    var registerOrderId: UUID? = null
    var registerOrderNumber: String? = null
    var deptService: UUID? = null
    var isSentOut: Boolean? = false
}

class LabServiceExecuteEvent(val labAnalyzerId: UUID?, val prescribedServices: List<PrescribedService>, val practiceMethod: UUID)
class LabServiceCancelExecuteEvent(val labAnalyzerId: UUID?, val prescribedServices: List<PrescribedService>)

open class LabExecuteService(val resultHeaderId: UUID, val serviceId: UUID)

class RoutineExecuteService(
    resultHeaderId: UUID,
    serviceId: UUID,
    val sid: String,
    val separatePrint: Boolean
) : LabExecuteService(resultHeaderId, serviceId)

class RoutineServiceExecuteEvent(
    val prescribedServices: List<RoutineExecuteService>
)

class CytologyServiceExecuteEvent(
    val prescribedServices: List<LabExecuteService>
)

class PathologyServiceExecuteEvent(
    val prescribedServices: List<LabExecuteService>
)

class MicrobiologyServiceExecuteEvent(
    val prescribedServices: List<LabExecuteService>
)

class TripleServiceExecuteEvent(
    val prescribedServices: List<LabExecuteService>
)

class DoublePrescribedServiceEvent(
    val prescribedServices: List<LabExecuteService>
)

//Deleted
class RoutineServiceDeletedEvent(
    val prescribedServices: List<LabDeletedService>
)

class CytologyServiceDeletedEvent(
    val prescribedServices: List<LabDeletedService>
)

class PathologyServiceDeletedEvent(
    val prescribedServices: List<LabDeletedService>
)

class MicrobiologyServiceDeletedEvent(
    val prescribedServices: List<LabDeletedService>
)

class TripleServiceDeletedEvent(
    val prescribedServices: List<LabDeletedService>
)

class DoubleServiceDeletedEvent(
    val prescribedServices: List<LabDeletedService>
)