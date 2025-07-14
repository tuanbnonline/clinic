package vn.vietlife.customerservice.business.promotion.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.feign.VoucherSerialFeignRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherSerialResponse
import vn.vietlife.customerservice.business.promotion.entity.Voucher
import vn.vietlife.customerservice.business.promotion.entity.VoucherSerial
import vn.vietlife.customerservice.business.promotion.repository.VoucherSerialRepository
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

    fun createByVoucher(request: VoucherSerialRequest, voucher: Voucher): List<VoucherSerial> {
        val rs = mutableListOf<VoucherSerial>()
        repeat(request.quantity) {
            rs.add(
                save(
                    VoucherSerial(
                        voucherId = voucher.id,
                        serial = generateSerial(voucher, it),
                        date = voucher.issuedDate
                    ),
                )
            )
        }
        return rs
    }

    private fun generateSerial(voucher: Voucher, order: Int): String {
        val uuid = UUID.randomUUID().toString()
        return "${voucher.code}_${uuid}"
    }

    fun search(search: SearchVoucherSerialRequest, pageable: Pageable): Page<VoucherSerialResponse> {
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

}