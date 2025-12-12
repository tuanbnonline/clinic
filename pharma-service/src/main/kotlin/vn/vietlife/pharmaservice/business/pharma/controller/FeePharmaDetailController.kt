package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.pharma.service.FeePharmaDetailService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/fee-pharma-detail")
class FeePharmaDetailController(
    private val feePharmaDetailService: FeePharmaDetailService,
) {

    @GetMapping("by-fee-pharma-ids")
    fun getAllByFeePharmaIdsIn(
        @RequestParam ids: List<UUID>, pageable: Pageable
    ) = BaseResponse(feePharmaDetailService.getAllByFeePharmaIdsIn(ids, pageable))
}