package vn.vietlife.reportservice.customerlookup.survey.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.reportservice.customerlookup.survey.dto.request.CustomerSurveySearchRequest
import vn.vietlife.reportservice.customerlookup.survey.dto.response.CustomerSurveyProjection
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import java.time.LocalDateTime
import java.util.UUID

interface CustomerSurveyRepository: JpaRepository<PrintReportEntity, UUID> {

    @Query(
        """      
                 SELECT
                    ss.code AS surveyCode,
                    ss.name AS surveyName,
                    sst.name AS surveyTypeName,
                    ssr.submitted_at AS submittedAt,
                    reg.code AS registerCode
                 FROM system.sys_survey_response ssr
                    LEFT JOIN hms.register reg on ssr.register_id = reg.id
                    LEFT JOIN hms.patient p ON p.id = reg.patient_id
                    LEFT JOIN system.sys_survey ss on ss.id = ssr.survey_id
                    LEFT JOIN system.sys_survey_type sst on sst.id = ss.survey_type_id
                    LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
                 WHERE p.is_deleted = FALSE
                  AND p.is_active = TRUE
                  AND ssr.is_deleted = FALSE
                  AND ssr.is_active = TRUE
                  AND ssr.survey_id IS NOT NULL
                  AND ssr.patient_id IS NOT NULL
                  AND (coalesce(:#{#searchParam.customerCode},null) is null or p.code ILIKE CONCAT('%', lower(:#{#searchParam.customerCode}), '%'))
                  AND (coalesce(:#{#searchParam.customerName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
                  AND (coalesce(:#{#searchParam.customerGender},null) is null or gender_cat.id = :#{#searchParam.customerGender})
                  AND (coalesce(:#{#searchParam.customerDob},null) is null or p.date_of_birth = :#{#searchParam.customerDob})
                  AND (coalesce(:#{#searchParam.customerPhone},null) is null or p.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.customerPhone}), '%'))
                  AND (coalesce(:#{#searchParam.customerAddress},null) is null or reg.address_detail ILIKE CONCAT('%', lower(:#{#searchParam.customerAddress}), '%'))
                  AND (coalesce(:#{#searchParam.registerDateStart},null) is null or reg.register_date >= :registerDateStart)
                  AND (coalesce(:#{#searchParam.registerDateEnd},null) is null or reg.register_date <= :registerDateEnd)
            ORDER BY ssr.submitted_at DESC
        """,
        nativeQuery = true
    )
    fun customerSurveySearch(
        @Param("registerDateStart") registerDateStart: LocalDateTime?,
        @Param("registerDateEnd") registerDateEnd: LocalDateTime?,
        searchParam: CustomerSurveySearchRequest,
        pageable: Pageable
    ): Page<CustomerSurveyProjection>
}