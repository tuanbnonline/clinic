package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.SearchIcdRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.IcdService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/icds")
class IcdController(
    private val icdService: IcdService,
) {
    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(icdService.findById(id))
    }

    @GetMapping("/search")
    fun search(search: SearchIcdRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(icdService.search(search, pageable))
    }

    @GetMapping("/active")
    fun findActive(keyword: String) = BaseResponse(icdService.findActive(keyword))
}