package vn.vietlife.adminservice.business.category.dto.request

import org.jetbrains.annotations.NotNull
import java.math.BigDecimal
import java.util.*

data class ServicePriceDetailRequestV3(
    @field:NotNull
    var cspId: UUID,
    var modifiedServicePrices: List<ServicePriceItem> = emptyList(),
    var newServicePrices: List<ServicePriceItem> = emptyList(),
    var deleteServiceIds: List<UUID> = emptyList(),
) {
    data class ServicePriceItem(
        var serviceId: UUID,
        var price: BigDecimal,
    )
}
