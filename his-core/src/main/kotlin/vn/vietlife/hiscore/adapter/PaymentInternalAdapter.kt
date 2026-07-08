package vn.vietlife.hiscore.adapter

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Component
import vn.vietlife.api.internal.PaymentInternalApi
import vn.vietlife.paymentservice.business.payment.controller.DiscountController
import vn.vietlife.paymentservice.business.payment.dto.request.discount.DiscountRequest
import vn.vietlife.utils.feign.dto.request.FeeDiscountRequest
import vn.vietlife.utils.feign.dto.request.payment.DeleteByRegisterPolicy
import vn.vietlife.utils.payload.FeignResponse

/**
 * Adapter local thay PaymentClient (Feign) cho module outpatient trong his-core.
 */
@Component
class PaymentInternalAdapter(
    private val discountController: DiscountController,
    private val objectMapper: ObjectMapper,
) : PaymentInternalApi {

    override fun deleteByDiscountRefIdNotAndRegisterId(request: DeleteByRegisterPolicy): FeignResponse<Any> {
        val response = discountController.deleteByDiscountRefIdNotAndRegisterId(request)
        return FeignResponse(status = response.status, code = response.code, message = response.message, data = response.data)
    }

    override fun saveFeeDiscounts(request: List<FeeDiscountRequest>): FeignResponse<Void> {
        val converted = objectMapper.convertValue(request, object : TypeReference<List<DiscountRequest>>() {})
        discountController.saveFeeDiscounts(converted)
        return FeignResponse()
    }
}
