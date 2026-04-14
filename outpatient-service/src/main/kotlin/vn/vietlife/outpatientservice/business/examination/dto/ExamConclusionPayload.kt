package vn.vietlife.outpatientservice.business.examination.dto

import vn.vietlife.core.constant.outpatient.TreatmentPlan
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamConclusionRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionRequest
import vn.vietlife.outpatientservice.business.examination.dto.response.ConclusionPrescriptionResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamConclusionResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamIcdResponse
import vn.vietlife.outpatientservice.business.examination.entity.ExamConclusionEntity
import java.time.LocalDate
import java.util.*

open class ExamConclusionPayload(
    var id: UUID? = null,
    var definitiveDiagnosis: String? = null,
    var treatmentConsultation: String? = null,
    var treatmentConclusion: String? = null,
    var appointment: Boolean? = null,
    var appointmentDate: LocalDate? = null,
    var treatmentPlan: TreatmentPlan? = null,
    var inpDept: UUID? = null,
    var hospitalId: UUID? = null,
    var transferSiteId: UUID? = null,
    var facilityId: UUID? = null,
    var collaboratingDoctorId: UUID? = null,
    var surgery: Boolean? = false,
    var surgeryServiceId: UUID? = null,
    var surgeryDate: LocalDate? = null,
    var surgeryFacilityId: UUID? = null,
    var outpatientFromDate: LocalDate? = null,
    var outpatientToDate: LocalDate? = null,
    var note: String? = null,
    var icds: List<ExamIcdResponse>? = ArrayList(),
) {
    constructor(examConclusion: ExamConclusionEntity, icds: List<ExamIcdResponse>?) : this(
        id = examConclusion.id,
        definitiveDiagnosis = examConclusion.definitiveDiagnosis,
        treatmentConsultation = examConclusion.treatmentConsultation,
        treatmentConclusion = examConclusion.treatmentConclusion,
        appointment = examConclusion.appointment,
        appointmentDate = examConclusion.appointmentDate,
        treatmentPlan = examConclusion.treatmentPlan,
        inpDept = examConclusion.inpDept,
        hospitalId = examConclusion.hospitalId,
        transferSiteId = examConclusion.transferSiteId,
        facilityId = examConclusion.facilityId,
        collaboratingDoctorId = examConclusion.collaboratingDoctorId,
        surgery = examConclusion.surgery,
        surgeryServiceId = examConclusion.surgeryServiceId,
        surgeryDate = examConclusion.surgeryDate,
        surgeryFacilityId = examConclusion.surgeryFacilityId,
        outpatientFromDate = examConclusion.outpatientFromDate,
        outpatientToDate = examConclusion.outpatientToDate,
        note = examConclusion.note,
        icds
    )
}

fun ExamConclusionPayload.toResponse(
    prescription: ConclusionPrescriptionResponse? = null
): ExamConclusionResponse {
    val response = ExamConclusionResponse(prescription)
    response.id = this.id
    response.definitiveDiagnosis = this.definitiveDiagnosis
    response.treatmentConsultation = this.treatmentConsultation
    response.treatmentConclusion = this.treatmentConclusion
    response.appointment = this.appointment
    response.appointmentDate = this.appointmentDate
    response.treatmentPlan = this.treatmentPlan
    response.inpDept = this.inpDept
    response.hospitalId = this.hospitalId
    response.transferSiteId = this.transferSiteId
    response.facilityId = this.facilityId
    response.collaboratingDoctorId = this.collaboratingDoctorId
    response.icds = this.icds
    response.note = this.note
    response.surgery = this.surgery
    response.surgeryServiceId = this.surgeryServiceId
    response.surgeryDate = this.surgeryDate
    response.surgeryFacilityId = this.surgeryFacilityId
    response.outpatientFromDate = this.outpatientFromDate
    response.outpatientToDate = this.outpatientToDate
    return response
}

fun ExamConclusionPayload.toRequest(
    prescription: ExamPrescriptionRequest? = null
): ExamConclusionRequest {
    val request = ExamConclusionRequest(prescription)
    request.id = this.id
    request.definitiveDiagnosis = this.definitiveDiagnosis
    request.treatmentConsultation = this.treatmentConsultation
    request.treatmentConclusion = this.treatmentConclusion
    request.appointment = this.appointment
    request.appointmentDate = this.appointmentDate
    request.treatmentPlan = this.treatmentPlan
    request.inpDept = this.inpDept
    request.hospitalId = this.hospitalId
    request.transferSiteId = this.transferSiteId
    request.facilityId = this.facilityId
    request.collaboratingDoctorId = this.collaboratingDoctorId
    request.icds = this.icds
    request.note = this.note
    request.surgery = this.surgery
    request.surgeryServiceId = this.surgeryServiceId
    request.surgeryDate = this.surgeryDate
    request.surgeryFacilityId = this.surgeryFacilityId
    request.outpatientFromDate = this.outpatientFromDate
    request.outpatientToDate = this.outpatientToDate
    return request
}