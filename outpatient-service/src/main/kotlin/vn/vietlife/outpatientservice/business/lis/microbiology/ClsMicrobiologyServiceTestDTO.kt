package vn.vietlife.outpatientservice.business.lis.microbiology

import vn.vietlife.outpatientservice.business.lis.entity.microbiology.CultivationStatus
import java.time.LocalDateTime
import java.util.*

enum class MicrobiologyKind {
    MICRO_OBSERVATION, CULTIVATION, ANTIBIOGRAM
}

class MicrobiologyServiceTestRequest(
//    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var status: String? = null,
    var microObservation: MicroObservation? = null,
    var cultivation: Cultivation? = null,
    var antibiogram: Antibiogram? = null,
) {

}

//Soi tuoi|Nhuom
class MicroObservation(
    var id: UUID? = null,
    var method: Long? = null,
    var serviceId: UUID? = null,
    var observationText: String? = null,
    var wbcCount: Long? = null,
    var rbcCount: Long? = null,
    var epithelialCellCount: Long? = null,
    var bacteriaCount: Long? = null,
    var note: String? = null,
)

//    Cultivation  //Nuoi cay | Dinh danh
class Cultivation(
    var id: UUID? = null,
    var serviceId: UUID? = null,
    var cultivationStatus: CultivationStatus? = null,
    var noGrowthDuration: Int? = null,
    var details: List<CultivationDetail>? = null,
    var note: String? = null,
)

class CultivationDetail(
    var id: UUID? = null,
    var cultivationId: UUID? = null,
    var organismId: UUID? = null,
    var quantity: Int? = null,
    var identificationMethod: Long? = null,
    var note: String? = null,
)


//    Antibiogram //Khang sinh do
class Antibiogram(
    var id: UUID? = null,
    var serviceId: UUID? = null,
    var cultivationId: UUID? = null,
    var methodId: UUID? = null,
    var details: List<AntibiogramDetail>? = null,
    var note: String? = null,
)

class AntibiogramDetail(
    var testDetailId: UUID? = null,

    var antibiogramId: UUID? = null,

    var antibioticId: UUID? = null,

    var result: String? = null,

    var zoneDiameter: Long? = null,

    var MIC_Value: String? = null,

    var IsManuallyEdited: Boolean? = null,
)

class MicrobiologyServiceTestResultResponse(
    var sid: String? = null,
    var reportedBy: UUID? = null,
    var signedBy: UUID? = null,
    var deptOrder: UUID? = null,
    var practiceMethod: UUID? = null,
    var note: String? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var status: String? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,
    var microObservation: MicroObservation? = null,
    var cultivation: Cultivation? = null,
    var antibiogram: Antibiogram? = null,
)