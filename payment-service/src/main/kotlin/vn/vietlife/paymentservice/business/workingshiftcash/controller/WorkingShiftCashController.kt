package vn.vietlife.paymentservice.business.workingshiftcash.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.constant.ENDPOINT_PREFIX
import vn.vietlife.paymentservice.business.workingshiftcash.dto.request.CloseWorkingShiftCashRequest
import vn.vietlife.paymentservice.business.workingshiftcash.dto.request.OpenWorkingShiftCashRequest
import vn.vietlife.paymentservice.business.workingshiftcash.dto.request.SearchWorkingShiftCashRequest
import vn.vietlife.paymentservice.business.workingshiftcash.service.WorkingShiftCashService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/working-shift-cash")
class WorkingShiftCashController(
    private val workingShiftCashService: WorkingShiftCashService,
) {

    @GetMapping("/{id}")
    fun detail(@PathVariable id: UUID) =
        BaseResponse(workingShiftCashService.detail(id))

    @GetMapping
    fun search(searchModel: SearchWorkingShiftCashRequest, pageable: Pageable) =
        BaseResponse(workingShiftCashService.search(searchModel.normalize(), pageable))

    @PostMapping
    fun openWorkingShiftCash(@RequestBody openWorkingShiftCashRequest: OpenWorkingShiftCashRequest) =
        BaseResponse(workingShiftCashService.openWorkingShiftCash(openWorkingShiftCashRequest))

    @GetMapping("/{id}/close")
    fun detailClose(@PathVariable id: UUID) =
        BaseResponse(workingShiftCashService.detailClose(id))

    @PutMapping("/{id}")
    fun closeWorkingShiftCash(@PathVariable id: UUID, @RequestBody closeWorkingShiftCashRequest: CloseWorkingShiftCashRequest) =
        BaseResponse(workingShiftCashService.closeWorkingShiftCash(id, closeWorkingShiftCashRequest))

    @GetMapping("/category/{groupCode}")
    fun getWorkingShiftCategory(@PathVariable groupCode: String) =
        BaseResponse(workingShiftCashService.getWorkingShiftCategory(groupCode))

    @GetMapping("/export")
    fun export(
        searchModel: SearchWorkingShiftCashRequest,
        response: HttpServletResponse
    ) = BaseResponse(workingShiftCashService.exportJdbcStreaming(response, searchModel.normalize()))

}