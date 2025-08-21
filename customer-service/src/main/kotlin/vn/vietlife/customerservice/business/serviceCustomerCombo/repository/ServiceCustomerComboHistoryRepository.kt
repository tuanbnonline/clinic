package vn.vietlife.customerservice.business.serviceCustomerCombo.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection.ServiceCustomerComboHistoryProjection
import vn.vietlife.customerservice.business.serviceCustomerCombo.entity.ServiceComboCustomerHistory
import java.util.*

interface ServiceCustomerComboHistoryRepository : JpaRepository<ServiceComboCustomerHistory, UUID> {


    @Query(
        """
        SELECT 
            scch.id AS id,
            scch.service_combo_customer_id AS serviceComboCustomerId,
            scch.service_id AS serviceId,
            scch.register_id AS registerId,
            r.code AS registerCode,
            scch.date AS date
        FROM hms.service_combo_customer_history scch
            LEFT JOIN hms.register r ON scch.register_id = r.id
        WHERE scch.service_combo_customer_id = :serviceCustomerComboId AND scch.service_id = :serviceId
    """, nativeQuery = true
    )
    fun findAllByServiceComboCustomerId(
        serviceCustomerComboId: UUID,
        serviceId: UUID, pageable: Pageable
    ): Page<ServiceCustomerComboHistoryProjection>
}