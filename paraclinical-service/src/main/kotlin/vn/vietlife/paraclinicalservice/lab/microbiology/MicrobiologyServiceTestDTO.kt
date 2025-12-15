package vn.vietlife.paraclinicalservice.lab.microbiology

import vn.vietlife.core.constant.outpatient.CultivationStatus
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderRequest
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderResponse
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import vn.vietlife.utils.payload.AttachmentResponse
import java.util.*


class MicrobiologyServiceTestResultRequest(
    var microObservation: MicroObservation? = null,
    var cultivation: Cultivation? = null,
    var antibiogram: Antibiogram? = null,
): ResultHeaderRequest()

//Soi tuoi|Nhuom
class MicroObservation(
    var id: UUID? = null,
    var method: UUID? = null,
    var serviceId: UUID? = null,
    var resultTemplateAttachmentIds: Set<UUID>? = null,
    var testResultAttachmentIds: Set<UUID>? = null,
    var observationText: String? = null,// Nội dung mô tả chi tiết từ Rich Text Editor
    var wbcCount: UUID? = null, //Bạch cầu
    var rbcCount: UUID? = null, //hồng cầu
    var epithelialCellCount: UUID? = null,// tế bào biểu mô
    var bacteriaCount: UUID? = null, //Số lượng tế bào vi khuẩn
    var note: String? = null,
    var attachments: List<AttachmentFeignResponse> = listOf(),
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
    var microObservation: MicroObservation? = null,
    var cultivation: Cultivation? = null,
    var antibiogram: Antibiogram? = null,
): ResultHeaderResponse()