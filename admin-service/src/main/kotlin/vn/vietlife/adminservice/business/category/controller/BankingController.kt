package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.service.impl.BankService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/banking")
class BankingController(
    private val bankingService: BankService,
) {

    @GetMapping
    fun search(search: SearchModel, pageable: Pageable) = BaseResponse(
        bankingService.search(search, pageable)
    )

}