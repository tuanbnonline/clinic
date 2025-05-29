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
        voucher: String,
        entities: List<VoucherServiceRequest>
    ): MutableList<VoucherServices> {
        return entities.map {
            VoucherServices(
                voucherCode = voucher,
                serviceId = it.serviceId,
            )
        }.run {
            saveAllVoucherServices(this)
        }
    }

    fun deleteAllVoucherServicesByVoucherCode(voucherCode: String) {
        return repository.deleteAllByVoucherCode(voucherCode)
    }

    fun getAllDetailByVoucherCode(voucherCode: String): List<VoucherServicesProjection> {
        return repository.findAllByVoucherCodeDetail(voucherCode)
    }
}