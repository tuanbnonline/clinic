package vn.vietlife.customerservice.business.serviceCustomerCombo.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection.ServiceCustomerComboHistoryProjection
import vn.vietlife.customerservice.business.serviceCustomerCombo.entity.ServiceComboCustomerHistory

interface ServiceCustomerComboHistoryRepository : JpaRepository<ServiceComboCustomerHistory, Long> {


    @Query(
        """
        select 
            scch.id as id,
            scch.service_combo_customer_id as serviceComboCustomerId,
            scch.service_id as serviceId,
            scch.register_id as registerId,
            r.code as registerCode,
            scch.date as date
        from service_combo_customer_history scch
            left join hms.his_register r on scch.register_id = r.id
        where scch.service_combo_customer_id = :serviceCustomerComboId and scch.service_id = :serviceId
    """, nativeQuery = true
    )
    fun findAllByServiceComboCustomerId(
        serviceCustomerComboId: Long,
        serviceId: Long, pageable: Pageable
    ): Page<ServiceCustomerComboHistoryProjection>
}