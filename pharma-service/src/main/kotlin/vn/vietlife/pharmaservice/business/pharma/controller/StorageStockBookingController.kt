package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.pharma.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.service.StorageStockBookingService

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-bookings")
class StorageStockBookingController(
    private val storageStockBookingService: StorageStockBookingService
) {

//    @PostMapping
//    fun create(@RequestBody entity: StorageStockBookingRequestDTO): BaseResponse {
//        return BaseResponse(storageStockBookingService.createBooking(entity))
//    }


}