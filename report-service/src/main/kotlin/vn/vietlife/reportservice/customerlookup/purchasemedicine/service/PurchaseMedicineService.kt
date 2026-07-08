package vn.vietlife.reportservice.customerlookup.purchasemedicine.service

import org.springframework.transaction.annotation.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.reportservice.customerlookup.purchasemedicine.dto.request.PurchaseMedicineSearchRequest
import vn.vietlife.reportservice.customerlookup.purchasemedicine.dto.response.PurchaseMedicineProjection
import vn.vietlife.reportservice.customerlookup.purchasemedicine.repository.PurchaseMedicineRepository
import vn.vietlife.reportservice.utils.DateRangeUtils
import vn.vietlife.utils.RequestUtils

@Service("customerLookupPurchaseMedicineService")
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class PurchaseMedicineService(
    val purchaseMedicineRepository: PurchaseMedicineRepository,
    private val requestUtils: RequestUtils,
) {

    fun purchaseMedicineSearch(
        searchModel: PurchaseMedicineSearchRequest,
        pageable: Pageable,
    ): Page<PurchaseMedicineProjection> {
        val (registerDateStart, registerDateEnd) =
            DateRangeUtils.toDateTimeRange(
                searchModel.registerDateStart,
                searchModel.registerDateEnd
            )
        return purchaseMedicineRepository.purchaseMedicineSearch(requestUtils.getSiteId(), registerDateStart, registerDateEnd, searchModel, pageable)
    }

    fun purchaseMedicineExport(search: PurchaseMedicineSearchRequest): ByteArray {
        val result = purchaseMedicineSearch(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "purchaseMedicine.xlsx",
            map,
        )
    }

//    fun PurchaseMedicineExport(search: PurchaseMedicineSearchRequest): ByteArray {
//        val result = PurchaseMedicineSearch(search, Pageable.unpaged()).content
//        val map = mutableMapOf<String, Any?>(
//            "data" to result
//        )
//        val mapper: (Any) -> Map<String, Any?> = { item ->
//            val PurchaseMedicine = item as PurchaseMedicineProjection
//            mapOf(
//                "registerCode"       to PurchaseMedicine.getRegisterCode(),
//                "serviceName"        to PurchaseMedicine.getServiceName(),
//                "priceTypeName"      to PurchaseMedicine.getPriceTypeName(),
//                "isCombo"            to PurchaseMedicine.getIsCombo(),
//                "feePriceBase"       to PurchaseMedicine.getFeePriceBase(),
//                "quantity"           to PurchaseMedicine.getQuantity(),
//                "feeTotalRevenue"    to PurchaseMedicine.getFeeTotalRevenue(),
//                "feeDiscount"        to PurchaseMedicine.getFeeDiscount(),
//                "feeTotalAmount"     to PurchaseMedicine.getFeeTotalAmount(),
//                "feeInsuranceAmount" to PurchaseMedicine.getFeeInsuranceAmount(),
//                "feePaid"            to PurchaseMedicine.getFeePaid(),
//                "feeStatus"          to PurchaseMedicine.getFeeStatus(),
//            )
//        }
//        return ExcelExporter.exportGroupedExcel(
//            "PurchaseMedicine.xlsx",
//            map,
//            "registerCode",
//            listOf(
//                "feeDiscount",
//                "feeInsuranceAmount",
//                "quantity",
//                "feeTotalRevenue",
//                "feeTotalAmount",
//                "feePriceBase",
//                "feePaid",
//            ),
//            mapper
//        )
//    }

}
