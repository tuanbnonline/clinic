package vn.vietlife.outpatientservice.business.cls.microbiology

import jakarta.persistence.Column
import vn.vietlife.outpatientservice.business.cls.entity.microbiology.CultivationStatus
import java.time.LocalDateTime

enum class MicrobiologyKind {
    MICRO_OBSERVATION, CULTIVATION, ANTIBIOGRAM
}

class MicrobiologyServiceTestRequest(
    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var status: String? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,
    var microbiologyKind: MicrobiologyKind,
//    var serviceTestResult: T
    var microObservation: MicroObservation? = null,
    var cultivation: List<Cultivation>? = null,
    var antibiogram: Antibiogram? = null,
) {
//

}

//Soi tuoi|Nhuom
class MicroObservation(
    var id: Long? = null,
    var method: Long? = null,
    var serviceId: Long? = null,
    var observationText: String? = null,
    var wbcCount: Long? = null,
    var rbcCount: Long? = null,
    var epithelialCellCount: Long? = null,
    var bacteriaCount: Long? = null,
    var note: String? = null,
)

//    Cultivation  //Nuoi cay | Dinh danh
class Cultivation(
    var id: Long? = null,
    var serviceId: Long? = null,
    var cultivationStatus: CultivationStatus? = null,
    var noGrowthDuration: Int? = null,
    var organismId: Long? = null,
    var quantity: Long? = null,
    var identificationMethod: Long? = null,
    var note: String? = null,
)


//    Antibiogram //Khang sinh do
class Antibiogram(
    var id: Long? = null,
    var serviceId: Long? = null,
    var cultivationId: Long? = null,
    var methodId: Long? = null,
    var details: List<AntibiogramDetail>? = null,
    var note: String? = null,
)

class AntibiogramDetail(
    var testDetailId: Long? = null,

    var antibiogramId: Long? = null,

    var antibioticId: Long? = null,

    var result: String? = null,

    var zoneDiameter: Long? = null,

    var MIC_Value: String? = null,

    var IsManuallyEdited: Boolean? = null,
)

class MicrobiologyServiceTestResponse(
    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
    var note: String? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var status: String? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,
    var serviceId: Long? = null,
    var serviceCode: Long? = null,
    var microObservation: MicroObservation? = null,
    var cultivation: Cultivation? = null,
    var antibiogram: Antibiogram? = null,
)