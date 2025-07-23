package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.projection.VoucherServicesProjection
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherServiceRequest
import vn.vietlife.customerservice.business.promotion.entity.VoucherServices
import vn.vietlife.customerservice.business.promotion.repository.VoucherServicesRepository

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

    fun saveAllVoucherServicesWithVoucherCode(
        voucherId: Long,
        entities: List<VoucherServiceRequest>
    ): MutableList<VoucherServices> {
        return entities.map {
            VoucherServices(
                voucherId = voucherId,
                serviceId = it.serviceId,
            )
        }.run {
            saveAllVoucherServices(this)
        }
    }

    fun deleteAllVoucherServicesByVoucherCode(voucherId: Long) {
        return repository.deleteAllByVoucherId(voucherId)
    }

    fun getAllDetailByVoucherId(voucherId: Long): List<VoucherServicesProjection> {
        return repository.findAllByVoucherIdDetail(voucherId)
    }
}