package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.cloud.openfeign.SpringQueryMap
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import vn.vietlife.utils.feign.dto.CategoryFeignResponseDTO
import vn.vietlife.utils.feign.dto.request.CategorySearchModel
import vn.vietlife.utils.payload.FeignResponsePage

@FeignClient(name = "admin-service")
interface AdminClient {

    @GetMapping("/api/v1/category/search")
    fun search(
        @SpringQueryMap searchModel: CategorySearchModel,
        pageable: Pageable
    ): FeignResponsePage<CategoryFeignResponseDTO>
}