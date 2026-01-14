package vn.vietlife.pacs.dto.request

import java.sql.Timestamp
import java.time.LocalDateTime

data class PacsSendResultToHisRequest(
    val bundle: Bundle,
    val patient: Patient,
    val serviceRequest: ServiceRequest,
    val imagingStudy: ImagingStudy,
)

data class Bundle(
    var id : String,
    var timestamp: Timestamp = Timestamp.valueOf(LocalDateTime.now()),
)

//data class Patient(
//    var id : String,
//    var fullUrl: String,
//    var identifier: String,
//    var name: String,
//    var gender: String,
//    var birthDate: String,
//    var address: String,
//)
//
//data class ServiceRequest(
//    var id : String,
//    var fullUrl: String,
//    var status: String,
//    var intent: String,
//    var code: String,
//    var authoredOn: Timestamp,
//    var subjectReference: String,
//    var requesterReference: String,
//    var reasonCodeText: Text,
//    var locationReference: String,
//    var locationReferenceDisplay: String,
//    var noteExtensionValueCodeableConceptText: String,
//)