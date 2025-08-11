package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.SearchActiveIngredientRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.ActiveIngredientService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/active-ingredients")
class ActiveIngredientController(
    private val activeIngredientService: ActiveIngredientService
) {

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(activeIngredientService.findById(id))
    }

    @GetMapping("/search")
    fun search(request: SearchActiveIngredientRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(activeIngredientService.search(request, pageable))
    }
}