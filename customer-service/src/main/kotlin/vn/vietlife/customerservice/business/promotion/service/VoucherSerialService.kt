package vn.vietlife.customerservice.business.promotion.service

import org.hibernate.exception.ConstraintViolationException
import org.modelmapper.ModelMapper
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.customer.VoucherSerialStatus
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.feign.VoucherSerialFeignRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherSerialProjection
import vn.vietlife.customerservice.business.promotion.entity.Voucher
import vn.vietlife.customerservice.business.promotion.entity.VoucherPublish
import vn.vietlife.customerservice.business.promotion.entity.VoucherSerial
import vn.vietlife.customerservice.business.promotion.exception.VoucherSerialException
import vn.vietlife.customerservice.business.promotion.exception.VoucherSerialNotFoundException
import vn.vietlife.customerservice.business.promotion.repository.VoucherSerialRepository
import vn.vietlife.utils.string.SerialGenerator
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

    fun saveAndFlush(entity: VoucherSerial): VoucherSerial {
        return repository.saveAndFlush(entity)
    }

    fun saveWithVoucherId(entity: VoucherSerial, voucherId: UUID): VoucherSerial {
        return repository.save(entity.apply { this.voucherId = voucherId })
    }

    fun getById(serialId: UUID): VoucherSerial {
        return repository.findById(serialId).orElseThrow {
            VoucherSerialNotFoundException(
                "notFound",
                "VoucherSerial not found"
            )
        }
    }

    private fun generateSerial(voucher: Voucher): String {
        return SerialGenerator.generate(voucher.code)
    }

    fun search(search: SearchVoucherSerialRequest, pageable: Pageable): Page<VoucherSerialProjection> {
        return repository.search(search, pageable)
    }

    fun update(request: VoucherSerialFeignRequest): VoucherSerial? {
        val serial = requireNotNull(request.serial) { "serial không tồn tại" }
        val voucherSerial = voucherSerialRepository.findBySerial(serial) ?: return null
        voucherSerial.customerId = request.customerId
        voucherSerial.refDoc = request.refDoc
        voucherSerial.used = true
        voucherSerial.date = request.date
        return voucherSerialRepository.save(voucherSerial)
    }

    private fun isDuplicateKey(ex: Throwable): Boolean {
        var cause: Throwable? = ex
        while (cause != null) {
            if (cause is ConstraintViolationException) {
                return cause.sqlState == "23505"
            }
            cause = cause.cause
        }
        return false
    }

    fun createByVoucherPublish(voucherPublish: VoucherPublish, voucher: Voucher): MutableList<VoucherSerial> {
        val result = mutableListOf<VoucherSerial>()

        val validFrom = voucherPublish.issuedDate ?: LocalDate.now()
        val validTo = validFrom.plusDays(voucher.valid ?: 0)

        val quantity = voucherPublish.quantity?.toInt() ?: 0
        val maxRetry = 5

        repeat(quantity) {
            var attempt = 0

            while (true) {
                try {
                    val serial = saveAndFlush(
                        VoucherSerial(
                            voucherId = voucherPublish.voucherId,
                            serial = generateSerial(voucher),
                            voucherPublishId = voucherPublish.id,
                            used = false,
                            validFrom = validFrom,
                            validTo = validTo,
                            status = VoucherSerialStatus.NEW
                        )
                    )

                    result.add(serial)
                    break
                } catch (ex: DataIntegrityViolationException) {
                    if (isDuplicateKey(ex)) {
                        attempt++
                        if (attempt >= maxRetry) {
                            throw VoucherSerialException(
                                "DUPLICATE_SERIAL",
                                "Không thể sinh mã voucher serial duy nhất sau $maxRetry lần thử"
                            )
                        }
                    } else {
                        throw VoucherSerialException(
                            "SYSTEM_ERROR",
                            "Lỗi hệ thống khi tạo voucher serial",
                            ex
                        )
                    }
                }
            }
        }

        return result
    }

    fun cancelSerialByVoucherId(voucherId: UUID) {
        repository.findAllByVoucherIdAndUsed(voucherId, false).map {
            it.status = VoucherSerialStatus.CANCELED
            it
        }.run {
            voucherSerialRepository.saveAll(this)
        }
    }

    fun deleteSerialByVoucherId(voucherId: UUID) {
        repository.findAllByVoucherIdAndUsed(voucherId, false).map {
            it.id
        }.run {
            voucherSerialRepository.deleteAllById(this)
        }
    }

//    fun getAndUpdate(serial: String?, patientId: UUID?, registerId: UUID?): UUID? {
//        if (serial == null) return null
//        val voucherSerial = voucherSerialRepository.findBySerialAndUsedFalse(serial) ?: return null
//
//        voucherSerial.used = true
//        voucherSerial.customerId = patientId
//        voucherSerial.refDoc = registerId
//        voucherSerialRepository.save(voucherSerial)
//        return voucherSerial.id
//    }

    fun getBySerial(serial: String?): VoucherSerial? {
        if (serial == null) return null
        val voucherSerial = voucherSerialRepository.findBySerialAndUsedFalse(serial) ?: return null
        return voucherSerial
    }

}