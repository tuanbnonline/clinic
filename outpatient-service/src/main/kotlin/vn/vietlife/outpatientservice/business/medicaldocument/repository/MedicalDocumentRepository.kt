package vn.vietlife.outpatientservice.business.medicaldocument.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.outpatient.MedicalDocumentStatus
import vn.vietlife.outpatientservice.business.medicaldocument.entity.MedicalDocument
import vn.vietlife.outpatientservice.business.medicaldocument.payload.projection.MedicalDocumentGeneralProjection
import vn.vietlife.outpatientservice.business.medicaldocument.payload.response.MedicalDocumentSearchResponse
import java.util.*

interface MedicalDocumentRepository : JpaRepository<MedicalDocument, UUID> {
    fun findBySiteIdAndRegisterIdAndPatientId(siteId: UUID, registerId: UUID, patientId: UUID): MedicalDocument?

    @Query(
        """
        SELECT new vn.vietlife.outpatientservice.business.medicaldocument.payload.response.MedicalDocumentSearchResponse(md)
        FROM MedicalDocument md
        WHERE md.siteId = :siteId
            AND md.registerCode ilike unaccent(:registerCode) 
            AND md.pid ilike unaccent(:pid) 
            AND unaccent(md.patientName) ilike unaccent(:patientName)
            AND (CAST(:status AS string) IS NULL OR md.status = :status)
    """
    )
    fun search(
        registerCode: String,
        pid: String,
        patientName: String,
        status: MedicalDocumentStatus?,
        siteId: UUID,
        pageable: Pageable
    ): Page<MedicalDocumentSearchResponse>

