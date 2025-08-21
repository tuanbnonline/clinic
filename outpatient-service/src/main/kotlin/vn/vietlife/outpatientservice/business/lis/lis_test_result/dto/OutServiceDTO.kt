package vn.vietlife.outpatientservice.business.lis.lis_test_result.dto

import org.springframework.web.multipart.MultipartFile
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

    var visitType: UUID? = null,//Loai Tham Kham
    var fromOrderAt: LocalDate? = null,
    var toOrderAt: LocalDate? = null,
    var deptOrder: String? = null, //noi chi dinh
)


interface OutServiceSearchResponse {
    var pid: String?
    var sid: String?
    var registerCode: String?
    var registerOrderNumber: String?
    var patientName: String?
    var gender: String?
    var dateOfBirth: LocalDate?
    var deptOrder: UUID?
    var deptName: String?
    var referralLabName: String?//Noi gui
    var sentOutAt: LocalDateTime? //thoi gian gui
    var sentOutBy: UUID?
    var sentOutName: String? //nguoi gui
    var receivedOutAt: LocalDateTime?//thoi gian nhan KQ
    var signedAt: LocalDateTime?
    var signedBy: UUID?
    var signedName: String?
    var outService: Boolean?
}

//Gui KQ
open class SendOutService(
    var deptSentOut: UUID? = null,//Noi gui
    var userSentOut: UUID? = null, //nguoi gui
    var note: String? = null
)

class SendOutServiceResponse(
    var deptSentOut: UUID? = null,//Noi gui
    var userSentOut: UUID? = null, //nguoi gui
    var note: String? = null,
    var sentOutAt: LocalDateTime? = null, //thoi gian gui
)

//Nhan KQ
open class ReportedOutService(
    var reportedBy: UUID? = null,
    var attachFile: MultipartFile? = null,
    var note: String? = null
)

class ReportedOutServiceResponse(
    var reportedAt: LocalDateTime? = null,
    var attachFileUrl: String? = null,
    var note: String? = null
)


//Tra KQ
class DeliveryOutService(
    var signedBy: UUID? = null,
)

class DeliveryOutServiceResponse(
    var signedAt: LocalDateTime? = null,
)


