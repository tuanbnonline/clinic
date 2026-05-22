package vn.vietlife.outpatientservice.business.medicaldocument.payload.projection

import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import vn.vietlife.outpatientservice.business.medicaldocument.entity.MedicalDocument
import vn.vietlife.utils.string.StringFormat
import java.time.LocalDate
import java.util.*

interface MedicalDocumentGeneralProjection {
    var registerCode: String
    var pid: String
    var primaryExamDoctor: UUID? //bác sĩ phiếu khám chính
    var primaryExamDoctorName: String?
    var startDate: LocalDate? //thời gian bắt đầu
    var treatingDoctor: UUID? //bác sĩ điều trị
    var treatingDoctorName: String?
    var endDate: LocalDate? //thời gian bắt đầu
    var specialtyId: UUID? //chuyên khoa
    var specialtyName: String? //chuyên khoa
    var patientName: String?
    var genderId: UUID?
    var genderName: String?
    var dateOfBirth: LocalDate?
    var age: Int?
    var careerId: UUID? //nghề nghiệp
    var careerName: String?
    var ethnicId: UUID? //dân tộc
    var ethnicName: String?
    var nationalId: UUID? //quốc tịch
    var nationalName: String?
    var addressId: UUID? //địa chỉ hành chính
    var addressName: String?
    var addressDetail: String? //số nhà, tên đường
    var fullAddress: String? //địa chỉ đầy đủ
    var workPlaceAddress: String? //địa chỉ làm việc
    var requestTypeId: UUID? //đối tượng
    var requestTypeName: String?
    var healthInsuranceExpiryDate: LocalDate? //thời hạn BHYT
    var healthInsuranceNumber: String? //số BHYT
    var patientRelativeId: UUID? //Thân nhân
    var patientRelativeName: String?
    var patientRelativeAddress: String?
    var patientRelativePhone: String?
    var registerDiagnosis: String? //chẩn đoán từ tiếp nhận
    var registerResourceId: UUID? //nguồn
    var registerResourceName: String?
    var registerReasonId: UUID?
    var registerReasonName: String?
    var pathologicalProcess: String? //quá trình bệnh lý
    var pastMedicalHistory: String? //tiền sử
    var presentIllnessHistory: String? //bệnh sử
    var compPhysical: String? //khám toàn thân
    var systemicExamination: String? //khám cơ quan
    var paraclinicalSummary: String? //tóm tắt kết quả CLS
    var preliminaryDiagnosis: String? //chẩn đoán ban đầu
    var processed: String? //đã xử lý
    var definitiveDiagnosis: String? //chẩn đoán xác định
    var outpatientFromDate: LocalDate? //điều trị ngoại trú từ ngày
    var outpatientToDate: LocalDate? //điều trị ngoại trú đến ngày
    var xrayCount: Int? //số tờ X quang
    var ctScannerCount: Int? //số tờ CT scanner
    var ultrasoundCount: Int? //số tờ siêu âm
    var testCount: Int? //số tờ xét nghịiệm
    var otherCount: Int? //số tờ khác
    var totalCount: Int? //tổng số tờ
    var senderEmployeeId: UUID? // người giao
    var senderEmployeeName: String?
    var receiverEmployeeId: UUID? // người nhận
    var receiverEmployeeName: String
    var vitalSign: String? //sinh hiệu
}

fun MedicalDocumentGeneralProjection.toMedicalDocument(
    siteId: UUID,
    registerId: UUID,
    patientId: UUID,
): MedicalDocument {

    val localMapper = jacksonObjectMapper().apply {
        propertyNamingStrategy = PropertyNamingStrategies.SNAKE_CASE
    }
    return MedicalDocument(
        id = null,
        siteId = siteId,
        registerId = registerId,
        registerCode = registerCode,
        patientId = patientId,
        pid = pid,
        primaryExamDoctor = this.primaryExamDoctor,
        primaryExamDoctorName = this.primaryExamDoctorName,
        startDate = this.startDate,
        treatingDoctor = this.treatingDoctor,
        treatingDoctorName = this.treatingDoctorName,
        endDate = this.endDate,
        specialtyId = this.specialtyId,
        specialtyName = this.specialtyName,
        patientName = this.patientName,
        genderId = this.genderId,
        genderName = this.genderName,
        dateOfBirth = this.dateOfBirth,
        age = this.age,
        careerId = this.careerId,
        careerName = this.careerName,
        ethnicId = this.ethnicId,
        ethnicName = this.ethnicName,
        nationalId = this.nationalId,
        nationalName = this.nationalName,
        addressId = this.addressId,
        addressName = this.addressName,
        addressDetail = this.addressDetail,
        fullAddress = this.fullAddress,
        workPlaceAddress = this.workPlaceAddress,
        requestTypeId = this.requestTypeId,
        requestTypeName = this.requestTypeName,
        healthInsuranceExpiryDate = this.healthInsuranceExpiryDate,
        healthInsuranceNumber = this.healthInsuranceNumber,
        patientRelativeId = this.patientRelativeId,
        patientRelativeName = this.patientRelativeName,
        patientRelativeAddress = this.patientRelativeAddress,
        patientRelativePhone = this.patientRelativePhone,
        registerDiagnosis = this.registerDiagnosis,
        registerResourceId = this.registerResourceId,
        registerResourceName = this.registerResourceName,
        registerReasonId = this.registerReasonId,
        registerReasonName = this.registerReasonName,
        pathologicalProcess = this.pathologicalProcess,
        pastMedicalHistory = this.pastMedicalHistory,
        presentIllnessHistory = this.presentIllnessHistory,
        compPhysical = this.compPhysical,
        systemicExamination = this.systemicExamination,
        paraclinicalSummary = this.paraclinicalSummary,
        preliminaryDiagnosis = this.preliminaryDiagnosis,
        processed = this.processed,
        definitiveDiagnosis = this.definitiveDiagnosis,
        outpatientFromDate = this.outpatientFromDate,
        outpatientToDate = this.outpatientToDate,
        xrayCount = this.xrayCount,
        ctScannerCount = this.ctScannerCount,
        ultrasoundCount = this.ultrasoundCount,
        testCount = this.testCount,
        otherCount = this.otherCount,
        totalCount = this.totalCount,
        vitalSign = StringFormat.snakeToCamel(this.vitalSign ?: "")
            .run { localMapper.readTree(this) }
    )
}