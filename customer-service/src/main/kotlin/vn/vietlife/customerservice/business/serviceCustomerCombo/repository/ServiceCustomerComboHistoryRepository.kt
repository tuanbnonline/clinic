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
        select 
            scch.id as id,
            scch.service_combo_customer_id as serviceComboCustomerId,
            scch.service_id as serviceId,
            scch.register_id as registerId,
            r.code as registerCode,
            scch.date as date
        from hms.service_combo_customer_history scch
            left join hms.register r on scch.register_id = r.id
        where scch.service_combo_customer_id = :serviceCustomerComboId and scch.service_id = :serviceId
    """, nativeQuery = true
    )
    fun findAllByServiceComboCustomerId(
        serviceCustomerComboId: UUID,
        serviceId: UUID, pageable: Pageable
    ): Page<ServiceCustomerComboHistoryProjection>

    fun existsByServiceComboCustomerId(serviceComboCustomerId: UUID): Boolean
}