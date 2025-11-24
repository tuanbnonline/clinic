package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.paymentservice.business.payment.entity.ServiceComboCustomerHistory
import java.util.*

interface ServiceComboCustomerHistoryRepository : JpaRepository<ServiceComboCustomerHistory, UUID> {
    fun findFirstByRegisterIdAndServiceComboCustomerId(
        registerId: UUID,
        serviceComboCustomerId: UUID,
    ): ServiceComboCustomerHistory?

}