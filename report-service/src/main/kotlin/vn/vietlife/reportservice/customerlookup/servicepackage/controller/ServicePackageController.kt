package vn.vietlife.reportservice.customerlookup.servicepackage.controller

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.customerlookup.servicepackage.dto.request.ServicePackageSearchRequest
import vn.vietlife.reportservice.customerlookup.servicepackage.service.ServicePackageService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/report/customer/lookup/service-package")
class ServicePackageController(val servicePackageService: ServicePackageService) {

    @GetMapping()
    fun servicePackageSearch(searchModel: ServicePackageSearchRequest, pageable: Pageable) =
        BaseResponse(servicePackageService.servicePackageSearch(searchModel.normalize(), pageable))

    @GetMapping("/export")
    fun servicePackageExport(
        searchModel: ServicePackageSearchRequest,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(servicePackageService.servicePackageExport(searchModel.normalize())))
    }
}