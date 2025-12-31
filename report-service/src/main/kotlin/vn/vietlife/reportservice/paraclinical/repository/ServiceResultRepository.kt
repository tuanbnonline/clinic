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
       SELECT sft.id                                               AS serviceResultFunctionTestId,
           hp.code                                              AS pid,
           hr.code                                              AS registerCode,
           hp.full_name                                         AS patientName,
           gender.name                                          AS patientGender,
           hp.date_of_birth AS dateOfBirth,
           hp.full_address                                      AS patientAddress,
           se.full_name                                         AS orderDoctor,
           rs.created_at                                        AS orderTime,
           service.name                                         AS serviceName,
           srh.description                                      AS description,
           srh.conclusion                                       AS conclusion,
           signedBy.full_name as signedBy,
           srh.signed_at as signedAt,
           eo.preliminary_diagnosis as diagnosis
           
        FROM hms.service_result_function_test sft
                 LEFT JOIN hms.register_service rs ON sft.service_detail_id = rs.id and rs.is_deleted = false
                 LEFT JOIN hms.exam_overview eo on rs.exam_id = eo.exam_id and eo.is_deleted = false
                 LEFT JOIN hms.register hr ON rs.register_id = hr.id and hr.is_deleted = false
                 LEFT JOIN hms.patient hp ON hr.patient_id = hp.id and hp.is_deleted = false
                 LEFT JOIN hms.service_result_header srh ON sft.result_header_id = srh.id and srh.is_deleted = false
                 LEFT JOIN system.sys_service service ON rs.service_id = service.id and service.is_deleted = false
                 LEFT JOIN system.sys_employee se ON rs.user_order = se.id and se.is_deleted = false
                 LEFT JOIN system.sys_employee signedBy on signedBy.id = srh.signed_by and signedBy.is_deleted = false
                 LEFT JOIN system.sys_category gender
                           ON hp.gender = gender.id
                               AND gender.is_active = TRUE
                               AND gender.is_deleted = FALSE
        WHERE sft.id = :#{#serviceResultFunctionTestId}
    """, nativeQuery = true
    )
    fun getServiceResultFunctionTest(serviceResultFunctionTestId: UUID?): ServiceResultFunctionTestProjection

    @Query(
        """
           SELECT srr.id                                        AS serviceResultRadiologyId,
           hp.code                                              AS pid,
           hr.code                                              AS registerCode,
           hp.full_name                                         AS patientName,
           gender.name                                          AS patientGender,
           hp.date_of_birth                                     AS dateOfBirth,
           hp.full_address                                      AS patientAddress,
           se.full_name                                         AS orderDoctor,
           rs.created_at                                        AS orderTime,
           service.name                                         AS serviceName,
           srh.description                                      AS description,
           srh.conclusion                                       AS conclusion,
           signedBy.full_name                                        as signedBy,
           srh.signed_at                                         as signedAt,
           eo.preliminary_diagnosis as diagnosis
        FROM hms.service_result_radiology srr
         LEFT JOIN hms.register_service rs ON srr.register_service_id = rs.id and rs.is_deleted = false
         LEFT JOIN hms.exam_overview eo on rs.exam_id = eo.exam_id and eo.is_deleted = false
         LEFT JOIN hms.register hr ON rs.register_id = hr.id and hr.is_deleted = false
         LEFT JOIN hms.patient hp ON hr.patient_id = hp.id and hp.is_deleted = false
         LEFT JOIN hms.service_result_header srh ON srr.result_header_id = srh.id and srh.is_deleted = false
         LEFT JOIN system.sys_service service ON rs.service_id = service.id and service.is_deleted = false
         LEFT JOIN system.sys_employee se ON rs.user_order = se.id and se.is_deleted = false
         LEFT JOIN system.sys_employee signedBy on signedBy.id = srh.signed_by and signedBy.is_deleted = false
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id
                       AND gender.is_active = TRUE
                       AND gender.is_deleted = FALSE
        WHERE srr.id = :resultRadiologyId
    """, nativeQuery = true
    )
    fun getServiceResultRadiology(resultRadiologyId: UUID): ServiceResultRadiologyProjection

    @Query(
        """
        select rs.id
        from hms.register_service rs             
        where rs.register_id = :registerId 
        and rs.is_deleted = false 
        and rs.is_active = true
    """, nativeQuery = true
    )
    fun getFunctionTestIdByRegisterId(registerId: UUID): List<UUID>
}