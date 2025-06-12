package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.examination.dto.response.projecttion.PrescribedServiceProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity

interface RegisterServiceRepository : JpaRepository<RegisterServiceEntity, Long> {
    @Query(
        """
        SELECT s.id               AS serviceId,
               s.code             AS serviceCode,
               s.name             AS serviceName,
               s.service_group_id AS serviceGroupId,
               rs.type_price_id   AS priceTypeId,
               rs.price           AS price,
               rs.quantity        AS quantity
        FROM hms.his_register_service rs
                 LEFT JOIN system.sys_service s ON rs.service_id = s.id AND s.is_active = true AND s.is_deleted = false
        WHERE rs.register_id = :registerId AND rs.exam_id = :examId
            AND rs.is_deleted = false
    """, nativeQuery = true
    )
    fun findByRegisterIdAndExamId(registerId: Long, examId: Long): List<PrescribedServiceProjection>

    fun findByRegisterIdAndExamIdAndIsDeletedFalse(registerId: Long, examId: Long): List<RegisterServiceEntity>
}