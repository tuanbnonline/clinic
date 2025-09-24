package vn.vietlife.outpatientservice.business.lis.lis_test_result.dto

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class OutServiceSearch(
    var pid: String? = null,
    var sid: String? = null,
    var registerCode: String? = null,
    var registerOrderNumber: String? = null,
    var patientName: String? = null,

    var fromDateOfBirth: LocalDate? = null,
    var toDateOfBirth: LocalDate? = null,

    var serviceGroupCode: String? = null,

    var requestType: UUID? = null,//Loai Tham Kham
    var fromOrderAt: LocalDate? = null,
    var toOrderAt: LocalDate? = null,
    var deptOrders: List<UUID>? = listOf(), //noi chi dinh
)


interface OutServiceSearchResponse {
    var resultHeaderId: UUID?
    var pid: String?
    var sid: String?
    var registerCode: String?
    var registerOrderNumber: String?
    var patientName: String?
    var gender: String?
    var dateOfBirth: LocalDate?

    var deptOrder: UUID?
    var deptOrderName: String?

    var deptSentOut: UUID?//Noi gui
    var deptSentOutName: String//Noi gui

    var sentOutAt: LocalDateTime? //thoi gian gui
    var userSentOut: UUID?
    var userSentOutName: String? //nguoi gui

    var reportedBy: UUID?
    var reportedName: String?
    var reportedAt: LocalDateTime?//thoi gian nhan KQ

    var signedAt: LocalDateTime?
    var signedBy: UUID?
    var signedName: String?
}


//Gui KQ
class SendOutServiceDetailResponse(
    var deptSentOut: UUID? = null,//Noi gui
    var sentOutBy: UUID? = null, //nguoi gui
    var sentOutAt: LocalDateTime? = null, //thoi gian gui
    var noteSentOut: String? = null,
    var reportedBy: UUID? = null,
    var reportedAt: LocalDateTime? = null,
    var note: String? = null,
    var signedAt: LocalDateTime? = null,
    var attachments: List<SendOutAttachmentResponse> = listOf()
)

class SendOutAttachmentResponse {
    var fileName: String? = null
    var fileUrl: String? = null
}


//Gui KQ
open class SentOutServiceRequest(
    var deptSentOut: UUID? = null,//Noi gui
    var sentOutBy: UUID? = null, //nguoi gui
    var noteSentOut: String? = null
)

//Nhan KQ
open class ReportedOutServiceRequest(
    var reportedBy: UUID? = null,
    var note: String? = null
)

