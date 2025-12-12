package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.pharma.dto.request.FeePharmaSearchModel
import vn.vietlife.pharmaservice.business.pharma.service.FeePharmaService
import vn.vietlife.utils.payload.BaseResponse
import java.time.LocalDate
import java.util.*

@RestController
@RequestMapping("/api/v1/fee-pharma")
class FeePharmaController(
    private val feePharmaService: FeePharmaService,
) {

    @GetMapping("")
    fun search(
        searchModel: FeePharmaSearchModel,
        pageable: Pageable
    ) = BaseResponse(feePharmaService.search(searchModel, pageable))

    @GetMapping("by-status-and-fee-date")
    fun getAllFeeCompleteByFeeStatusAndFeeDate(
        @RequestParam feeStatus: Int?,
        @RequestParam feeDate: LocalDate?
    ) = BaseResponse(feePharmaService.getAllFeeCompleteByFeeStatusAndFeeDate(feeStatus, feeDate))

    @GetMapping("by-ids")
    fun getAllByIds(
        @RequestParam ids: MutableCollection<UUID>
    ) = BaseResponse(feePharmaService.getAllByIds(ids))
}