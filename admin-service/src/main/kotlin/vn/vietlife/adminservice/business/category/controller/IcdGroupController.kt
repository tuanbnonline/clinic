package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.SearchIcdGroupRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.IcdGroupService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/icd-group")
class IcdGroupController(
    private val service: IcdGroupService
) {

    @GetMapping("/search")
    fun search(search: SearchIcdGroupRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(service.search(search, pageable))
    }
}