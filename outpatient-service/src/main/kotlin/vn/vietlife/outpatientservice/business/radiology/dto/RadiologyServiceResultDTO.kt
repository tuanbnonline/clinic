package vn.vietlife.outpatientservice.business.radiology.dto

import org.springframework.web.multipart.MultipartFile
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class RadiologyServiceResultRequest {
    var studyDatetime: LocalDateTime? = null
    var imageCount: Int? = null
    var conclusion: String? = null
    var reportText: String? = null
    var reportTemplateId: UUID? = null
    var reportedBy: UUID? = null
    var signedBy: UUID? = null
    var machineId: UUID? = null
    var isFilmPrint: Boolean? = false
    var storageExternal: Boolean? = false

    //Nhóm bên dưới đang chờ PACS
    var accessionNo: Long? = null //Mã phiếu PACS/HIS (HL7 accession)
    var pacsStudyUid: String? = null
    var pacsSeriesInfo: Any? = null
}

class RadiologyServiceResultResponse {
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

