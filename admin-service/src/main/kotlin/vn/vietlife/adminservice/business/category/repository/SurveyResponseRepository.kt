package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyResponseRequest
import vn.vietlife.adminservice.business.category.dto.response.SurveyResponseProjection
import vn.vietlife.adminservice.business.category.dto.response.SurveyResponseResponse
import vn.vietlife.adminservice.business.category.entity.SurveyResponse
import java.util.*

interface SurveyResponseRepository : JpaRepository<SurveyResponse, UUID> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.SurveyResponseResponse(sr, s.name, '')
        FROM SurveyResponse sr
            LEFT JOIN Survey s ON s.id = sr.surveyId
        WHERE (COALESCE(:#{#search.keyword}, NULL) IS NULL OR CAST(FUNCTION('unaccent', s.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%')))
        AND (COALESCE(:#{#search.surveyName}, NULL) IS NULL OR CAST(FUNCTION('unaccent', s.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.surveyName}, '%')))
        AND (COALESCE(:#{#search.customerName}, NULL) IS NULL OR CAST(FUNCTION('unaccent', sr.customerName) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.customerName}, '%')))
        AND (COALESCE(:#{#search.phoneNumber}, NULL) IS NULL OR CAST(FUNCTION('unaccent', sr.phoneNumber) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.phoneNumber}, '%')))
    """
    )
    fun search(search: SearchSurveyResponseRequest, pageable: Pageable): Page<SurveyResponseResponse>


    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.SurveyResponseResponse(sr,s.name, '')
        FROM SurveyResponse sr
            LEFT JOIN Survey s ON s.id = sr.surveyId
        WHERE sr.id = :id AND sr.isActive = :isActive AND sr.isDeleted = :isDeleted
    """
    )
    fun findByIdAndIsActiveAndIsDeleted(
        @Param("id") id: UUID,
        @Param("isActive") isActive: Boolean = true,
        @Param("isDeleted") isDeleted: Boolean = false,
    ): Optional<SurveyResponseResponse>

    @Query(
        """
        SELECT 
            sr.id AS id,
            sr.code AS code,
            sr.name AS name,
            sr.description AS description,
            sr.order_num AS orderNum,
            sr.survey_id AS surveyId,
            s.name AS surveyName,
            sr.patient_id AS patientId,
            p.full_name AS patientName,
            sr.register_id AS registerId,
            sr.exam_id AS examId,
            sr.is_confirmed AS isConfirmed,
            sr.customer_name AS customerName,
            sr.phone_number AS phoneNumber,
            sr.submitted_at AS submittedAt
        FROM system.sys_survey_response sr
            LEFT JOIN system.sys_survey s ON s.id = sr.survey_id
            LEFT JOIN hms.patient p ON p.id = sr.patient_id
        WHERE sr.patient_id = :patientId
    """, nativeQuery = true
    )
    fun findByPatientId(patientId: UUID): List<SurveyResponseProjection>

    @Query(
        """
        SELECT 
            sr.id AS id,
            sr.code AS code,
            sr.name AS name,
            sr.description AS description,
            sr.order_num AS orderNum,
            sr.survey_id AS surveyId,
            s.name AS surveyName,
            sr.patient_id AS patientId,
            p.full_name AS patientName,
            sr.register_id AS registerId,
            sr.exam_id AS examId,
            sr.is_confirmed AS isConfirmed,
            sr.customer_name AS customerName,
            sr.phone_number AS phoneNumber,
            sr.submitted_at AS submittedAt
        FROM system.sys_survey_response sr
            LEFT JOIN system.sys_survey s ON s.id = sr.survey_id
            LEFT JOIN hms.patient p ON p.id = sr.patient_id
        WHERE sr.is_confirmed = false AND sr.patient_id IS NULL
    """, nativeQuery = true
    )
    fun findByUnconfirmed(): List<SurveyResponseProjection>

    @Query(
        """
        SELECT 
            sr.id AS id,
            sr.code AS code,
            sr.name AS name,
            sr.description AS description,
            sr.order_num AS orderNum,
            sr.survey_id AS surveyId,
            s.name AS surveyName,
            sr.patient_id AS patientId,
            p.full_name AS patientName,
            sr.register_id AS registerId,
            sr.exam_id AS examId,
            sr.is_confirmed AS isConfirmed,
            sr.customer_name AS customerName,
            sr.phone_number AS phoneNumber,
            sr.submitted_at AS submittedAt
        FROM system.sys_survey_response sr
            LEFT JOIN system.sys_survey s ON s.id = sr.survey_id
            LEFT JOIN hms.patient p ON p.id = sr.patient_id
        WHERE sr.register_id = :registerId AND sr.exam_id = :examId AND sr.patient_id = :patientId 
    """, nativeQuery = true
    )
    fun findByRegisterExamPatientId(registerId: UUID, examId: UUID, patientId: UUID): SurveyResponseProjection?

    fun findByRegisterIdAndExamIdAndPatientId(registerId: UUID, examId: UUID, patientId: UUID): SurveyResponse?
}