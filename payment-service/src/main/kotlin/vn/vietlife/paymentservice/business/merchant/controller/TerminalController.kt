package vn.vietlife.paymentservice.business.merchant.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.merchant.dto.request.SearchTerminal
import vn.vietlife.paymentservice.business.merchant.service.TerminalService
import vn.vietlife.paymentservice.integration.mb.dto.request.MBSyncTerminalNonOTPFeignRequest
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/terminal")
class TerminalController(
    private val terminalService: TerminalService,
) {

    @PostMapping
    fun createTerminal(@RequestBody request: MBSyncTerminalNonOTPFeignRequest) = BaseResponse(
        terminalService.createTerminal(request = request),
    )

    @PutMapping("/{terminalId}")
    fun updateTerminal(@PathVariable terminalId: String, @RequestBody request: MBSyncTerminalNonOTPFeignRequest) =
        BaseResponse(terminalService.updateTerminal(terminalId = terminalId, request = request))

    @GetMapping("/sync-to-his")
    fun syncTerminalToHis() = BaseResponse(terminalService.syncTerminalToHis())

    @GetMapping
    fun searTerminal(searchTerminal: SearchTerminal, pageable: Pageable) =
        BaseResponse(terminalService.search(searchTerminal, pageable))

}