package vn.vietlife.customerservice.business.servicecustomercombo.service

import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.servicecustomercombo.dto.request.ComboServiceCustomerUpdateUsageCount
import vn.vietlife.customerservice.business.servicecustomercombo.dto.response.projection.ServiceCustomerComboDetailProjection
import vn.vietlife.customerservice.business.servicecustomercombo.entity.ServiceComboCustomerDetail
import vn.vietlife.customerservice.business.servicecustomercombo.repository.ServiceCustomerComboDetailRepository
import java.util.*

@Service
@Transactional
class ServiceCustomerComboDetailService(
    private val repository: ServiceCustomerComboDetailRepository,
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    fun saveCustomerServiceCombo(list: List<ServiceComboCustomerDetail>): MutableList<ServiceComboCustomerDetail> {
        return repository.saveAll(list)
    }

    fun deleteAllByServiceCustomerComboId(serviceCustomerComboId: UUID) {
        return repository.deleteAllByServiceComboCustomerId(serviceCustomerComboId)
    }

    fun getByServiceCustomerComboId(
        serviceCustomerComboId: UUID,
        pageable: Pageable,
    ): Page<ServiceCustomerComboDetailProjection> {
        return repository.findAllByServiceComboCustomerId(serviceCustomerComboId, pageable)
    }

    fun getByServiceCustomerComboIds(
        serviceCustomerComboIds: List<UUID>,
    ): List<ServiceCustomerComboDetailProjection> {
        return repository.findAllByServiceComboCustomerIds(serviceCustomerComboIds)
    }

    fun updateUsageCount(lstComboDetail: List<ComboServiceCustomerUpdateUsageCount>, serviceComboCustomerId: UUID?) {
        if (lstComboDetail.isEmpty()) return

        try {
            val updatedDetails = lstComboDetail.mapNotNull { dto ->
                repository.findByServiceComboCustomerIdAndServiceId(
                    serviceComboCustomerId ?: dto.comboId,
                    dto.sId
                ).takeIf {
                    val currentUsed = it.quantityUsed ?: 0
                    val totalQuantity = it.quantity ?: 0
                    currentUsed < totalQuantity && totalQuantity > 0
                }?.apply {
                    val currentUsed = quantityUsed ?: 0
                    quantityUsed = currentUsed + 1
                    quantityLeft = (quantity ?: 0) - (currentUsed + 1)
                }
            }

            if (updatedDetails.isNotEmpty()) {
                repository.saveAll(updatedDetails)
            }
        } catch (e: Exception) {
            logger.error("Error in updateUsageCount for serviceComboCustomerId: $serviceComboCustomerId", e)
        }
    }

    fun getAllByServiceComboCustomerId(
        serviceCustomerComboId: UUID
    ): List<ServiceCustomerComboDetailProjection> {
        return repository.findAllByServiceComboCustomerId(serviceCustomerComboId)
    }

}