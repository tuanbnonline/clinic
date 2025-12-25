package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.feign.VoucherSerialFeignRequest
import vn.vietlife.customerservice.business.promotion.service.VoucherSerialService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/voucher-serials")
class VoucherSerialController(
    private val voucherSerialService: VoucherSerialService,
) {
    @GetMapping
    fun search(search: SearchVoucherSerialRequest, pageable: Pageable) =
        BaseResponse(voucherSerialService.search(search, pageable))

    @PutMapping("/update")
    fun update(@RequestBody request: VoucherSerialFeignRequest) = BaseResponse(voucherSerialService.update(request))

//    @PutMapping("/get-and-update")
//    fun getAndUpdate(@RequestParam serial: String?, @RequestParam patientId: UUID?, @RequestParam registerId: UUID?) =
//        BaseResponse(voucherSerialService.getAndUpdate(serial, patientId, registerId))
    @GetMapping("/by-serial")
    fun getAndUpdate(@RequestParam serial: String?) =
        BaseResponse(voucherSerialService.getBySerial(serial))

    @GetMapping("/{id}")
    fun getVoucherSerialById(@PathVariable id: UUID) = BaseResponse(voucherSerialService.getById(id))
}