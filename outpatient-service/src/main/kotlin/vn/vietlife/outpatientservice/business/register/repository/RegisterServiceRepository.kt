package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.examination.dto.response.projecttion.PrescribedServiceProjection
import vn.vietlife.outpatientservice.business.register.constants.FeeStatus
import vn.vietlife.outpatientservice.business.register.dto.response.PatientWaitingServiceProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity

interface RegisterServiceRepository : JpaRepository<RegisterServiceEntity, Long> {
    @Query(
        """
            SELECT rs.id                       AS registerServiceId,
                   s.id                        AS serviceId,
                   s.code                      AS serviceCode,
                   s.name                      AS serviceName,
                   s.service_group_id          AS serviceGroupId,
                   rs.type_price_id            AS priceTypeId,
                   rs.price                    AS price,
                   rs.quantity                 AS quantity,
                   rs.dept_service             AS departmentId,
                   d.name                      AS departmentName,
                   (SELECT array_agg(sd.dept_id)
                    FROM system.sys_service_dept sd
                    WHERE sd.service_id = s.id
                      AND sd.is_deleted = false
                      AND sd.is_active = true) AS departmentIds
            FROM hms.his_register_service rs
                     LEFT JOIN system.sys_service s ON rs.service_id = s.id AND s.is_active = true AND s.is_deleted = false
                     LEFT JOIN system.sys_department d ON d.id = rs.dept_service AND d.is_active = true AND d.is_deleted = false
            WHERE rs.register_id = :registerId
              AND rs.exam_id = :examId
              AND rs.is_deleted = false
    """, nativeQuery = true
    )
    fun findByRegisterIdAndExamId(registerId: Long, examId: Long): List<PrescribedServiceProjection>

    @Query(
        """
            SELECT rs.id                       AS registerServiceId,
                   s.id                        AS serviceId,
                   s.code                      AS serviceCode,
                   s.name                      AS serviceName,
                   s.service_group_id          AS serviceGroupId,
                   rs.type_price_id            AS priceTypeId,
                   rs.price                    AS price,
                   rs.quantity                 AS quantity,
                   rs.dept_service             AS departmentId,
                   d.name                      AS departmentName,
                   (SELECT array_agg(sd.dept_id)
                    FROM system.sys_service_dept sd
                    WHERE sd.service_id = s.id
                      AND sd.is_deleted = false
                      AND sd.is_active = true) AS departmentIds
            FROM hms.his_register_service rs
                     LEFT JOIN system.sys_service s ON rs.service_id = s.id AND s.is_active = true AND s.is_deleted = false
                     LEFT JOIN system.sys_department d ON d.id = rs.dept_service AND d.is_active = true AND d.is_deleted = false
            WHERE rs.register_id = :registerId
              AND rs.is_deleted = false
    """, nativeQuery = true
    )
    fun findByRegisterId(registerId: Long): List<PrescribedServiceProjection>

    fun findByRegisterIdAndExamIdAndIsDeletedFalse(registerId: Long, examId: Long): List<RegisterServiceEntity>
    fun findByRegisterIdAndIsDeletedFalse(registerId: Long): List<RegisterServiceEntity>

    fun findFirstByRegisterIdOrderByCreatedAtDesc(registerId: Long): RegisterServiceEntity?

    @Query(
        """
        select sd.name                                         as deptName,
               ssd.dept_id                                     as deptId,
               sum(case when hrs.status = 2 then 1 else 0 end) as waitingPatient,
               sum(case when hrs.status in (1, 2, 3) then 1 else 0 end)        as totalPatient
        from his_register_service hrs
                 join system.sys_service_dept ssd
                      on hrs.service_id = ssd.service_id and ssd.is_active = true and ssd.is_deleted = false
                 left join system.sys_department sd on ssd.dept_id = sd.id and sd.is_active = true and sd.is_deleted = false
        where hrs.service_id = :serviceId
        and (hrs.created_at >= CURRENT_DATE
            AND hrs.created_at < CURRENT_DATE + INTERVAL '1 day')
        group by ssd.dept_id, sd.id
    """, nativeQuery = true
    )
    fun findAllWaitingPatientService(serviceId: Long): List<PatientWaitingServiceProjection>

    @Query(
        """
        select count(rs) > 0
        from RegisterServiceEntity rs
        where rs.isActive = true and rs.isDeleted = false
        and rs.feeStatus = :feeStatusPaid
        and rs.registerId = :registerId
    """
    )
    fun isRegisterIdPaid(registerId: Long, feeStatusPaid: FeeStatus = FeeStatus.PAID): Boolean
}