    @Query(
        """
        SELECT 
               register.code                               AS registerCode,
               patient.code                                AS pid,
               exam.doctor_id                              AS primaryExamDoctor,
               primaryDoctor.full_name                     AS primaryExamDoctorName,
               conclude.outpatient_from_date               AS startDate,
               conclude.outpatient_to_date                 AS endDate,
               service.speciality                          AS specialtyId,
               speciality.name                             AS specialtyName,
               patient.full_name                           AS patientName,
               patient.gender                              AS genderId,
               gender.name                                 AS genderName,
               patient.date_of_birth                       AS dateOfBirth,
               register.age                                AS age,
               patient.career_id                           AS careerId,
               career.name                                 AS careerName,
               patient.ethnic_id                           AS ethnicId,
               ethnic.name                                 AS ethnicName,
               patient.national_id                         AS nationalId,
               national.name                               AS nationalName,
               register.address_id                         AS addressId,
               address.full_name                           AS addressName,
               register.address_detail                     AS addressDetail,
               register.full_address                       AS fullAddress,
               patient.work_place_address                  AS workPlaceAddress,
               register.request_type                       AS requestTypeId,
               requestType.name                            AS requestTypeName,
               NULL                                        AS healthInsuranceExpiryDate,
               NULL                                        AS healthInsuranceNumber,
               register.relative_id                        AS patientRelativeId,
               patientRelative.full_name                   AS patientRelativeName,
               patientRelative.full_address                AS patientRelativeAddress,
               patientRelative.phone_number                AS patientRelativePhone,
               register.diagnosis                          AS registerDiagnosis,
               register.resource_visit                     AS registerResourceId,
               registerResource.name                       AS registerResourceName,
               register.reason                             AS registerReasonId,
               registerReason.name                         AS registerReasonName,
        
               overview.pathological_process               AS pathologicalProcess,
               overview.past_medical_history               AS pastMedicalHistory,
               overview.present_illness_history            AS presentIllnessHistory,
        
               overview.comp_physical_exam                 AS compPhysical,
               overview.systemic_examination               AS systemicExamination,
               NULL                                        AS paraclinicalSummary,
               overview.preliminary_diagnosis              AS preliminaryDiagnosis,
               NULL                                        AS processed,
               conclude.definitive_diagnosis               AS definitiveDiagnosis,
               conclude.outpatient_from_date               AS outpatientFromDate,
               conclude.outpatient_to_date                 AS outpatientToDate,
               to_jsonb(vital) - 'last_updated_at' - 'last_updated_by' - 'created_at' - 'created_by' - 'reg_num' - 'is_active' -
               'is_deleted' - 'patient_id' - 'register_id' AS vitalSign
        FROM hms.patient patient
                 JOIN hms.register register
                      ON patient.id = register.patient_id AND register.is_deleted = FALSE AND register.is_active = TRUE
                 LEFT JOIN LATERAL (SELECT *
                                    FROM hms.vital_sign vital
                                    WHERE register.id = vital.register_id
                                      AND vital.is_deleted = FALSE
                                      AND vital.is_active = TRUE
                                    ORDER BY vital.version DESC
                                    LIMIT 1) vital ON TRUE
                 JOIN hms.exam exam
                      ON register.id = exam.register_id AND exam.exam_doc_type = CAST(:examDocType AS hms.examination_doc_type) AND
                         exam.is_deleted = FALSE AND
                         exam.is_active = TRUE
                 LEFT JOIN hms.patient_relatives patientRelative
                           ON patient.id = patientRelative.patient_id AND register.relative_id = patientRelative.id AND
                              patientRelative.is_deleted = FALSE AND
                              patientRelative.is_active = TRUE
                 LEFT JOIN hms.exam_conclusion conclude ON exam.id = conclude.exam_id
                 LEFT JOIN hms.exam_overview overview ON exam.id = overview.exam_id
        
                 LEFT JOIN system.sys_service service
                           ON exam.service_id = service.id AND service.is_deleted = FALSE AND service.is_active = TRUE
                 LEFT JOIN system.sys_category speciality
                           ON service.speciality = speciality.id AND speciality.is_deleted = FALSE AND
                              speciality.is_active = TRUE
                              
                 LEFT JOIN system.sys_employee primaryDoctor
                           ON exam.doctor_id = primaryDoctor.id AND primaryDoctor.is_deleted = FALSE AND primaryDoctor.is_active = TRUE 
        
                 LEFT JOIN system.sys_category gender
                           ON patient.gender = gender.id AND gender.is_deleted = FALSE AND gender.is_active = TRUE
                 LEFT JOIN system.sys_category career
                           ON patient.career_id = career.id AND career.is_deleted = FALSE AND career.is_active = TRUE
                 LEFT JOIN system.sys_category ethnic
                           ON patient.ethnic_id = ethnic.id AND ethnic.is_deleted = FALSE AND ethnic.is_active = TRUE
                 LEFT JOIN system.sys_category national
                           ON patient.national_id = national.id AND national.is_deleted = FALSE AND national.is_active = TRUE
                 LEFT JOIN system.sys_administrative_division address
                           ON register.address_id = address.id AND address.is_deleted = FALSE AND address.is_active = TRUE
                 LEFT JOIN system.sys_administrative_division requestType
                           ON register.request_type = requestType.id AND requestType.is_deleted = FALSE AND
                              requestType.is_active = TRUE
                 LEFT JOIN system.sys_category registerType
                           ON register.request_type = registerType.id AND registerType.is_deleted = FALSE AND
                              registerType.is_active = TRUE
                 LEFT JOIN system.sys_category registerReason
                           ON register.reason = registerReason.id AND registerReason.is_deleted = FALSE AND
                              registerReason.is_active = TRUE
                 LEFT JOIN system.sys_category registerResource
                           ON register.resource_visit = registerResource.id AND registerResource.is_deleted = FALSE AND
                              registerResource.is_active = TRUE
        
        WHERE register.id = :registerId
          AND patient.id = :patientId
          AND patient.is_deleted = FALSE
          AND patient.is_active = TRUE        
    """, nativeQuery = true
    )
    fun generalInformation(registerId: UUID, patientId: UUID, examDocType: String): MedicalDocumentGeneralProjection
}