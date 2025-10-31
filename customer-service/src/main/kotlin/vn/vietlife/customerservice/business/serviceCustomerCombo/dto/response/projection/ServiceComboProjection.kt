package vn.vietlife.customerservice.business.servicecustomercombo.dto.response.projection

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.LocalDate
import java.util.*

@JsonInclude(JsonInclude.Include.NON_NULL)
interface ServiceComboProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getDescription(): String?
    fun getIsActive(): Boolean
    fun getOrderNum(): Int?
    fun getComboTypeId(): UUID?
    fun getComboTypeName(): String?
    fun getProtocolId(): UUID?
    fun getProtocolName(): String?
    fun getSiteId(): UUID?
    fun getSiteName(): String?
    fun getActiveDate(): LocalDate?
    fun getExpireDate(): LocalDate?
    fun getDiscountRate(): Float?
    fun getPrice(): Double?
    fun getPriceSell(): Double?
    fun getServicePriceType(): UUID?
    fun getServicePriceTypeName(): String?
    fun getComboId(): String?
    fun getComboCode(): String?
    fun getComboName(): String?
    fun getCustomerName(): String?
    fun getContractNumber(): String?
}