package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.AdministrativeDivisionSearchModel
import vn.vietlife.adminservice.business.category.service.AdministrativeDivisionService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/administrative-division")
class AdministrativeDivisionController(
    private val administrativeDivisionService: AdministrativeDivisionService,
) {

    @GetMapping("/search")
    fun search(
        searchModel: AdministrativeDivisionSearchModel,
        pageable: Pageable
    ): BaseResponse {
        return BaseResponse(administrativeDivisionService.search(searchModel, pageable))
    }

    @GetMapping("/{id}")
    fun findById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(administrativeDivisionService.findById(id))
    }
}