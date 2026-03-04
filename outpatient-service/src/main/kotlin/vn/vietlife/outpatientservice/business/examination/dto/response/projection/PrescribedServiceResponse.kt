package vn.vietlife.outpatientservice.business.examination.dto.response.projection

import java.math.BigDecimal
import java.util.*

data class PrescribedServiceResponse(
    var registerTotalPrice: BigDecimal? = BigDecimal.ZERO,
    var defaultPriceType: UUID?,
    var prescribedServices: List<PrescribedServicesProjection>
)

interface PrescribedServicesProjection {
    var registerOrderId: UUID?
    var registerOrderNumber: String?
    var registerServiceId: UUID?
    var registerServiceStatus: String?
    var serviceId: UUID?
    var serviceCode: String?
    var serviceName: String?
    var serviceGroupId: UUID?
    var priceTypeId: UUID?
    var price: BigDecimal?
    var quantity: Int?
    var additionalFee: BigDecimal?
    fun getIsCombo(): Boolean?
    var departmentId: UUID?
    var departmentName: String?
    var departmentIds: List<UUID>?
    var prices: String
    var additionalFees: String
    var execute: Boolean?
    var allowCancel: Boolean?
    var requestCancel: Boolean?
    var maxQuantity: Int?
}

interface PrescribedServicesPriceProjection {
    var price: BigDecimal?
    val priceTypeId: UUID?
    val priceId: UUID?
}