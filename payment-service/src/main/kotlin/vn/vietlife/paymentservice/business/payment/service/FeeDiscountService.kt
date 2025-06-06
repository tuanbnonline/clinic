package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.FeeDiscountRequestDTO
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscount
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscountDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountRepository
import vn.vietlife.paymentservice.business.payment.repository.PaymentWaitingRepository
import java.sql.Timestamp
import java.time.Instant
import java.time.LocalDateTime

@Service
class FeeDiscountService(
    private val feeDiscountRepository: FeeDiscountRepository,
    private val feeDiscountDetailRepository: FeeDiscountDetailRepository,
    private val paymentWaitingRepository: PaymentWaitingRepository,
    private val modelMapper: ModelMapper
) {
    fun createFeeDiscount(dto: FeeDiscountRequestDTO?): HmsFeeDiscount {
        val patient = paymentWaitingRepository.findInforPatientByCustomerCode(dto?.customerCode)
        val hmsFeeDiscount = HmsFeeDiscount().apply {
            id = null
            patientId = patient.id
            employeeId = null //sau này lấy theo auth
            siteId = null //sau này lấy theo auth
            discountRef = null //sau này search theo discountRefNo - số tham chiếu
            discountNo = null //lấy random theo yêu cầu
            feeReturnTime = Timestamp.from(Instant.now()) as LocalDateTime?
            modelMapper.map(dto, this)
        }
        feeDiscountRepository.save(hmsFeeDiscount)

        val hmsFeeDiscountDetail = HmsFeeDiscountDetail().apply {
            id = null
            discountId = hmsFeeDiscount.id
            discountNo = hmsFeeDiscount.discountNo
            discountItem = null // id dịch vụ được miễn giảm nếu giảm theo đầu dịch vụ (check đoạn này để insert)
            discount = if (dto?.amount != null) dto.amount else null
            costBefore = 0 // check theo tổng hay theo dịch vụ
            costAfter = if (dto?.amount != null) (0 - dto.amount) else null
        }
        feeDiscountDetailRepository.save(hmsFeeDiscountDetail)

        return hmsFeeDiscount
    }
}