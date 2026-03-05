package vn.vietlife.paymentservice.business.payment.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.expense.FeeExpenseRequest
import vn.vietlife.paymentservice.business.payment.dto.request.expense.FeeExpenseSearchModel
import vn.vietlife.paymentservice.business.payment.service.FeeExpenseService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/fee-expense")
class FeeExpenseController(
    val feeExpenseService: FeeExpenseService
) {
    @PostMapping("")
    fun createFeeExpense(
        @RequestBody feeExpenseRequest: FeeExpenseRequest?
    ) = BaseResponse(feeExpenseService.saveFeeExpense(feeExpenseRequest))

    @GetMapping("")
    fun search(
        search: FeeExpenseSearchModel, pageable: Pageable
    ) = BaseResponse(feeExpenseService.search(search, pageable))

    @GetMapping("/export")
    fun export(
        searchModel: FeeExpenseSearchModel,
        response: HttpServletResponse
    ) = BaseResponse(feeExpenseService.exportJdbcStreaming(response, searchModel))
}