package vn.vietlife.customerservice.business.promotion.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.feign.VoucherSerialFeignRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherSerialProjection
import vn.vietlife.customerservice.business.promotion.entity.Voucher
import vn.vietlife.customerservice.business.promotion.entity.VoucherPublish
import vn.vietlife.customerservice.business.promotion.entity.VoucherSerial
import vn.vietlife.customerservice.business.promotion.repository.VoucherSerialRepository
import java.time.LocalDate
import java.util.*

@Service
@Transactional
class VoucherSerialService(
    private val repository: VoucherSerialRepository,
    private val modelMapper: ModelMapper,
    private val voucherSerialRepository: VoucherSerialRepository,
) {

    fun save(entity: VoucherSerial): VoucherSerial {
        return repository.save(entity)
    }

    fun saveWithVoucherId(entity: VoucherSerial, voucherId: Long): VoucherSerial {
        return repository.save(entity.apply { this.voucherId = voucherId })
    }

//    fun createByVoucher(request: VoucherPublishRequest, voucher: Voucher): List<VoucherSerial> {
//        val rs = mutableListOf<VoucherSerial>()
//        repeat(request.quantity) {
//            rs.add(
//                save(
//                    VoucherSerial(
//                        voucherId = voucher.id,
//                        serial = generateSerial(voucher, it),
//                    ),
//                )
//            )
//        }
//        return rs
//    }

    private fun generateSerial(): String {
        val uuid = UUID.randomUUID().toString()
        return uuid
    }

    fun search(search: SearchVoucherSerialRequest, pageable: Pageable): Page<VoucherSerialProjection> {
        return repository.search(search, pageable)
    }

    fun update(request: VoucherSerialFeignRequest): VoucherSerial {
        val id = requireNotNull(request.id) { "ID không tồn tại" }
        val voucherSerial = voucherSerialRepository.findById(id)
            .orElseThrow { IllegalArgumentException("VoucherSerial with id $id not found") }

        modelMapper.map(request, voucherSerial)
        voucherSerialRepository.save(voucherSerial)

        return voucherSerial
    }

    fun createByVoucherPublish(voucherPublish: VoucherPublish, voucher: Voucher): MutableList<VoucherSerial> {
        val rs = mutableListOf<VoucherSerial>()
        val validForm = voucherPublish.issuedDate ?: LocalDate.now()
        val validTo = validForm.plusDays(voucher.valid ?: 0)
        repeat(voucherPublish.quantity?.toInt() ?: 0) {
            rs.add(
                save(
                    VoucherSerial(
                        voucherId = voucherPublish.voucherId,
                        serial = generateSerial(),
                        voucherPublishId = voucherPublish.id,
                        used = false,
                        validFrom = validForm,
                        validTo = validTo,
                    ),
                )
            )
        }
        return rs
    }

}