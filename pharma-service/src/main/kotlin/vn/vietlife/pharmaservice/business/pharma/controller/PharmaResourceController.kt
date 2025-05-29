package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchPharmaResource
import vn.vietlife.pharmaservice.business.pharma.service.PharmaResourceService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/resources")
class PharmaResourceController(
    private val pharmaResourceService: PharmaResourceService
) {

    @GetMapping
    fun search(
        searchPharmaResource: SearchPharmaResource,
        pageable: Pageable
    ): BaseResponse {
        return BaseResponse(pharmaResourceService.search(searchPharmaResource, pageable))
    }


}