package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.paraclinicalservice.business.dto.request.ServiceResultRadiologyRequest
import vn.vietlife.paraclinicalservice.business.dto.response.ServiceResultRadiologyResponse
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultRadiology
import java.util.*

interface ServiceResultRadiologyRepository : JpaRepository<ServiceResultRadiology, UUID> {

    @Query(
        """
       SELECT rs.id                    AS registerServiceId,
       srh.id                   AS serviceResultHeaderId,
       srr.id                   AS serviceResultRadiologyId,
       rs.register_order_number AS registerOrderNumber,
       r.code                   AS registerCode,
       p.full_name              AS patientName,
       gender.name              AS gender,
       p.date_of_birth          AS dateOfBirth,
       g.name                   AS groupService,
       s.name                   AS serviceName,
       srh.signed_at            AS signedAt,
       se.full_name             AS signedBy
FROM hms.register_service rs
         LEFT JOIN hms.register r ON r.id = rs.register_id AND r.is_active = TRUE
    AND r.is_deleted = FALSE
         LEFT JOIN hms.patient p ON rs.patient_id = p.id AND p.is_active = TRUE
    AND p.is_deleted = FALSE
         LEFT JOIN system.sys_service s ON rs.service_id = s.id
         LEFT JOIN system.sys_service_group g ON rs.service_group_id = g.id
     LEFT JOIN system.sys_category sc ON rs.service_type_id = sc.id
         LEFT JOIN system.sys_category gender
                   ON p.gender = gender.id AND gender.is_deleted = FALSE AND gender.is_active = TRUE
         INNER JOIN hms.service_result_header srh ON rs.id = srh.register_service_id AND srh.is_active = TRUE AND srh.is_deleted = FALSE
         INNER JOIN hms.service_result_radiology srr ON rs.id = srr.register_service_id AND srh.id = srr.result_header_id AND srr.is_active = TRUE AND srr.is_deleted = FALSE
         LEFT JOIN system.sys_employee se ON srh.signed_by = se.id
WHERE rs.is_active = TRUE
  AND rs.is_deleted = FALSE
  AND rs.status = :#{#request.registerServiceStatus}
  AND sc.code = :#{#serviceTypeCode}
  AND (coalesce(:#{#request.registerCode}, null) IS NULL OR LOWER(r.code) like CONCAT('%',LOWER(:#{#request.registerCode}),'%'))
  AND (coalesce(:#{#request.registerOrderNumber}, null) IS NULL OR LOWER(rs.register_order_number) like CONCAT('%',LOWER(:#{#request.registerOrderNumber}),'%'))
  AND (coalesce(:#{#request.patientName}, null) IS NULL OR LOWER(p.full_name) like CONCAT('%',LOWER(:#{#request.patientName}),'%'))
  AND (coalesce(:#{#request.deptOrder}, null) IS NULL OR rs.dept_order = :#{#request.deptOrder})
    AND (
            coalesce(:#{#request.fromDateOfBirth}, null) IS NULL
            OR p.date_of_birth >= TO_TIMESTAMP(:#{#request.fromDateOfBirth}, 'YYYY-MM-DD')
            )
  AND (
            coalesce(:#{#request.toDateOfBirth}, null) IS NULL
            OR p.date_of_birth < TO_TIMESTAMP(:#{#request.toDateOfBirth}, 'YYYY-MM-DD') + interval '1 day'
            )
    AND (
            coalesce(:#{#request.fromDateOrder}, null) IS NULL
            OR rs.created_at >= TO_TIMESTAMP(:#{#request.fromDateOrder}, 'YYYY-MM-DD')
            )
  AND (
            coalesce(:#{#request.toDateOrder}, null) IS NULL
            OR rs.created_at < TO_TIMESTAMP(:#{#request.toDateOrder}, 'YYYY-MM-DD') + interval '1 day'
            )
  AND (coalesce(:#{#request.requestType}, null) IS NULL OR r.request_type = :#{#request.requestType})
  AND (coalesce(:#{#request.deptService}, null) IS NULL OR rs.dept_service = :#{#request.deptService})
  AND (coalesce(:#{#request.serviceGroupId}, null) IS NULL OR rs.service_group_id = :#{#request.serviceGroupId})
ORDER BY srh.signed_at DESC
    """, nativeQuery = true
    )
    fun findAllCompleted(
        serviceTypeCode: String?,
        request: ServiceResultRadiologyRequest,
        pageable: Pageable
    ): Page<ServiceResultRadiologyResponse>
}