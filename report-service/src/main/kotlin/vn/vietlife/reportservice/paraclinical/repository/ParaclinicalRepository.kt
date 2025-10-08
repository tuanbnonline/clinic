package vn.vietlife.reportservice.paraclinical.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.paraclinical.dto.FunctionTestPrintRes
import vn.vietlife.reportservice.paraclinical.dto.RadiologyPrintRes
import java.util.*

@Repository
interface ParaclinicalRepository : JpaRepository<PrintReportEntity, UUID> {

    @Query(
        """
       SELECT srr.id                                        AS serviceResultRadiologyId,
       hp.code                                              AS customerCode,
       hr.code                                              AS registerCode,
       hp.full_name                                         AS customerName,
       gender.name                                          AS gender,
       (EXTRACT(YEAR FROM CURRENT_DATE) - hp.year_of_birth) AS age,
       hp.full_address                                      AS fullAddress,
       se.full_name                                         AS userOrder,
       rs.created_at                                        AS orderAt,
       service.name                                         AS serviceName,
       srh.description                                      AS description,
       srh.conclusion                                       AS conclusion,
       ss.name                                              AS siteName,
       ss.full_add                                          AS siteAddress,
       ss.phone_number                                      AS sitePhone,
       ss.email                                             AS siteEmail,
       ss.fax_number                                        AS siteFax
FROM hms.service_result_radiology srr
         LEFT JOIN hms.register_service rs ON srr.register_service_id = rs.id
         LEFT JOIN hms.register hr ON rs.register_id = hr.id
         LEFT JOIN hms.patient hp ON hr.patient_id = hp.id
         LEFT JOIN hms.service_result_header srh ON srr.result_header_id = srh.id
         LEFT JOIN system.sys_site ss ON hr.site_id = ss.id
         LEFT JOIN system.sys_service service ON rs.service_id = service.id
         LEFT JOIN system.sys_employee se ON rs.user_order = se.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id
                       AND gender.is_active = TRUE
                       AND gender.is_deleted = FALSE
WHERE srr.id = :#{#serviceResultRadiologyId}
    """, nativeQuery = true
    )
    fun getDataPrintRadiology(serviceResultRadiologyId: UUID?): RadiologyPrintRes

    @Query(
        """
       SELECT sft.id                                               AS serviceResultFunctionTestId,
       hp.code                                              AS customerCode,
       hr.code                                              AS registerCode,
       hp.full_name                                         AS customerName,
       gender.name                                          AS gender,
       (EXTRACT(YEAR FROM CURRENT_DATE) - hp.year_of_birth) AS age,
       hp.full_address                                      AS fullAddress,
       se.full_name                                         AS userOrder,
       rs.created_at                                        AS orderAt,
       service.name                                         AS serviceName,
       srh.description                                      AS description,
       srh.conclusion                                       AS conclusion,
       ss.name                                              AS siteName,
       ss.full_add                                          AS siteAddress,
       ss.phone_number                                      AS sitePhone,
       ss.email                                             AS siteEmail,
       ss.fax_number                                        AS siteFax
FROM hms.service_result_function_test sft
         LEFT JOIN hms.register_service rs ON sft.service_detail_id = rs.id
         LEFT JOIN hms.register hr ON rs.register_id = hr.id
         LEFT JOIN hms.patient hp ON hr.patient_id = hp.id
         LEFT JOIN hms.service_result_header srh ON sft.result_header_id = srh.id
         LEFT JOIN system.sys_site ss ON hr.site_id = ss.id
         LEFT JOIN system.sys_service service ON rs.service_id = service.id
         LEFT JOIN system.sys_employee se ON rs.user_order = se.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id
                       AND gender.is_active = TRUE
                       AND gender.is_deleted = FALSE
WHERE sft.id = :#{#serviceResultFunctionTestId}
    """, nativeQuery = true
    )
    fun getDataPrintFunctionTest(serviceResultFunctionTestId: UUID?): FunctionTestPrintRes
}