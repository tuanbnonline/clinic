package vn.vietlife.customerservice.business.serviceCustomerCombo.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection.ServiceCustomerComboDetailProjection
import vn.vietlife.customerservice.business.serviceCustomerCombo.entity.ServiceComboCustomerDetail
import java.util.*

interface ServiceCustomerComboDetailRepository : JpaRepository<ServiceComboCustomerDetail, UUID> {


    @Query(
        """
        select 
            sccd.ID as id,
            sccd.service_combo_customer_id as serviceComboCustomerId,
            sccd.service_id as serviceId,
            sccd.quantity as quantity,
            sccd.quantity_used as quantityUsed,
            sccd.quantity_left as quantityLeft,
            s.name as serviceName,
            sg.name as serviceGroupName,
            scd.price_combo as priceCombo
        from hms.service_combo_customer_detail sccd
            join hms.service_combo_customer scc on scc.id = sccd.service_combo_customer_id and scc.is_deleted = false and scc.is_active = true
            left join system.sys_service_combo_detail scd on scc.combo_id = scd.combo_id and sccd.service_id = scd.service_id and scd.is_deleted = false and scd.is_active = true
            left join system.sys_service s on sccd.service_id = s.id and s.is_active = true and s.is_deleted = false
            left join system.sys_service_group sg on s.service_group_id = sg.id and sg.is_active = true and sg.is_deleted = false
        where scc.id = :serviceCustomerComboId
    """, nativeQuery = true
    )
    fun findAllByServiceComboCustomerId(
        serviceCustomerComboId: UUID,
        pageable: Pageable
    ): Page<ServiceCustomerComboDetailProjection>

    @Query(
        """
        select 
            sccd.ID as id,
            sccd.service_combo_customer_id as serviceComboCustomerId,
            sccd.service_id as serviceId,
            sccd.quantity as quantity,
            sccd.quantity_used as quantityUsed,
            sccd.quantity_left as quantityLeft,
            s.name as serviceName,
            sg.name as serviceGroupName,
            scd.price_combo as priceCombo
        from hms.service_combo_customer_detail sccd
            join hms.service_combo_customer scc on scc.id = sccd.service_combo_customer_id and scc.is_deleted = false and scc.is_active = true
            left join system.sys_service_combo_detail scd on scc.combo_id = scd.combo_id and sccd.service_id = scd.service_id and scd.is_deleted = false and scd.is_active = true
            left join system.sys_service s on sccd.service_id = s.id and s.is_active = true and s.is_deleted = false
            left join system.sys_service_group sg on s.service_group_id = sg.id and sg.is_active = true and sg.is_deleted = false
        where scc.id in (:serviceCustomerComboIds)
    """, nativeQuery = true
    )
    fun findAllByServiceComboCustomerIds(
        serviceCustomerComboIds: List<UUID>,
    ): List<ServiceCustomerComboDetailProjection>

    fun findByServiceComboCustomerIdAndServiceId(
        serviceCustomerComboId: UUID?,
        serviceId: UUID?
    ): ServiceComboCustomerDetail

    fun deleteAllByServiceComboCustomerId(serviceComboCustomerId: UUID)

}