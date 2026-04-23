package vn.vietlife.outpatientservice.business.medicaldocument.payload.request

import vn.vietlife.core.constant.outpatient.TreatmentPlan
import vn.vietlife.outpatientservice.business.medicaldocument.entity.MedicalDocument
import java.time.LocalDate
import java.util.*

class MedicalDocumentSummaryPayload(
    val treatingDoctor: UUID? = null,
    val treatingDoctorName: String? = null,
    val summaryPathologicalProcess: String? = null, //tổng kết quá trình bệnh lý
    val summaryClinicalCourse: String? = null, //tổng kết diễn biến lâm sàng
    val summaryParaclinicalResult: String? = null, //tổng kết KQ CLS
    val summaryPrimaryDiagnosis: String? = null, //tổng kết chẩn đoán ra viện: bệnh chính
    val summarySecondaryDiagnosis: String? = null, //tổng kết chẩn đoán ra viện: bệnh kèm theo
    val summaryTreatmentMethods: String? = null, //tổng kết phương pháp điều trị
    val summaryPatientCondition: String? = null, //tổng kết tình trạng người bệnh
    val summaryTreatmentPlan: TreatmentPlan? = null, //tổng kết hướng điều trị
    val summaryTreatmentPlanName: String? = null,
    val summaryNursingCare: String? = null, //tổng kết chế độ chăm sóc
    val outpatientToDate: LocalDate? = null,
) {
    constructor(medicalDocument: MedicalDocument) : this(
        treatingDoctor = medicalDocument.treatingDoctor,
        treatingDoctorName = medicalDocument.treatingDoctorName,
        summaryPathologicalProcess = medicalDocument.summaryPathologicalProcess,
        summaryClinicalCourse = medicalDocument.summaryClinicalCourse,
        summaryParaclinicalResult = medicalDocument.summaryParaclinicalResult,
        summaryPrimaryDiagnosis = medicalDocument.summaryPrimaryDiagnosis,
        summarySecondaryDiagnosis = medicalDocument.summarySecondaryDiagnosis,
        summaryTreatmentMethods = medicalDocument.summaryTreatmentMethods,
        summaryPatientCondition = medicalDocument.summaryPatientCondition,
        summaryTreatmentPlan = medicalDocument.summaryTreatmentPlan,
        summaryTreatmentPlanName = medicalDocument.summaryTreatmentPlanName,
        summaryNursingCare = medicalDocument.summaryNursingCare,
        outpatientToDate = medicalDocument.outpatientToDate,
    )
}