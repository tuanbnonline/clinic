package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.common.AdminClient
import java.util.*

@Component
class PharmaConversionRateHelper(
    private val adminClient: AdminClient,
) {
    data class ConversionKey(
        val pharmaId: UUID,
        val sourceUnit: UUID,
        val destinationUnit: UUID? = null,
        val isRound: Boolean? = true,
    )

    //Nếu destinationUnit == null thì sẽ quy đổi ra đơn vị nhỏ nhất
    fun getConversionRate(
        pharmaId: UUID,
        sourceUnit: UUID,
        destinationUnit: UUID? = null,
        isRound: Boolean = true,
        //Cache để không gọi feign nhiều lần
        cache: MutableMap<ConversionKey, Double> = mutableMapOf(),
    ): Double = cache.getOrPut(
        ConversionKey(pharmaId, sourceUnit, destinationUnit, isRound)
    ) {
        adminClient.getConversionRate(
            pharmaId,
            sourceUnit,
            destinationUnit,
            isRound
        ).let { res ->
            if (res.status == HttpStatus.OK.value()) {
                res.data
                    ?: throw FeignException("feignException", "Không lấy được quy đổi đơn vị")
            } else {
                throw FeignException(
                    "feignException",
                    "Không lấy được quy đổi đơn vị"
                )
            }
        }
    }
}