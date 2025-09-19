package vn.vietlife.outpatientservice.business.lis.microbiology

import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.CultivationStatus
import vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis.HBUTestResultAttachmentResponse
import java.time.LocalDateTime
import java.util.*

enum class MicrobiologyKind {
    MICRO_OBSERVATION, CULTIVATION, ANTIBIOGRAM
}

class MicrobiologyServiceTestRequest(
    var reportedBy: UUID? = null,
    var deptOrder: UUID? = null,
    var practiceMethod: UUID? = null,
    var conclusion: String? = null,
    var description: String? = null,

    var microObservation: MicroObservation? = null,
    var cultivation: Cultivation? = null,
    var antibiogram: Antibiogram? = null,
) {

}

//Soi tuoi|Nhuom
class MicroObservation(
    var id: UUID? = null,
    var method: UUID? = null,
    var serviceId: UUID? = null,
    var observationText: String? = null,// Nội dung mô tả chi tiết từ Rich Text Editor
    var wbcCount: UUID? = null, //Bạch cầu
    var rbcCount: UUID? = null, //hồng cầu
    var epithelialCellCount: UUID? = null,// tế bào biểu mô
    var bacteriaCount: UUID? = null, //Số lượng tế bào vi khuẩn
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
    var identificationMethod: UUID? = null,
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
    var id: UUID? = null,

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
    var status: ClsServiceResultHeaderStatus? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,
    var attachments: List<MicrobiologyAttachmentResponse> = listOf(),
    var imageAttachments: List<MicrobiologyAttachmentResponse> = listOf(),

    var microObservation: MicroObservation? = null,
    var cultivation: Cultivation? = null,
    var antibiogram: Antibiogram? = null,
)

class MicrobiologyAttachmentResponse {
    var fileName: String? = null
    var fileUrl: String? = null
}