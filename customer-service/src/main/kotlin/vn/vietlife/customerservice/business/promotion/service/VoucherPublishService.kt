package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherPublishRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherPublishProjection
import vn.vietlife.customerservice.business.promotion.entity.Voucher
import vn.vietlife.customerservice.business.promotion.entity.VoucherPublish
import vn.vietlife.customerservice.business.promotion.repository.VoucherPublishRepository
import java.util.*

@Service
@Transactional
class VoucherPublishService(
    private val voucherPublishRepository: VoucherPublishRepository,
    private val voucherSerialService: VoucherSerialService,
) {
    fun publish(request: VoucherPublishRequest, voucher: Voucher): VoucherPublish {
        val currentVersion = voucherPublishRepository.getCurrentVersionByVoucherId(request)
        val voucherPublish = voucherPublishRepository.save(
            VoucherPublish(
                voucherId = request.voucherId,
                quantity = request.quantity,
                docNum = request.docNum,
                issuedDate = request.issuedDate,
                version = currentVersion + 1
            )
        )
        voucherSerialService.createByVoucherPublish(voucherPublish, voucher)

        return voucherPublish
    }

    fun getAllByVoucherId(voucherId: UUID): List<VoucherPublishProjection> {
        return voucherPublishRepository.findAllByVoucherId(voucherId = voucherId)
    }
}