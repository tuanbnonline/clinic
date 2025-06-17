package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.request.feign.VoucherSerialFeignRequest
import vn.vietlife.customerservice.business.promotion.service.VoucherSerialService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse


@RestController
@RequestMapping("$ENDPOINT_PREFIX/voucher-serials")
class VoucherSerialController(
    private val voucherSerialService: VoucherSerialService,
) {


    @GetMapping
    fun search(search: SearchVoucherSerialRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(voucherSerialService.search(search, pageable))
    }

//    @PutMapping("/{code}")
//    fun update(@RequestBody request: VoucherSerialFeignRequest): BaseResponse {
//        return BaseResponse(voucherSerialService.update(code, request))
//    }

}