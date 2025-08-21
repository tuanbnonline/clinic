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
        SELECT 
            sccd.ID AS id,
            sccd.service_combo_customer_id AS serviceComboCustomerId,
            sccd.service_id AS serviceId,
            sccd.quantity AS quantity,
            sccd.quantity_used AS quantityUsed,
            sccd.quantity_left AS quantityLeft,
            s.name AS serviceName,
            sg.name AS serviceGroupName
        FROM hms.service_combo_customer_detail sccd
            JOIN hms.service_combo_customer scc ON scc.id = sccd.service_combo_customer_id AND scc.is_deleted = false AND scc.is_active = true
            LEFT JOIN system.sys_service s ON sccd.service_id = s.id AND s.is_active = true AND s.is_deleted = false
            LEFT JOIN system.sys_service_group sg ON s.service_group_id = sg.id AND sg.is_active = true AND sg.is_deleted = false
        WHERE scc.id = :serviceCustomerComboId
    """, nativeQuery = true
    )
    fun findAllByServiceComboCustomerId(
        serviceCustomerComboId: UUID,
        pageable: Pageable
    ): Page<ServiceCustomerComboDetailProjection>

    fun findByServiceComboCustomerIdAndServiceId(
        serviceCustomerComboId: UUID?,
        serviceId: UUID?
    ): ServiceComboCustomerDetail

}