package vn.vietlife.reportservice.paraclinical.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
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
                select rsr.id
        from hms.register r
            join hms.register_service rs on r.id = rs.register_id and rs.is_deleted = false and rs.is_active = true
            join hms.service_result_header h on h.register_service_id = rs.id and h.is_deleted = false and h.is_active = true
            join hms.service_result_function_test rsr on rsr.result_header_id = h.id
        where r.id = :registerId
        and (coalesce(:#{#status},null) is null or h.status = cast(:#{#status?.name} as hms.cls_service_result_header_status))
        and (coalesce(:#{#registerServiceStatus},null) is null or rs.status = cast(:#{#registerServiceStatus?.name} as hms.register_service_status))
        and rs.is_deleted = false
        and rs.is_active = true
    """, nativeQuery = true
    )
    fun getFunctionTestIdByRegisterId(
        registerId: UUID,
        status: ClsServiceResultHeaderStatus?,
        registerServiceStatus: RegisterServiceStatus?
    ): List<UUID>

    @Query(
        """
        select rsr.id
        from hms.register r
            join hms.register_service rs on r.id = rs.register_id and rs.is_deleted = false and rs.is_active = true
            join hms.service_result_header h on h.register_service_id = rs.id and h.is_deleted = false and h.is_active = true
            join hms.service_result_radiology rsr on rsr.result_header_id = h.id and rsr.is_deleted = false and rsr.is_active = true
        where r.id = :registerId
        and (coalesce(:#{#status},null) is null or h.status = cast(:#{#status?.name} as hms.cls_service_result_header_status))
        and (coalesce(:#{#registerServiceStatus},null) is null or rs.status = cast(:#{#registerServiceStatus?.name} as hms.register_service_status))
        and rs.is_deleted = false
        and rs.is_active = true
    """, nativeQuery = true
    )
    fun getResultRadiologyIdsByRegisterIdAndStatus(
        registerId: UUID, status: ClsServiceResultHeaderStatus?,
        registerServiceStatus: RegisterServiceStatus?
    ): List<UUID>

    @Query(
        """
        select rsr.id
        from hms.service_result_header h 
            join hms.service_result_function_test rsr on rsr.result_header_id = h.id
        where h.id = :resultHeaderId and h.is_deleted = false and h.is_active = true
    """, nativeQuery = true
    )
    fun getFunctionTestIdByResultHeaderId(resultHeaderId: UUID): UUID?

    @Query(
        """
        select rsr.id
        from hms.service_result_header h 
            join hms.service_result_radiology rsr on rsr.result_header_id = h.id and rsr.is_deleted = false and rsr.is_active = true
        where h.id = :resultHeaderId and h.is_deleted = false and h.is_active = true
    """, nativeQuery = true
    )
    fun getResultRadiologyIdByResultHeaderId(resultHeaderId: UUID): UUID?
}