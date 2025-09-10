package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterOrderHistoryProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterOrderEntity
import java.util.*

interface RegisterOrderRepository : JpaRepository<RegisterOrderEntity, UUID> {
    @Query(
        """
        SELECT ro.id                    AS registerOrderId,
               ro.register_order_number AS registerOrderNumber,
               ro.service_group_id      AS serviceGroupId,
               sg.name                  AS serviceGroupName,
               ro.created_by            AS registerOrderCreatedBy,
               ro.created_at            AS registerOrderCreatedAt,
               s.name                   AS serviceName,
               rs.type_price_id         AS priceTypeId,
               c.name                   AS typePriceName,
               rs.is_combo              AS isCombo,
               CASE
                   WHEN rs.is_combo = TRUE THEN rs.combo_price
                   WHEN rs.is_combo = FALSE THEN rs.price
                   END                  AS price,
               rs.quantity              AS quantity,
               rs.cost                  AS totalAmount,
               rs.pay                   AS payment,
               rs.fee_status            AS feeStatus
        FROM hms.register_order ro
                 LEFT JOIN system.sys_service_group sg
                           ON sg.id = ro.service_group_id AND sg.is_active = true AND sg.is_deleted = false
                 LEFT JOIN hms.register_service rs
                           ON rs.register_order_id = ro.id AND rs.is_active = true AND rs.is_deleted = false
                 LEFT JOIN system.sys_service s ON s.service_group_id = sg.id
                 LEFT JOIN system.sys_category c ON c.id = rs.type_price_id AND c.is_deleted = false AND c.is_active = true
        WHERE ro.register_id = :registerId
        ORDER BY 
            split_part(ro.register_order_number, '.', 3)::int DESC,
            split_part(ro.register_order_number, '.', 4)::int DESC 
    """, nativeQuery = true
    )
    fun getRegisterOrderHistories(registerId: UUID): List<RegisterOrderHistoryProjection>
    fun findByRegisterIdAndExamIdAndIsDeletedFalse(registerId: UUID, examId: UUID): List<RegisterOrderEntity>

    @Modifying
    @Query(
        """
        UPDATE RegisterOrderEntity SET isDeleted = TRUE
        WHERE registerId = :registerId AND examId = :examId
    """
    )
    fun softDeleteAllByRegisterIdAndExamId(registerId: UUID, examId: UUID)

    @Modifying
    @Query(
        """
        UPDATE RegisterOrderEntity SET isDeleted = TRUE
        WHERE registerId = :registerId
    """
    )
    fun softDeleteAllByRegisterId(registerId: UUID)
    fun findByRegisterOrderNumber(registerOrderNumber: String): Optional<RegisterOrderEntity>
    @Modifying
    @Query(
        """
        UPDATE RegisterOrderEntity SET isDeleted = TRUE
        WHERE id = :id
    """
    )
    fun softDeleteAllById(id: UUID)
}