package vn.vietlife.reportservice.form.payload

class ExaminationResult {
}

data class ExaminationResultDto(

    val patientCode: String?,
    val patientFullName: String?,
    val patientGender: String?,

    val registerCode: String?,
    val registerAge: Int?,
    val registerFullAddress: String?,

    val examService: String?,
    val examDoctor: String?,

    val sysServiceName: String?,

    val examIcdCode: String?,
    val examIcdContent: String?,

    val examConclusionTreatmentConsultation: String?,
    val examConclusionTreatmentConclusion: String?,
    val examConclusionTreatmentPlan: String?,
    val examConclusionAppointmentDate: String?,

    val prescriptions: List<ExamPrescriptionDetailDto>?
)

data class ExamPrescriptionDetailDto(
    val examPresDetailItemId: String?,
    val examPresDetailUnitUse: String?,
    val examPresDetailTotalQty: Int?,
    val examPresDetailGuideUseText: String?
)
