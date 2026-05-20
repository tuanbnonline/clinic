package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.core.constant.FixedCategoryGroupCode
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.outpatient.RegisterOrderStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterOrderHistoryProjection
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterOrderTestProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterOrderEntity
import java.util.*

interface RegisterOrderRepository : JpaRepository<RegisterOrderEntity, UUID> {
    fun findByIdIn(ids: List<UUID>): List<RegisterOrderEntity>

    @Query(
        """
        SELECT ro.id                    AS registerOrderId,
               ro.register_order_number AS registerOrderNumber,
               ro.service_group_id      AS serviceGroupId,
               sg.name                  AS serviceGroupName,
               rs.created_at            AS serviceAt,
               ro.created_by            AS registerOrderCreatedBy,
               e.full_name              AS registerOrderCreatedByName,
               ro.created_at            AS registerOrderCreatedAt,
               ro.status                AS registerOrderStatus,
               d.name                   AS orderDepartment,
               s.name                   AS serviceName,
               s.code                   AS serviceCode,
               rs.type_price_id         AS priceTypeId,
               c.name                   AS typePriceName,
               rs.is_combo              AS isCombo,
               CASE
                   WHEN rs.is_combo = TRUE THEN rs.combo_price
                   WHEN rs.is_combo = FALSE THEN rs.price
                   END                  AS price,
               rs.quantity              AS quantity,
               fd.fee_total_revenue     AS totalAmount,
               fd.fee_total_amount      AS payment,
               rs.additional_fee        AS additionalFee,
               rs.fee_status            AS feeStatus,
               rs.status                AS registerServiceStatus,
               se_user_additional.name  AS userAdditional,
               scat_speciality.name     AS specialityAdditional,
               ro.user_additional       AS userAdditionalId,
               ro.speciality_additional AS specialityAdditionalId,
               ro.register_id           AS registerId
        FROM hms.register_order ro
                 JOIN hms.register_service rs
                           ON rs.register_order_id = ro.id AND rs.is_active = true AND rs.is_deleted = false
                 LEFT JOIN system.sys_service s ON rs.service_id = s.id AND s.is_deleted = false AND s.is_active = true
                 LEFT JOIN system.sys_service_group sg
                           ON s.service_group_id = sg.id AND sg.is_active = true AND sg.is_deleted = false                 
                 LEFT JOIN system.sys_category c ON c.id = rs.type_price_id AND c.is_deleted = false AND c.is_active = true
                 LEFT JOIN system.sys_user u ON ro.created_by = u.id AND u.status = CAST(:userStatus AS system.user_status)
                 LEFT JOIN system.sys_employee e ON u.employee_id = e.id AND e.is_deleted = false AND e.is_active = true
                 LEFT JOIN system.sys_department d ON ro.dept_order = d.id and d.is_deleted = false
                 LEFT JOIN hms.fee_detail fd ON rs.id = fd.fee_item_id AND ro.register_order_number = fd.register_order_number
                 LEFT JOIN system.sys_employee se_user_additional ON se_user_additional.id = ro.user_additional
                 LEFT JOIN system.sys_category scat_speciality ON scat_speciality.id = ro.speciality_additional AND scat_speciality.group_code = :specialityCategoryCode
        WHERE ro.register_id = :registerId AND ro.is_deleted = false AND ro.is_active = true
        ORDER BY 
            COALESCE(NULLIF(split_part(ro.register_order_number, '.', 3), '')::int, 0) DESC,
            COALESCE(NULLIF(split_part(ro.register_order_number, '.', 4), '')::int, 0) DESC
    """, nativeQuery = true
    )
    fun getRegisterOrderHistories(
        registerId: UUID,
        userStatus: String,
        specialityCategoryCode: String,
    ): List<RegisterOrderHistoryProjection>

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
    fun findByExamIdAndIsDeletedFalseAndIsActiveTrue(examId: UUID): List<RegisterOrderEntity>

