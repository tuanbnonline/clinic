package vn.vietlife.reportservice.paraclinical.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.paraclinical.dto.serviceresult.ServiceResultFunctionTestProjection
import vn.vietlife.reportservice.paraclinical.dto.serviceresult.ServiceResultRadiologyProjection
import java.util.*

interface ServiceResultRepository : JpaRepository<PrintReportEntity, UUID> {

    @Query(
        """
        select * from hms.patient
    """, nativeQuery = true
    )
    fun getServiceResultFunctionTest(): ServiceResultFunctionTestProjection

    @Query(
        """
           SELECT srr.id                                        AS serviceResultRadiologyId,
           hp.code                                              AS customerCode,
           hr.code                                              AS registerCode,
           hp.full_name                                         AS customerName,
           gender.name                                          AS gender,
           hp.date_of_birth                                     AS dateOfBirth,
           hp.full_address                                      AS fullAddress,
           se.full_name                                         AS userOrder,
           rs.created_at                                        AS orderAt,
           service.name                                         AS serviceName,
           srh.description                                      AS description,
           srh.conclusion                                       AS conclusion
        FROM hms.service_result_radiology srr
         LEFT JOIN hms.register_service rs ON srr.register_service_id = rs.id
         LEFT JOIN hms.register hr ON rs.register_id = hr.id
         LEFT JOIN hms.patient hp ON hr.patient_id = hp.id
         LEFT JOIN hms.service_result_header srh ON srr.result_header_id = srh.id
         LEFT JOIN system.sys_service service ON rs.service_id = service.id
         LEFT JOIN system.sys_employee se ON rs.user_order = se.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id
                       AND gender.is_active = TRUE
                       AND gender.is_deleted = FALSE
        WHERE srr.id = :resultRadiologyId
    """, nativeQuery = true
    )
    fun getServiceResultRadiology(resultRadiologyId: UUID): ServiceResultRadiologyProjection
}