package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.ServiceComboCustomerHistory
import vn.vietlife.paymentservice.business.payment.repository.ServiceComboCustomerHistoryRepository
import java.util.*

@Service
class ServiceComboCustomerHistoryService(
    private val serviceComboCustomerHistoryRepository: ServiceComboCustomerHistoryRepository,
) {
    fun deleteServiceComboHistoryByRegisterIdAndServiceComboCustomerId(
        registerId: UUID,
        serviceComboCustomerId: UUID,
    ): ServiceComboCustomerHistory? {
        return serviceComboCustomerHistoryRepository.findFirstByRegisterIdAndServiceComboCustomerId(
            registerId,
            serviceComboCustomerId
        )?.apply {
            isDeleted = true
            serviceComboCustomerHistoryRepository.save(this)
        }
    }
}