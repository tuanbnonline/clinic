package vn.vietlife.pharmaservice.business.pharma.service

import io.reactivex.rxjava3.internal.util.QueueDrainHelper.request
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.pharmaservice.business.pharma.dto.request.CanBookRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.satellitepharmacy.SatellitePharmacySearch
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.DeclinedSatellitePharmacy
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.DispenseSatellitePharmacy
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PendingSatellitePharmacy
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import vn.vietlife.pharmaservice.business.pharma.exception.StorageStockBookingException
import vn.vietlife.pharmaservice.business.pharma.repository.SatellitePharmacyRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentPresRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockBookingRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.number.mulMC
import java.math.BigDecimal
import java.util.UUID
import kotlin.collections.forEach

@Service
class SatellitePharmacyService(
    private val satellitePharmacyRepository: SatellitePharmacyRepository,
    requestUtils: RequestUtils,
    modelMapper: ModelMapper,
    stockDocumentRepository: StockDocumentRepository,
    outpatientClient: OutpatientClient,
    jpaUtils: JpaUtils,
    stockDocumentDetailService: StockDocumentDetailService,
    i18n: I18n,
    private val bookingService: StorageStockBookingService,
    private val storageStockBookingRepository: StorageStockBookingRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val stockPresService: StockPresService,
    private val stockDocumentPatientService: StockDocumentPatientService,
    private val stockDocumentPresRepository: StockDocumentPresRepository,
) : StockDocumentService(
    stockDocumentRepository = stockDocumentRepository,
    modelMapper = modelMapper,
    outpatientClient = outpatientClient,
    requestUtils = requestUtils,
    jpaUtils = jpaUtils,
    stockDocumentDetailService = stockDocumentDetailService,
    i18n = i18n
) {
    //Bán lẻ
    private final val stockDocPurposeCodeBL = StockDocPurpose.XBLNT

    //Ngoại trú
    private final val stockDocPurposeCodeBNNT = StockDocPurpose.XBBNNT


    fun pendingPres(search: SatellitePharmacySearch, pageable: Pageable): Page<PendingSatellitePharmacy> {
        //Co 2 nguon chinh la don thuoc bac si trong khu vuc va don thuoc cua chinh kho y
        return satellitePharmacyRepository.getPendingSatellitePharmacy(search.apply {
            storageId = requestUtils.getStorageId()!!
            siteId = requestUtils.getSiteId()
            purposeIds = getPurposeIdsByCodes(
                stockDocPurposeCodeBL, stockDocPurposeCodeBNNT
            )
        }, pageable)
    }

    @Transactional
    fun createByPres(presCode: String, allowInsufficientStock: Boolean = true): Boolean {
        val pres = outpatientClient.getDetailByCode(presCode).takeIf {
            it.status == HttpStatus.OK.value()
        }?.data ?: throw FeignException("cannotRetrievePresDetail", "Không thể lấy được thông tin đơn thuốc")
        //Ktra xem co book duoc khong
        if (pres.details.isNullOrEmpty()) return false
        if (!allowInsufficientStock) {
            pres.details!!.map {
                CanBookRequest(
                    pharmaId = it.itemId!!,
                    quantity = it.totalQty!!.toDouble(),
                )
            }.also {
                val details = bookingService.canBookManyDetail(
                    it,
                    pres.storageId!!
                )
                if (details.isNotEmpty()) {
                    throw StorageStockBookingException(
                        "canBookAllPharma",
                        "Không thể chiếm tồn cho toàn bộ dược",
                        data = details
                    )
                }
            }
        }

        val stockDocument = save(
            StockDocument(
                code = generateCodeByPurpose(stockDocPurposeCodeBNNT),
                purposeId = getPurposeIdByCode(stockDocPurposeCodeBNNT),
                storageOutId = requestUtils.getStorageId()!!,
                isReceived = true,

                )
        )
        stockDocumentPresRepository.save(
            StockDocumentPres(
                psdId = stockDocument.id!!,
                prescriptionId = pres.id,
                doctorId = pres.exam?.doctorId,
                registerId = pres.exam?.registerId,
                patientId = pres.exam?.patientId,
                examId = pres.exam?.id,
            )
        )

        pres.details!!.forEach { presDetail ->
            //Phan lo tung duoc
            val distributed = bookingService.distributeBatchByPharmaIdAndStorageId(
                pharmaId = presDetail.itemId!!,
                storageId = pres.storageId!!,
                quantity = presDetail.totalQty!!.toDouble(),
                ignoreBooking = false,
                allowInsufficientStock = allowInsufficientStock,
                allowEmptyBatch = true,
            )
            //Book -> luu lai
            distributed.forEach {
                bookingService.booking(
                    storageId = it.storageId,
                    pharmaId = it.pharmaId,
                    batchNumber = it.batchNumber,
                    bookingValue = it.quantity!!,
                )
                val psdDetail =
                    stockDocumentDetailRepository.save(it.toStockDocumentDetail(stockDocument.id!!, presDetail.id))
                stockDocumentPatientService.create(
                    psdDetail.toStockDocumentPatient().apply {
                        psdDetailId = psdDetail.id
                        quantity = psdDetail.quantity
                        unitId = presDetail.unitSell
                        unitUse = presDetail.unitUse
                        guideUserText = presDetail.guideUseText
                        note = presDetail.note
                        morningDosageFrequencyId = presDetail.morningDosageFrequencyId
                        morningQtyPerDosage = presDetail.morningQtyPerDosage?.toDouble()
                        noonDosageFrequencyId = presDetail.noonDosageFrequencyId
                        noonQtyPerDosage = presDetail.noonQtyPerDosage?.toDouble()
                        eveningDosageFrequencyId = presDetail.eveningDosageFrequencyId
                        eveningQtyPerDosage = presDetail.eveningQtyPerDosage?.toDouble()
                        routeId = presDetail.routeId
                        totalPayment = presDetail.priceSell?.mulMC(BigDecimal.valueOf(quantity ?: 0.0))
                    })

                stockPresService.updateTotalPaymentStockDocument(stockDocument.id!!)
            }
        }

        return true
    }

}