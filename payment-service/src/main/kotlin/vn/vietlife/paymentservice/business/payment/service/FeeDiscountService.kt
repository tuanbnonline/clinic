package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.DiscountSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.FeeDiscountRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.request.discount.DiscountRequest
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountResponseDTO
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountSearchDataModel
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterPolicyResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceDTO
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscount
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscountDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.CustomerClient
import vn.vietlife.utils.feign.dto.response.feign.VoucherSerialFeignResponse
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@Service
class FeeDiscountService(
    private val feeDiscountRepository: FeeDiscountRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val feeDiscountDetailRepository: FeeDiscountDetailRepository,
    private val modelMapper: ModelMapper,
    private val customerClient: CustomerClient,
    private val requestUtils: RequestUtils,
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createFeeDiscount(dto: FeeDiscountRequestDTO?): HmsFeeDiscount {
        try {
            val siteCode = "PD.AA"
            val tableName = "hms_fee_discount"
            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            val totalAmount =
                feeDiscountRepository.getTotalAmountByRegisterIdAndPatientId(dto?.registerId, dto?.patientId)
            val hmsFeeDiscount = HmsFeeDiscount().apply {
                id = null
                modelMapper.map(dto, this)
                patientId = dto?.patientId
                registerId = dto?.registerId
                payId = null
                employeeId = requestUtils.getUserId()
                siteId = requestUtils.getSiteId()
                discountRef = dto?.discountRef
                discountRefNo = dto?.discountRefNo
                discountNo = code  // sau này chỗ AA trong code lấy theo site của nvien
                feeDiscountTime = LocalDateTime.now()
            }

            feeDiscountRepository.save(hmsFeeDiscount)

            if (hmsFeeDiscount.id != null) {
                val discountBigDecimal = dto?.discountAmount ?: BigDecimal.ZERO
                val costAfterBigDecimal = totalAmount.subtract(discountBigDecimal)

                val hmsFeeDiscountDetail = HmsFeeDiscountDetail().apply {
                    id = null
                    discountId = hmsFeeDiscount.id
                    discountNo = hmsFeeDiscount.discountNo
                    discountItem = null
                    discount = discountBigDecimal
                    costBefore = totalAmount
                    costAfter = costAfterBigDecimal
                }

                feeDiscountDetailRepository.save(hmsFeeDiscountDetail)
            }

            //TODO: Học check lại, lấy theo danh mục động
            if ((dto?.discountReason != null) && dto.discountRef != null) {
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

    fun getLstFeeDiscountByRegisterId(
        registerId: UUID,
        isPayment: Boolean,
        pageable: Pageable
    ): Page<FeeDiscountResponseDTO> {
        return feeDiscountRepository.getLstFeeDiscountByRegisterId(registerId, isPayment, pageable)
    }

    fun getLstRegisterServiceByRegisterId(registerId: UUID): List<RegisterServiceDTO> {
        return feeDiscountRepository.getLstRegisterServiceByRegisterId(registerId)
    }

    @Transactional
    fun saveLstFeeDiscount(request: DiscountRequest?): Long {
        try {
            val siteCode = "PD.AA"
            val tableName = "hms_fee_discount"
            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            if (request != null) {
                val feeDiscount = HmsFeeDiscount().apply {
                    id = null
                    employeeId = requestUtils.getUserId()
                    siteId = requestUtils.getSiteId()
                    discountRef = request.discountDTO?.discountRef
                    discountRefNo = request.discountDTO?.discountRefNo
                    discountNo = code
                    feeDiscountTime = LocalDateTime.now()
                    discountTotal = request.discountDTO?.discountAmount
                    discountMethod = request.discountDTO?.discountMethod
                    discountReason = request.discountDTO?.discountReason
                    discountType = request.discountDTO?.discountType
                    description = request.discountDTO?.description
                    patientId = request.discountDTO?.patientId
                    registerId = request.discountDTO?.registerId
                }

                feeDiscountRepository.save(feeDiscount)

                if (feeDiscount.id != null && !request.lstServiceDTO.isNullOrEmpty()) {
                    val discountDetails = request.lstServiceDTO.map { dto ->
                        HmsFeeDiscountDetail().apply {
                            id = null
                            discountId = feeDiscount.id
                            discountNo = feeDiscount.discountNo
                            discountItem = dto.registerServiceId
                            discount = dto.discountAmount?.let { BigDecimal.valueOf(it) }
                            costBefore = dto.intoMoney?.let { BigDecimal.valueOf(it) }
                            costAfter = dto.realRevenue?.let { BigDecimal.valueOf(it) }
                        }
                    }
                    feeDiscountDetailRepository.saveAll(discountDetails)

                }

                //TODO: Học check lại, lấy theo danh mục động
                if ((request.discountDTO?.discountReason != null) && request.discountDTO.discountRef != null) {
                    val mapped = VoucherSerialFeignResponse(
                        id = request.discountDTO.discountRef,
                        used = true,
                        refDoc = request.discountDTO.registerId,
                        customerId = request.discountDTO.patientId,
                        date = LocalDateTime.now(),
                    )

                    customerClient.updateVoucherSerial(mapped)
                }
            }

            return 1;
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu miễn giảm theo hình thức tỷ lệ: ", e)
            throw e
        }
    }
//    @Transactional
//    fun saveLstFeeDiscount(lstDTO: List<RegisterServiceRequestDTO>?): Long {
//        try {
//            val siteCode = "PD.AA"
//            val tableName = "hms_fee_discount"
//            val code = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
//            if (!lstDTO.isNullOrEmpty()) {
//                val feeDiscountList = lstDTO.map { dto ->
//                    val entity = HmsFeeDiscount().apply {
//                        id = null
//                        employeeId = null
//                        siteId = null
//                        discountRef = dto.discountRef
//                        discountRefNo = dto.discountRefNo
//                        discountNo = code
//                        feeReturnTime = LocalDateTime.now()
//                        discountTotal = dto.discountAmount?.let { BigDecimal.valueOf(it) }
//                    }
//                    modelMapper.map(dto, entity)
//                    entity
//                }
//
//                val savedFeeDiscounts = feeDiscountRepository.saveAll(feeDiscountList)
//
//                val feeDiscountDetailList =
//                    savedFeeDiscounts.mapIndexed<HmsFeeDiscount, HmsFeeDiscountDetail> { index, saved ->
//                        val dto = lstDTO[index]
//                        val discountAmount = dto.discountAmount?.let { BigDecimal.valueOf(it) } ?: BigDecimal.ZERO
//
//                        HmsFeeDiscountDetail().apply {
//                            id = null
//                            discountId = saved.id
//                            discountNo = saved.discountNo
//                            discountItem = dto.registerServiceId
//                            discount = discountAmount
//                            costBefore = dto.intoMoney?.let { BigDecimal.valueOf(it) } ?: BigDecimal.ZERO
//                            costAfter = dto.realRevenue?.let { BigDecimal.valueOf(it) } ?: BigDecimal.ZERO
//                        }
//                    }
//
//                feeDiscountDetailRepository.saveAll(feeDiscountDetailList)
//            }
//
//            return 1;
//        } catch (e: Exception) {
//            logger.error("Lỗi khi tạo phiếu miễn giảm theo hình thức tỷ lệ: ", e)
//            throw e
//        }
//    }

    fun getLstRegisterPolicyByRegisterId(registerId: UUID): List<RegisterPolicyResponse> {
        return feeDiscountRepository.getLstRegisterPolicyByRegisterId(registerId)
    }

    fun search(search: DiscountSearchModel?, pageable: Pageable): Page<FeeDiscountSearchDataModel> {
        return feeDiscountRepository.search(search, pageable)
    }

}