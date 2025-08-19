package vn.vietlife.customerservice.business.serviceCustomerCombo.service

import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request.ComboServiceCustomerUpdateUsageCount
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection.ServiceCustomerComboDetailProjection
import vn.vietlife.customerservice.business.serviceCustomerCombo.entity.ServiceComboCustomerDetail
import vn.vietlife.customerservice.business.serviceCustomerCombo.repository.ServiceCustomerComboDetailRepository
import java.util.*

@Service
class ServiceCustomerComboDetailService(
    private val repository: ServiceCustomerComboDetailRepository
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    fun saveCustomerServiceCombo(list: List<ServiceComboCustomerDetail>): MutableList<ServiceComboCustomerDetail> {
        return repository.saveAll(list)
    }

    fun getByServiceCustomerComboId(
        serviceCustomerComboId: UUID,
        pageable: Pageable
    ): Page<ServiceCustomerComboDetailProjection> {
        return repository.findAllByServiceComboCustomerId(serviceCustomerComboId, pageable)
    }

    fun updateUsageCount(lstComboDetail: List<ComboServiceCustomerUpdateUsageCount>): Long {
        if (lstComboDetail.isEmpty()) {
            return 0
        }

        val updatedDetails = lstComboDetail.mapNotNull { dto ->
            try {
                repository.findByServiceComboCustomerIdAndServiceId(dto.comboId, dto.sId)
                    .takeIf { detail ->
                        val currentUsed = detail.quantityUsed ?: 0
                        val totalQuantity = detail.quantity ?: 0
                        currentUsed < totalQuantity && totalQuantity > 0
                    }
                    ?.apply {
                        val currentUsed = quantityUsed ?: 0
                        quantityUsed = currentUsed + 1
                        quantityLeft = (quantity ?: 0) - (currentUsed + 1)
                    }
            } catch (e: Exception) {
                logger.error("Error updating usage count for comboId: ${dto.comboId}, serviceId: ${dto.sId}", e)
                null
            }
        }

        return if (updatedDetails.isNotEmpty()) {
            try {
                repository.saveAll(updatedDetails)
                updatedDetails.size.toLong()
            } catch (e: Exception) {
                logger.error("Error saving updated details", e)
                0
            }
        } else {
            0
        }
    }

}