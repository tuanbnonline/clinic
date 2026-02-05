package vn.vietlife.paraclinicalservice.business.dto

import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.paraclinicalservice.business.dto.request.ClsMaterialUsedRequest
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class ServiceResultRequest {
    var serviceGroupId: UUID? = null
    var registerServiceId: UUID? = null
    var registerOrderId: UUID? = null
    var registerOrderNumber: String? = null
    var machineId: UUID? = null

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    var testDatetime: LocalDateTime? = null
    var description: String? = null
    var summaryResult: String? = null
    var reportTemplateId: UUID? = null
    var reportedBy: UUID? = null
    var signedBy: UUID? = null
    var deptService: UUID? = null
    var isFilmPrint: Boolean? = false
    var storageExternal: Boolean? = false
    var imageCount: Int? = null
    var instructions: String? = null
    var attachFiles: MutableList<MultipartFile>? = null
    var registerServiceStatus: RegisterServiceStatus? = null

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    var signedAt: LocalDateTime? = null
    var lstIdAttachDelete: MutableList<UUID>? = null
    var flagCheckSaveTemporary: Boolean? = false
    var action: String? = null

    //Nhóm bên dưới đang chờ PACS
    var accessionNo: Long? = null //Mã phiếu PACS/HIS (HL7 accession)
    var pacsStudyUid: String? = null
    var pacsSeriesInfo: Any? = null

    var materialUsedPrescription: ClsMaterialUsedRequest? = null
}

class ServiceResultResponse {
    var serviceResultId: UUID? = null
    var resultHeaderId: UUID? = null
    var registerCode: String? = null
    var registerOrderNumber: String? = null
    var patientName: String? = null
    var dateOfBirth: LocalDate? = null
    var userOrder: UUID? = null
    var orderAt: LocalDateTime? = null
    var reportedBy: UUID? = null
    var signedAt: Long? = null
    var signedBy: UUID? = null
    var serviceId: UUID? = null
    var serviceCode: String? = null
    var serviceName: String? = null
    var serviceGroupId: UUID? = null
    var serviceGroupCode: String? = null
    var serviceGroupName: String? = null
    var serviceGroupTypeCode: String? = null
    var machineId: UUID? = null
    var imageCount: Int? = null  //Nếu Có PACS thì truyền lên
    var conclusion: String? = null
    var reportText: String? = null
    var reportTemplateId: UUID? = null
    var studyDatetime: LocalDateTime? = null
    var isFilmPrint: Boolean? = false
    var storageExternal: Boolean? = false
    var machineGroupCode: String? = null

    var fileUrls: List<String>? = listOf()//Sau khi đã upload file. Nếu chưa lưu file thì rỗng

    //Nhóm bên dưới đang chờ PACS
    var accessionNo: Long? = null  //Mã phiếu PACS/HIS (HL7 accession)
    var pacsStudyUid: String? = null
    var pacsSeriesInfo: Any? = null   //lưu trong DB là JSON  - Thông tin ảnh PACS (link, UID, số lượng ảnh…)

}

data class ServiceResultRes(
    var resultId: UUID? = null,
    var resultStatus: RegisterServiceStatus? = null
) {}