package vn.vietlife.outpatientservice.business.medicaldocument.entity

import com.fasterxml.jackson.databind.JsonNode
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.annotations.Type
import org.hibernate.type.SqlTypes
import vn.vietlife.core.config.enum.MedicalDocumentStatusEnumType
import vn.vietlife.core.config.enum.MedicalDocumentTypeEnumType
import vn.vietlife.core.config.enum.TreatmentPlanEnumType
import vn.vietlife.core.constant.outpatient.MedicalDocumentStatus
import vn.vietlife.core.constant.outpatient.MedicalDocumentType
import vn.vietlife.core.constant.outpatient.TreatmentPlan
import vn.vietlife.utils.abac.ResourceDef
import java.time.LocalDate
import java.util.*

@Entity
@ResourceDef(code = "MEDICAL_DOCUMENT", name = "Bệnh án ngoại trú")
@Table(schema = "hms", name = "medical_document")
data class MedicalDocument(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID?,
    var siteId: UUID? = null,
    var registerId: UUID? = null,
    var registerCode: String? = null,
    var patientId: UUID? = null,
    var pid: String? = null,
    var primaryExamDoctor: UUID? = null, //bác sĩ phiếu khám chính
    var primaryExamDoctorName: String? = null,
    var startDate: LocalDate? = null, //thời gian bắt đầu
    var treatingDoctor: UUID? = null, //bác sĩ điều trị
    var treatingDoctorName: String? = null,
    var endDate: LocalDate? = null, //thời gian bắt đầu

    @Type(MedicalDocumentTypeEnumType::class)
    @Column(columnDefinition = "hms.medical_document_type")
    var type: MedicalDocumentType? = MedicalDocumentType.OUTPATIENT,

    @Type(MedicalDocumentStatusEnumType::class)
    @Column(columnDefinition = "hms.medical_document_status")
    var status: MedicalDocumentStatus? = MedicalDocumentStatus.IN_PROGRESS,

    //I. Thông tin hành chính
    var specialtyId: UUID? = null, //chuyên khoa
    var specialtyName: String? = null,
    var patientName: String? = null,
    var genderId: UUID? = null,
    var genderName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var age: Int? = null,
    var careerId: UUID? = null, //nghề nghiệp
    var careerName: String? = null,
    var ethnicId: UUID? = null, //dân tộc
    var ethnicName: String? = null,
    var nationalId: UUID? = null, //quốc tịch
    var nationalName: String? = null,
    var addressId: UUID? = null, //địa chỉ hành chính
    var addressName: String? = null,
    var addressDetail: String? = null, //số nhà, tên đường
    var fullAddress: String? = null, //địa chỉ đầy đủ
    var workPlaceAddress: String? = null, //địa chỉ làm việc
    var requestTypeId: UUID? = null, //đối tượng
    var requestTypeName: String? = null,
    var healthInsuranceExpiryDate: LocalDate? = null, //thời hạn BHYT
    var healthInsuranceNumber: String? = null, //số BHYT
    var patientRelativeId: UUID? = null, //Thân nhân
    var patientRelativeName: String? = null,
    var patientRelativeAddress: String? = null,
    var patientRelativePhone: String? = null,
    var registerDiagnosis: String? = null, //chẩn đoán từ tiếp nhận
    var registerResourceId: UUID? = null, //nguồn
    var registerResourceName: String? = null,

    //II. Lý do vào viện
    var registerReasonId: UUID? = null,
    var registerReasonName: String? = null,

    //III. Hỏi bệnh
    @Column(length = 1024)
    var pathologicalProcess: String? = null, //quá trình bệnh lý
    @Column(length = 1024)
    var pastMedicalHistory: String? = null, //tiền sử
    @Column(length = 1024)
    var presentIllnessHistory: String? = null, //bệnh sử

    //IV. Khám bệnh
    @Column(length = 1024)
    var compPhysical: String? = null, //khám toàn thân
    @Column(length = 1024)
    var systemicExamination: String? = null, //khám cơ quan
    @Column(length = 1024)
    var paraclinicalSummary: String? = null, //tóm tắt kết quả CLS
    @Column(length = 1024)
    var preliminaryDiagnosis: String? = null, //chẩn đoán ban đầu
    @Column(length = 1024)
    var processed: String? = null, //đã xử lý
    @Column(length = 1024)
    var definitiveDiagnosis: String? = null, //chẩn đoán xác định
    var outpatientFromDate: LocalDate? = null, //điều trị ngoại trú từ ngày
    var outpatientToDate: LocalDate? = null, //điều trị ngoại trú đến ngày

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var vitalSign: JsonNode? = null, //sinh hiệu

    @Column(length = 1024)
    var summaryPathologicalProcess: String? = null, //tổng kết quá trình bệnh lý
    @Column(length = 1024)
    var summaryClinicalCourse: String? = null, //tổng kết diễn biến lâm sàng
    @Column(length = 1024)
    var summaryParaclinicalResult: String? = null, //tổng kết KQ CLS
    @Column(length = 1024)
    var summaryPrimaryDiagnosis: String? = null, //tổng kết chẩn đoán ra viện: bệnh chính
    @Column(length = 1024)
    var summarySecondaryDiagnosis: String? = null, //tổng kết chẩn đoán ra viện: bệnh kèm theo
    @Column(length = 1024)
    var summaryTreatmentMethods: String? = null, //tổng kết phương pháp điều trị
    @Column(length = 1024)
    var summaryPatientCondition: String? = null, //tổng kết tình trạng người bệnh
    @Type(TreatmentPlanEnumType::class)
    @Column(columnDefinition = "hms.treatment_plan")
    var summaryTreatmentPlan: TreatmentPlan? = null, //tổng kết hướng điều trị
    var summaryTreatmentPlanName: String? = null,
    @Column(length = 1024)
    var summaryNursingCare: String? = null, //tổng kết chế độ chăm sóc

    var xrayCount: Int? = 0, //số tờ X quang
    var ctScannerCount: Int? = 0, //số tờ CT scanner
    var ultrasoundCount: Int? = 0, //số tờ siêu âm
    var testCount: Int? = 0, //số tờ xét nghịiệm
    var otherCount: Int? = 0, //số tờ khác
    var totalCount: Int? = 0, //tổng số tờ

    var senderEmployeeId: UUID? = null,     // người giao
    var senderEmployeeName: String? = null,
    var receiverEmployeeId: UUID? = null,   // người nhận
    var receiverEmployeeName: String? = null,
) {

}