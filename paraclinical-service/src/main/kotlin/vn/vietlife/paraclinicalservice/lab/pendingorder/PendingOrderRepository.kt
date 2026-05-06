package vn.vietlife.paraclinicalservice.lab.pendingorder

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenRepository
import java.util.*

@Repository
interface PendingOrderRepository : SpecimenRepository {
    @Query(
        """
        SELECT 
            hr.id AS registerId,
            hr.code AS registerCode,
            hp.full_name AS patientName,
            hp.date_of_birth AS dateOfBirth,
            hp.phone_number AS phoneNumber,
            hp.full_address AS fullAddress,
            MAX(hro.created_at) AS lastOrderAt,
            hr.emergency as emergency
        FROM hms.specimen clsp
        LEFT JOIN hms.register hr ON hr.id=clsp.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
        LEFT JOIN hms.register_order hro ON hro.id=clsp.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=clsp.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        LEFT JOIN system.sys_department  sd_dept_order ON sd_dept_order.id=hro.dept_order AND sd_dept_order.is_deleted = FALSE AND sd_dept_order.is_active = TRUE
        LEFT JOIN system.sys_employee se ON se.id=hro.user_order AND se.is_deleted = FALSE AND se.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=hro.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        LEFT JOIN system.sys_department sd_dept_service ON sd_dept_service.id=hro.dept_service AND sd_dept_service.is_deleted = FALSE AND sd_dept_service.is_active = TRUE
        WHERE
             (:#{#searchModel.registerOrderStatuses.length == 0 } OR hro.status = ANY(CAST(:#{#searchModel.registerOrderStatuses} AS hms.register_order_status[])))
            AND (coalesce(:#{#searchModel.sid},null) is null or lower(clsp.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )
            AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hro.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
            AND (coalesce(:#{#searchModel.pid},null) is null or lower(hp.code) like concat('%',lower(:#{#searchModel.pid}),'%') )
            AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
            
            AND (coalesce(:#{#searchModel.fromDateOrder},null) is null or DATE (clsp.order_at) >= :#{#searchModel.fromDateOrder} )
            AND (coalesce(:#{#searchModel.toDateOrder},null) is null or DATE (clsp.order_at) <= :#{#searchModel.toDateOrder} )
            
            AND (:#{#searchModel.serviceGroupIds.isEmpty()} OR hro.service_group_id IN :#{#searchModel.serviceGroupIds})
            AND (:#{#searchModel.deptOrders.isEmpty()} OR hro.dept_order IN :#{#searchModel.deptOrders})
            AND (:#{#searchModel.requestTypes.isEmpty()} OR hr.request_type IN :#{#searchModel.requestTypes} )
            AND (:#{#searchModel.scopes.isEmpty()} OR hro.scope IN :#{#searchModel.scopes})
            AND clsp.is_deleted = false
            AND clsp.is_active = true
            AND hro.service_group_id IN (
                SELECT DISTINCT ss.service_group_id FROM system.sys_service_dept sssd
                JOIN system.sys_user_dept sud ON sud.dept_id=sssd.dept_id
                JOIN system.sys_service ss ON sssd.service_id = ss.id AND ss.is_deleted = false AND ss.is_active = true
                WHERE  (:#{#searchModel.deptServices.isEmpty()} OR sud.dept_id IN :#{#searchModel.deptServices}) 
                        AND sud.user_id=:userId AND sud.site_id=:siteId AND sssd.is_deleted = FALSE AND sssd.is_active = TRUE 
            )
        GROUP BY hr.id,
            hp.full_name,
            hp.date_of_birth,
            hp.phone_number,
            hp.full_address
	    ORDER BY lastOrderAt DESC
    """, nativeQuery = true
    )
    fun searchPendingOrdersGroupedByRegister(
        searchModel: PendingOrderSearch,
        userId: UUID? = null,
        siteId: UUID? = null,
        pageable: Pageable
    ): Page<PendingRegisterProjection>

