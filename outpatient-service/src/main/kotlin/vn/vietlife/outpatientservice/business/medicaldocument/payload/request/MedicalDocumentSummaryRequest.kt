package vn.vietlife.outpatientservice.business.medicaldocument.payload.request

import java.util.*

class MedicalDocumentSummaryRequest(
    val summaryPathologicalProcess: String? = null, //tổng kết quá trình bệnh lý
    val summaryClinicalCourse: String? = null, //tổng kết diễn biến lâm sàng
    val summaryParaclinicalResult: String? = null, //tổng kết KQ CLS
    val summaryPrimaryDiagnosis: String? = null, //tổng kết chẩn đoán ra viện: bệnh chính
    val summarySecondaryDiagnosis: String? = null, //tổng kết chẩn đoán ra viện: bệnh kèm theo
    val summaryTreatmentMethods: String? = null, //tổng kết phương pháp điều trị
    val summaryPatientCondition: String? = null, //tổng kết tình trạng người bệnh
    val summaryTreatmentPlanId: UUID? = null, //tổng kết hướng điều trị
    val summaryTreatmentPlanName: String? = null,
    val summaryNursingCare: String? = null, //tổng kết chế độ chăm sóc
) {
}