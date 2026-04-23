package vn.vietlife.reportservice.form.payload.projection.medicaldocument

import java.time.LocalDate
import java.util.*

interface MedicalDocumentReportProjection {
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
    var age: String?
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
    var vitalSign: String? //sinh hiệu
}