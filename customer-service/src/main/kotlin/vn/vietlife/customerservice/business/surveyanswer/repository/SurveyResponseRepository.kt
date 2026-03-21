package vn.vietlife.customerservice.business.surveyanswer.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.customerservice.business.surveyanswer.dto.projection.SurveyResponseProjection
import vn.vietlife.customerservice.business.surveyanswer.dto.request.SearchSurveyResponseRequest
import vn.vietlife.customerservice.business.surveyanswer.entity.SurveyResponse
import java.util.*

interface SurveyResponseRepository : JpaRepository<SurveyResponse, UUID>, SurveyResponseRepositoryCustom {

    @Query(
        """
        select  
              sr.id as  id,
              sr.code as  code,
              sr.name as  name,
              sr.description as  description,
              sr.is_active as  isActive,
              sr.order_num as  orderNum,
              sr.survey_id as  surveyId,
              s.name as  surveyName,
              sr.patient_id as  patientId,
              '' as  patientName,
              sr.register_id as  registerId,
              sr.exam_id as  examId,
              sr.is_confirmed as  isConfirmed,
              sr.customer_name as  customerName,
              sr.phone_number as  phoneNumber,
              sr.submitted_at as  submittedAt
        from hms.survey_response sr
            left join system.sys_survey s on s.id = sr.survey_id
        where (coalesce(:#{#search.keyword},null) is null or lower(s.name) like concat('%',lower(:#{#search.keyword}),'%') )
        and (coalesce(:#{#search.surveyName},null) is null or lower(s.name) like concat('%',lower(:#{#search.surveyName}),'%') )
        and (coalesce(:#{#search.customerName},null) is null or lower(sr.customer_name) like concat('%',lower(:#{#search.customerName}),'%') )
        and (coalesce(:#{#search.phoneNumber},null) is null or lower(sr.phone_number) like concat('%',lower(:#{#search.phoneNumber}),'%') )
    """, nativeQuery = true
    )
    fun search(search: SearchSurveyResponseRequest, pageable: Pageable): Page<SurveyResponseProjection>


    @Query(
        """
        select 
              sr.id as  id,
              sr.code as  code,
              sr.name as  name,
              sr.description as  description,
              sr.is_active as  isActive,
              sr.order_num as  orderNum,
              sr.survey_id as  surveyId,
              s.name as  surveyName,
              sr.patient_id as  patientId,
              '' as  patientName,
              sr.register_id as  registerId,
              sr.exam_id as  examId,
              sr.is_confirmed as  isConfirmed,
              sr.customer_name as  customerName,
              sr.phone_number as  phoneNumber,
              sr.submitted_at as  submittedAt
        from hms.survey_response sr
            left join system.sys_survey s on s.id = sr.survey_id
        where sr.id = :id and sr.is_active = :isActive and sr.is_deleted = :isDeleted
    """, nativeQuery = true
    )
    fun findByIdAndIsActiveAndIsDeleted(
        @Param("id") id: UUID,
        @Param("isActive") isActive: Boolean = true,
        @Param("isDeleted") isDeleted: Boolean = false,
    ): Optional<SurveyResponseProjection>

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
        FROM hms.survey_response sr
            LEFT JOIN system.sys_survey s on s.id = sr.survey_id
            LEFT JOIN hms.survey_answer sa ON sr.id = sa.survey_response_id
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
            FROM hms.survey_response sr
                     LEFT JOIN system.sys_survey s on s.id = sr.survey_id
                     LEFT JOIN hms.survey_answer sa ON sr.id = sa.survey_response_id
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
        FROM hms.survey_response sr
                 LEFT JOIN system.sys_survey s on s.id = sr.survey_id
                 LEFT JOIN hms.survey_answer sa ON sr.id = sa.survey_response_id
                 LEFT JOIN hms.patient p ON p.id = sr.patient_id
        WHERE sr.register_id = :registerId AND sr.exam_id = :examId AND sr.patient_id = :patientId 
    """, nativeQuery = true
    )
    fun findByRegisterExamPatientId(registerId: UUID, examId: UUID, patientId: UUID): SurveyResponseProjection?

    fun findByRegisterIdAndExamIdAndPatientId(registerId: UUID, examId: UUID, patientId: UUID): SurveyResponse?
    fun existsBySurveyIdAndIsDeletedFalse(surveyId: UUID): Boolean
}