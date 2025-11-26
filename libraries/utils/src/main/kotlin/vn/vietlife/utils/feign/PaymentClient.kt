package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.utils.feign.dto.request.payment.DeleteByRegisterPolicy
import vn.vietlife.utils.payload.FeignResponse

@FeignClient(name = "payment-service")
interface PaymentClient {
    @DeleteMapping("/api/v1/fee-discount/delete-by-register-policy")
    fun deleteByDiscountRefIdNotAndRegisterId(@RequestBody request: DeleteByRegisterPolicy): FeignResponse<Any>
}