package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

interface RegisterOrderHistoryProjection {
    val registerOrderId: UUID?
    val registerOrderNumber: String?
    val serviceGroupId: UUID?
    val serviceGroupName: String?
    val serviceAt: LocalDateTime?
    val registerOrderCreatedBy: UUID?
    val registerOrderCreatedByName: String?
    val registerOrderCreatedAt: LocalDateTime?
    val registerOrderStatus: String?
    val orderDepartment: String?
    val serviceName: String?
    val serviceCode: String?
    val typePriceId: UUID?
    val typePriceName: String?
    fun getIsCombo(): Boolean?
    val price: BigDecimal?
    val quantity: Int?
    val totalAmount: BigDecimal?
    val payment: BigDecimal?
    val additionalFee: BigDecimal?
    val feeStatus: String?
    val registerServiceStatus: String?
    val userAdditional: String?
    val specialityAdditional: String?
    val userAdditionalId: UUID?
    val specialityAdditionalId: UUID?
    val registerId: UUID?
}