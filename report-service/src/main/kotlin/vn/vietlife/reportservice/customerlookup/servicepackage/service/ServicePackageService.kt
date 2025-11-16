package vn.vietlife.reportservice.customerlookup.servicepackage.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.reportservice.customerlookup.servicepackage.dto.request.ServicePackageSearchRequest
import vn.vietlife.reportservice.customerlookup.servicepackage.dto.response.ServicePackageProjection
import vn.vietlife.reportservice.customerlookup.servicepackage.repository.ServicePackageRepository

@Service
class ServicePackageService(
    val servicePackageRepository: ServicePackageRepository,
) {

    fun servicePackageSearch(
        searchModel: ServicePackageSearchRequest,
        pageable: Pageable,
    ): Page<ServicePackageProjection> {
        return servicePackageRepository.servicePackageSearch(searchModel, pageable)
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