    @Modifying
    @Query(
        """
        UPDATE RegisterOrderEntity SET isDeleted = TRUE
        WHERE id = :id
    """
    )
    fun softDeleteAllById(id: UUID)

    @Query(
        """
        SELECT DISTINCT ro.id                    AS registerOrderId,
               ro.register_order_number AS registerOrderNumber,
               ro.service_group_id      AS serviceGroupId,
               sg.code                  AS serviceGroupCode,
               sg.name                  AS serviceGroupName,
               ro.service_type_id       AS serviceTypeId,
               c.code                   AS serviceTypeCode,
               c.name                   AS serviceTypeName,               
               ro.status                AS registerOrderStatus
        FROM hms.register_order ro
                 JOIN system.sys_category c ON ro.service_type_id = c.id AND c.is_deleted = FALSE AND c.is_active = TRUE
                 JOIN system.sys_group_category gc ON c.group_id = gc.id AND gc.is_deleted = FALSE AND gc.is_active = TRUE
                 LEFT JOIN system.sys_service_group sg ON ro.service_group_id = sg.id AND sg.is_deleted = FALSE AND sg.is_active = TRUE
                 LEFT JOIN hms.service_result_header srh ON ro.id = srh.register_order_id AND srh.is_deleted = FALSE AND srh.is_active = TRUE
                    AND c.code = :testServiceTypeCode AND srh.status <> CAST(:resultHeaderCancelStatus AS hms.cls_service_result_header_status)
        WHERE ro.register_id = :registerId
          AND ro.exam_id = :examId
          AND ro.is_deleted = FALSE
          AND ro.is_active = TRUE
          AND ro.status <> CAST(:status AS hms.register_order_status)
          AND gc.code = :serviceTypeCode
          AND c.code <> :examinationCode
    """, nativeQuery = true
    )
    fun findTestRegisterOrders(
        registerId: UUID,
        examId: UUID,
        status: String = RegisterOrderStatus.CANCELED.name,
        resultHeaderCancelStatus: String = ClsServiceResultHeaderStatus.CANCEL.name,
        serviceTypeCode: String = FixedCategoryGroupCode.SERVICE_TYPE_GROUP_CODE.code,
        examinationCode: String = FixedCategoryCode.EXAMINATION_CODE.code,
        testServiceTypeCode: String = ServiceType.XN.code,
    ): List<RegisterOrderTestProjection>

    fun findByRegisterIdAndServiceGroupId(registerId: UUID, serviceGroupId: UUID): MutableList<RegisterOrderEntity>
    fun findFirstByRegisterIdAndServiceGroupIdAndIsOutServiceAndUserOrderAndDeptServiceAndIsDeleted(
        registerId: UUID,
        serviceGroupId: UUID,
        isOutService: Boolean,
        userOrder: UUID,
        deptService: UUID?,
        isDeleted: Boolean = false,
    ): RegisterOrderEntity?


    fun getAllByRegisterIdAndIsDeleted(registerId: UUID, isDeleted: Boolean = false): MutableList<RegisterOrderEntity>

    fun findByExamIdAndIsDeletedFalseAndIsActiveTrueAndStatusIn(
        examId: UUID,
        statuses: List<RegisterOrderStatus>,
    ): List<RegisterOrderEntity>

    @Query(
        """
    select o
    from RegisterOrderEntity o
    where o.isDeleted = false
      and o.isActive = true
      and o.id in :candidateDeleteOrderIds
      and not exists (
          select 1
          from RegisterServiceEntity rs
          where rs.isDeleted = false
            and rs.isActive = true
            and rs.registerOrderId = o.id
      )
    """
    )
    fun findOrderIdsWithoutService(candidateDeleteOrderIds: List<UUID>): List<RegisterOrderEntity>

    fun findByRegisterIdAndIsDeletedFalseAndIsActiveTrue(registerId: UUID): List<RegisterOrderEntity>
}