    @Query(
        """
        SELECT DISTINCT ON (hro.created_at, hro.id)
            clsp.sid AS sid,
            hr.id AS registerId,
            hr.code AS registerCode,
            hro.register_order_number AS registerOrderNumber,
            hro.id AS registerOrderId,
            hro.status AS registerOrderStatus,
            hro.payment_status AS paymentStatus,
            hro.is_out_service AS outService,
            hro.scope AS scope,
            hro.created_at AS orderAt,
            hro.id AS deptOrder,
            sd_dept_order.name AS deptOrderName,
            hro.id AS userOrder,
            se.full_name AS userOrderName,
            hro.dept_service AS deptService,
            sd_dept_service.name AS deptServiceName,
            ssg.name AS serviceGroupName,
            clsp.sample_type AS sampleType,
            clsp.collected_at AS collectedAt,
            rs.is_pay_before AS payBefore
        FROM hms.specimen clsp
        LEFT JOIN hms.register hr ON hr.id=clsp.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
        LEFT JOIN hms.register_order hro ON hro.id=clsp.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN hms.register_service rs ON rs.register_order_id = hro.id AND rs.is_deleted = FALSE AND rs.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=clsp.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        LEFT JOIN system.sys_department  sd_dept_order ON sd_dept_order.id=hro.dept_order AND sd_dept_order.is_deleted = FALSE AND sd_dept_order.is_active = TRUE
        LEFT JOIN system.sys_employee se ON se.id=hro.user_order AND se.is_deleted = FALSE AND se.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=hro.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        LEFT JOIN system.sys_department sd_dept_service ON sd_dept_service.id=hro.dept_service AND sd_dept_service.is_deleted = FALSE AND sd_dept_service.is_active = TRUE
        WHERE
             (:#{#searchModel.registerOrderStatuses.length == 0 } OR hro.status = ANY(CAST(:#{#searchModel.registerOrderStatuses} AS hms.register_order_status[])))
            AND (coalesce(:#{#searchModel.sid},null) is null or lower(clsp.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )
            AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hro.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
            AND (coalesce(:#{#searchModel.pid},null) is null or lower(hp.code) like concat('%',lower(:#{#searchModel.pid}),'%') )
            AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
            
            AND (coalesce(:#{#searchModel.fromDateOrder},null) is null or DATE (clsp.order_at) >= :#{#searchModel.fromDateOrder} )
            AND (coalesce(:#{#searchModel.toDateOrder},null) is null or DATE (clsp.order_at) <= :#{#searchModel.toDateOrder} )
            
            AND (:#{#searchModel.serviceGroupIds.isEmpty()} OR hro.service_group_id IN :#{#searchModel.serviceGroupIds})
            AND (:#{#searchModel.deptOrders.isEmpty()} OR hro.dept_order IN :#{#searchModel.deptOrders})
            AND (:#{#searchModel.requestTypes.isEmpty()} OR hr.request_type IN :#{#searchModel.requestTypes} )
            AND (:#{#searchModel.scopes.isEmpty()} OR hro.scope IN :#{#searchModel.scopes})
            AND clsp.is_deleted = false
            AND clsp.is_active = true
            AND hro.service_group_id IN (
                SELECT DISTINCT ss.service_group_id FROM system.sys_service_dept sssd
                JOIN system.sys_user_dept sud ON sud.dept_id=sssd.dept_id
                JOIN system.sys_service ss ON sssd.service_id = ss.id AND ss.is_deleted = false AND ss.is_active = true
                WHERE  (:#{#searchModel.deptServices.isEmpty()} OR sud.dept_id IN :#{#searchModel.deptServices}) 
                        AND sud.user_id=:userId AND sud.site_id=:siteId AND sssd.is_deleted = FALSE AND sssd.is_active = TRUE 
            )
            AND hr.id IN :registerIds
        ORDER BY hro.created_at DESC,hro.id
    """, nativeQuery = true
    )
    fun searchPendingOrder(
        searchModel: PendingOrderSearch,
        userId: UUID,
        siteId: UUID,
        registerIds: List<UUID>,
    ): List<PendingOrderProjection>

}
