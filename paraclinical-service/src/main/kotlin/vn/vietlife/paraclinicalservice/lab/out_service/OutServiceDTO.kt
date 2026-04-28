package vn.vietlife.paraclinicalservice.lab.out_service

import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class OutServiceSearch(
    var pid: String? = null,
    var sid: String? = null,
    var registerCode: String? = null,
    var registerOrderNumber: String? = null,
    var patientName: String? = null,

    var resultHeaderStatuses: Array<String>? = emptyArray(),
    var serviceGroupCodes: MutableList<String>? = mutableListOf(),
    var requestTypes: List<UUID>? = listOf(),//Loai Tham Kham

    var fromOrderAt: LocalDate? = null,
    var toOrderAt: LocalDate? = null,
    var deptOrders: List<UUID>? = listOf(), //noi chi dinh
)

interface OutServiceSearchResponse {
    var resultHeaderId: UUID?
    var resultHeaderCode: String?
    var resultHeaderStatus: ClsServiceResultHeaderStatus?
    var pid: String?
    var sid: String?
    var registerCode: String?
    var registerOrderNumber: String?
    var patientName: String?
    var gender: String?
    var dateOfBirth: LocalDate?

    var deptOrder: UUID?
    var deptOrderName: String?

    var sentBy: UUID? //Nguoi GUi
    var sentByName: String?

    var sentOutFrom: UUID?//Noi GUi
    var sentOutFromName: String//Noi GUi


    var sentOutTo: UUID?// Co So gui XN NGoai(Melatec)
    var sentOutToName: String// Co So gui XN NGoai(Melatec)

    var receivedIn: UUID?
    var receivedInName: String?

    var sentOutAt: LocalDateTime? //thoi gian gui

    var reportedBy: UUID?
    var reportedName: String?
    var reportedAt: LocalDateTime?//thoi gian nhan KQ

    var signedAt: LocalDateTime?
    var signedBy: UUID?
    var signedName: String?
    var emergency: Boolean?
}


//Gui KQ
class SendOutServiceDetailResponse(
    var sentBy: UUID? = null,//nguoi gui
    var sentOutFrom: UUID? = null, //Noi (Phong) gui
    var sentOutTo: UUID? = null,// Co So gui XN NGoai(Melatec)
    var sentOutAt: LocalDateTime? = null, //thoi gian gui
    var noteSentOut: String? = null,
    var reportedBy: UUID? = null,//nguoi gui
    var reportedAt: LocalDateTime? = null,
    var receivedIn: UUID? = null,//Nguoi Nhan KQ
    var note: String? = null,
    var signedBy: UUID? = null,
    var signedAt: LocalDateTime? = null,
    var attachments: List<AttachmentFeignResponse> = listOf()
)

//Gui KQ
open class SentOutServiceRequest(
    var sentBy: UUID? = null,//nguoi gui
    var sentOutFrom: UUID? = null, //Noi (Phong) gui
    var sentOutTo: UUID? = null, //Gui toi Co So XN Ngoai
    var noteSentOut: String? = null
)

//Nhan KQ
open class ReportedOutServiceRequest {
    var reportedBy: UUID? = null //Nguoi nhan kq
    var receivedIn: UUID? = null//Nguoi Nhan KQ
    var signedBy: UUID? = null
    var note: String? = null
}

//Nhan KQ
open class SignedOutServiceRequest {
    var attachmentIds: Set<UUID> = setOf() // Sử dụng khi đã nhận KQ. Sau đó xóa file thay file mới. và trả KQ
    var signedBy: UUID? = null
    var note: String? = null
}

class SplitRegisterService {
    var registerServiceId: UUID? = null
    var registerOrderId: UUID? = null
    var serviceGroupId: UUID? = null
    var separatePrint: Boolean? = null
}

class SplitSendOutServiceRequest : SentOutServiceRequest() {
    var splitRegisterServices: List<SplitRegisterService>? = listOf()
}

//LabHistoryByRegisterProjection
interface LabHistoryByRegisterProjection {
    var registerOrderNumber: String?
    var orderAt: LocalDateTime?
    var serviceName: String?
    var parameterName: String?
    var resultValue: String?
    var unit: String?
    var typeData: String?
    var referenceRange: String?
    var abnormalFlag: String?
    var signedAt: LocalDateTime?
    var serviceResultHeaderId: UUID?
}