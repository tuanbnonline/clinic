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
        select new vn.vietlife.adminservice.business.category.dto.response.SurveyResponseResponse(sr, s.name, '')
        from SurveyResponse sr
            left join Survey s on s.id = sr.surveyId
        where (coalesce(:#{#search.keyword},null) is null or lower(s.name) like concat('%',lower(:#{#search.keyword}),'%') )
        and (coalesce(:#{#search.surveyName},null) is null or lower(s.name) like concat('%',lower(:#{#search.surveyName}),'%') )
        and (coalesce(:#{#search.customerName},null) is null or lower(sr.customerName) like concat('%',lower(:#{#search.customerName}),'%') )
        and (coalesce(:#{#search.phoneNumber},null) is null or lower(sr.phoneNumber) like concat('%',lower(:#{#search.phoneNumber}),'%') )
    """
    )
    fun search(search: SearchSurveyResponseRequest, pageable: Pageable): Page<SurveyResponseResponse>


    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.SurveyResponseResponse(sr,s.name, '')
        from SurveyResponse sr
            left join Survey s on s.id = sr.surveyId
        where sr.id = :id and sr.isActive = :isActive and sr.isDeleted = :isDeleted
    """
    )
    fun findByIdAndIsActiveAndIsDeleted(
        @Param("id") id: UUID,
        @Param("isActive") isActive: Boolean = true,
        @Param("isDeleted") isDeleted: Boolean = false,
    ): Optional<SurveyResponseResponse>

    @Query(
        """
        SELECT DISTINCT ON (sr.id) 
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
            sr.submitted_at AS submittedAt,
            MAX(sa.last_updated_at) OVER (PARTITION BY sr.id) AS lastAnswerAt
        FROM system.sys_survey_response sr
            LEFT JOIN system.sys_survey s on s.id = sr.survey_id
            LEFT JOIN system.sys_survey_answer sa ON sr.id = sa.survey_response_id
            LEFT JOIN hms.patient p ON p.id = sr.patient_id
        WHERE sr.patient_id = :patientId
    """, nativeQuery = true
    )
    fun findByPatientId(patientId: UUID): List<SurveyResponseProjection>

    @Query(
        """
            SELECT DISTINCT ON (sr.id) 
                   sr.id            AS id,
                   sr.code          AS code,
                   sr.name          AS name,
                   sr.description   AS description,
                   sr.order_num     AS orderNum,
                   sr.survey_id     AS surveyId,
                   s.name           AS surveyName,
                   sr.patient_id    AS patientId,
                   p.full_name      AS patientName,
                   sr.register_id   AS registerId,
                   sr.exam_id       AS examId,
                   sr.is_confirmed  AS isConfirmed,
                   sr.customer_name AS customerName,
                   sr.phone_number  AS phoneNumber,
                   sr.submitted_at  AS submittedAt,
                   MAX(sa.last_updated_at) OVER (PARTITION BY sr.id) AS lastAnswerAt
            FROM system.sys_survey_response sr
                     LEFT JOIN system.sys_survey s on s.id = sr.survey_id
                     LEFT JOIN system.sys_survey_answer sa ON sr.id = sa.survey_response_id
                     LEFT JOIN hms.patient p ON p.id = sr.patient_id
            WHERE sr.is_confirmed = false
              AND (sr.patient_id IS NULL OR (sr.patient_id = :patientId AND sr.exam_id <> :examId))
    """, nativeQuery = true
    )
    fun findByUnconfirmed(examId: UUID, patientId: UUID): List<SurveyResponseProjection>

    @Query(
        """
        SELECT DISTINCT ON (sr.id) 
               sr.id            AS id,
               sr.code          AS code,
               sr.name          AS name,
               sr.description   AS description,
               sr.order_num     AS orderNum,
               sr.survey_id     AS surveyId,
               s.name           AS surveyName,
               sr.patient_id    AS patientId,
               p.full_name      AS patientName,
               sr.register_id   AS registerId,
               sr.exam_id       AS examId,
               sr.is_confirmed  AS isConfirmed,
               sr.customer_name AS customerName,
               sr.phone_number  AS phoneNumber,
               sr.submitted_at  AS submittedAt,
               MAX(sa.last_updated_at) OVER (PARTITION BY sr.id) AS lastAnswerAt
        FROM system.sys_survey_response sr
                 LEFT JOIN system.sys_survey s on s.id = sr.survey_id
                 LEFT JOIN system.sys_survey_answer sa ON sr.id = sa.survey_response_id
                 LEFT JOIN hms.patient p ON p.id = sr.patient_id
        WHERE sr.register_id = :registerId AND sr.exam_id = :examId AND sr.patient_id = :patientId 
    """, nativeQuery = true
    )
    fun findByRegisterExamPatientId(registerId: UUID, examId: UUID, patientId: UUID): SurveyResponseProjection?

    fun findByRegisterIdAndExamIdAndPatientId(registerId: UUID, examId: UUID, patientId: UUID): SurveyResponse?
    fun existsBySurveyIdAndIsDeletedFalse(surveyId: UUID): Boolean
}