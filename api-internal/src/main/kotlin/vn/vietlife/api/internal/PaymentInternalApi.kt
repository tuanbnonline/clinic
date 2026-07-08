package vn.vietlife.api.internal

import vn.vietlife.utils.feign.dto.request.FeeDiscountRequest
import vn.vietlife.utils.feign.dto.request.payment.DeleteByRegisterPolicy
import vn.vietlife.utils.payload.FeignResponse

/**
 * Cổng nội bộ module payment — thay thế PaymentClient (Feign) cho các lời gọi
 * trong cùng process his-core. Chữ ký giữ nguyên 1:1 với Feign client.
 */
interface PaymentInternalApi {

    fun deleteByDiscountRefIdNotAndRegisterId(request: DeleteByRegisterPolicy): FeignResponse<Any>

    fun saveFeeDiscounts(request: List<FeeDiscountRequest>): FeignResponse<Void>
}
