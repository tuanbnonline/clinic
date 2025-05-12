package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.pharma.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.StorageStockBookingRequestDTO
import vn.vietlife.pharmaservice.business.pharma.service.StorageStockBookingService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-booking")
class StorageStockBookingController(
    private val storageStockBookingService: StorageStockBookingService
) {

    @PostMapping
    fun create(@RequestBody entity: StorageStockBookingRequestDTO): BaseResponse {
        return BaseResponse(storageStockBookingService.createBooking(entity))
    }


}