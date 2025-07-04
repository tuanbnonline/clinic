package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.DiscountSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.FeeDiscountRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterServiceRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountResponseDTO
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountSearchDataModel
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterPolicyResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceDTO
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscount
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscountDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountRepository
import vn.vietlife.utils.feign.CustomerClient
import vn.vietlife.utils.feign.dto.response.feign.VoucherSerialFeignResponse
import java.math.BigDecimal
import java.time.LocalDateTime

@Service
class FeeDiscountService(
    private val feeDiscountRepository: FeeDiscountRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val feeDiscountDetailRepository: FeeDiscountDetailRepository,
    private val modelMapper: ModelMapper,
    private val customerClient: CustomerClient,
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createFeeDiscount(dto: FeeDiscountRequestDTO?): HmsFeeDiscount {
        try {
            val siteCode = "PD.AA"
            val tableName = "hms_fee_discount"
            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)

            val hmsFeeDiscount = HmsFeeDiscount().apply {
                id = null
                modelMapper.map(dto, this)
                registerId = dto?.registerId
                employeeId = null // sau này lấy theo auth
                siteId = null     // sau này lấy theo auth
                discountRef = dto?.discountRef
                discountRefNo = dto?.discountRefNo
                discountNo = code  // sau này chỗ AA trong code lấy theo site của nvien
                feeReturnTime = LocalDateTime.now()
            }

            feeDiscountRepository.save(hmsFeeDiscount)

            if (hmsFeeDiscount.id != null) {
                val hmsFeeDiscountDetail = HmsFeeDiscountDetail().apply {
                    id = null
                    discountId = hmsFeeDiscount.id
                    discountNo = hmsFeeDiscount.discountNo
                    discountItem = null
                    discount = dto?.amount?.let { BigDecimal.valueOf(it) }
                    costBefore = BigDecimal.valueOf(0)
                    costAfter = BigDecimal.valueOf(0) - dto?.amount?.let { BigDecimal.valueOf(it) } as BigDecimal
                }
                feeDiscountDetailRepository.save(hmsFeeDiscountDetail)


            }
            if ((dto?.discountReason?.toIntOrNull() == 1) && dto.discountRef != null) {
                val mapped = VoucherSerialFeignResponse(
                    id = dto.discountRef,
                    used = true,
                    refDoc = dto.registerId,
                    customerId = dto.patientId,
                    date = LocalDateTime.now(),
                )

                customerClient.updateVoucherSerial(mapped)
            }

            return hmsFeeDiscount
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu miễn giảm theo hình thức giá trị: ", e)
            throw e
        }
    }

    fun getLstFeeDiscountByRegisterId(registerId: Long, pageable: Pageable): Page<FeeDiscountResponseDTO> {
        return feeDiscountDetailRepository.getLstFeeDiscountByRegisterId(registerId, pageable)
    }

    fun getLstRegisterServiceByRegisterId(registerId: Long): List<RegisterServiceDTO> {
        return feeDiscountRepository.getLstRegisterServiceByRegisterId(registerId)
    }

    @Transactional
    fun saveLstFeeDiscount(lstDTO: List<RegisterServiceRequestDTO>?): Long {
        try {
            val siteCode = "PD.AA"
            val tableName = "hms_fee_discount"
            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            if (!lstDTO.isNullOrEmpty()) {
                val feeDiscountList = lstDTO.map { dto ->
                    val entity = HmsFeeDiscount().apply {
                        id = null
                        employeeId = null // TODO
                        siteId = null     // TODO
                        discountRef = dto.discountRef
                        discountRefNo = dto.discountRefNo
                        discountNo = code
                        feeReturnTime = LocalDateTime.now()
                        discountTotal = dto.discountAmount?.let { BigDecimal.valueOf(it) }
                    }
                    modelMapper.map(dto, entity)
                    entity
                }

                val savedFeeDiscounts = feeDiscountRepository.saveAll(feeDiscountList)

                val feeDiscountDetailList =
                    savedFeeDiscounts.mapIndexed<HmsFeeDiscount, HmsFeeDiscountDetail> { index, saved ->
                        val dto = lstDTO[index]
                        val discountAmount = dto.discountAmount?.let { BigDecimal.valueOf(it) } ?: BigDecimal.ZERO

                        HmsFeeDiscountDetail().apply {
                            id = null
                            discountId = saved.id
                            discountNo = saved.discountNo
                            discountItem = dto.registerServiceId
                            discount = discountAmount
                            costBefore = dto.intoMoney?.let { BigDecimal.valueOf(it) } ?: BigDecimal.ZERO
                            costAfter = dto.realRevenue?.let { BigDecimal.valueOf(it) } ?: BigDecimal.ZERO
                        }
                    }

                feeDiscountDetailRepository.saveAll(feeDiscountDetailList)
            }

            return 1;
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu miễn giảm theo hình thức tỷ lệ: ", e)
            throw e
        }
    }

    fun getLstRegisterPolicyByRegisterId(registerId: Long): List<RegisterPolicyResponse> {
        return feeDiscountRepository.getLstRegisterPolicyByRegisterId(registerId)
    }

    fun search(search: DiscountSearchModel?, pageable: Pageable): Page<FeeDiscountSearchDataModel> {
        return feeDiscountRepository.search(search, pageable)
    }

}