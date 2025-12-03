package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.projection.VoucherServicesProjection
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherServiceRequest
import vn.vietlife.customerservice.business.promotion.entity.VoucherServices
import vn.vietlife.customerservice.business.promotion.repository.VoucherServicesRepository
import java.util.*

@Service
class VoucherServicesService(
    private val repository: VoucherServicesRepository,
) {
    fun saveVoucherService(entity: VoucherServices): VoucherServices {
        return repository.save(entity)
    }

    fun saveAllVoucherServices(entities: List<VoucherServices>): MutableList<VoucherServices> {
        return repository.saveAll(entities)
    }

    fun saveAllVoucherServicesWithVoucherId(
        voucherId: UUID,
        entities: List<VoucherServiceRequest>,
    ): MutableList<VoucherServices> {
        return entities.map {
            VoucherServices(
                voucherId = voucherId,
                serviceId = it.serviceId,
                discountAmount = it.discountAmount,
                discountPercent = it.discountPercent,
            )
        }.run {
            saveAllVoucherServices(this)
        }
    }

    fun deleteAllVoucherServicesByVoucherCode(voucherId: UUID) {
        return repository.deleteAllByVoucherId(voucherId)
    }

    fun getAllDetailByVoucherId(voucherId: UUID): List<VoucherServicesProjection> {
        return repository.findAllByVoucherIdDetail(voucherId)
    }
}