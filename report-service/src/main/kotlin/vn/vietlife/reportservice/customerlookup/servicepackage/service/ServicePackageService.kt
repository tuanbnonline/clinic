package vn.vietlife.reportservice.customerlookup.servicepackage.service

import org.springframework.transaction.annotation.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.reportservice.customerlookup.servicepackage.dto.request.ServicePackageSearchRequest
import vn.vietlife.reportservice.customerlookup.servicepackage.dto.response.ServicePackageProjection
import vn.vietlife.reportservice.customerlookup.servicepackage.repository.ServicePackageRepository
import vn.vietlife.reportservice.utils.DateRangeUtils
import vn.vietlife.utils.RequestUtils

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class ServicePackageService(
    val servicePackageRepository: ServicePackageRepository,
    private val requestUtils: RequestUtils,
) {

    fun servicePackageSearch(
        searchModel: ServicePackageSearchRequest,
        pageable: Pageable,
    ): Page<ServicePackageProjection> {
        val (registerDateStart, registerDateEnd) =
            DateRangeUtils.toDateTimeRange(
                searchModel.registerDateStart,
                searchModel.registerDateEnd
            )
        return servicePackageRepository.servicePackageSearch(requestUtils.getSiteId(), registerDateStart, registerDateEnd, searchModel, pageable)
    }

    fun servicePackageExport(search: ServicePackageSearchRequest): ByteArray {
        val result = servicePackageSearch(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "servicePackage.xlsx",
            map,
        )
    }

}
