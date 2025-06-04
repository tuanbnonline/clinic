package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.cloud.openfeign.SpringQueryMap
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import vn.vietlife.utils.feign.dto.request.CategorySearchModel
import vn.vietlife.utils.feign.dto.response.AdministrativeDivisionResponse
import vn.vietlife.utils.feign.dto.response.CategoryFeignResponseDTO
import vn.vietlife.utils.feign.dto.response.ServiceComboDetailFeignResponse
import vn.vietlife.utils.payload.FeignResponse
import vn.vietlife.utils.payload.FeignResponsePage

@FeignClient(name = "admin-service")
interface AdminClient {

    @GetMapping("/api/v1/category/search")
    fun search(
        @SpringQueryMap searchModel: CategorySearchModel,
        pageable: Pageable
    ): FeignResponsePage<CategoryFeignResponseDTO>

    @GetMapping("api/v1/administrative-division/{id}")
    fun getAdministrativeDivisionsById(@PathVariable id: Long): FeignResponse<AdministrativeDivisionResponse>

    @GetMapping("/api/v1/service-combo/{serviceComboId}/details")
    fun getServiceComboDetailByComboId(@PathVariable serviceComboId: Long): FeignResponse<List<ServiceComboDetailFeignResponse>>
}