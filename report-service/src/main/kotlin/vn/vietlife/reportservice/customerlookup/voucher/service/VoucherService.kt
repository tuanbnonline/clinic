package vn.vietlife.reportservice.customerlookup.voucher.service

import org.springframework.transaction.annotation.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.reportservice.customerlookup.voucher.dto.request.VoucherSearchRequest
import vn.vietlife.reportservice.customerlookup.voucher.dto.response.VoucherProjection
import vn.vietlife.reportservice.customerlookup.voucher.repository.VoucherRepository
import vn.vietlife.reportservice.utils.DateRangeUtils
import vn.vietlife.utils.RequestUtils

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class VoucherService(
    val voucherRepository: VoucherRepository,
    private val requestUtils: RequestUtils,
) {

    fun voucherSearch(
        searchModel: VoucherSearchRequest,
        pageable: Pageable,
    ): Page<VoucherProjection> {
        val (registerDateStart, registerDateEnd) =
            DateRangeUtils.toDateTimeRange(
                searchModel.registerDateStart,
                searchModel.registerDateEnd
            )
        return voucherRepository.voucherSearch(requestUtils.getSiteId(), registerDateStart, registerDateEnd, searchModel, pageable)
    }

    fun voucherExport(search: VoucherSearchRequest): ByteArray {
        val result = voucherSearch(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "voucher.xlsx",
            map,
        )
    }

}
