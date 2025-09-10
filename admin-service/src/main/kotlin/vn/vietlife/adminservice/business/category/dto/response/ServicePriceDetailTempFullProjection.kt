package vn.vietlife.adminservice.business.category.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import java.math.BigDecimal
import java.util.*

@JsonInclude(JsonInclude.Include.NON_NULL)
interface ServicePriceDetailTempFullProjection {
    fun getId(): UUID?
    fun getCspId(): UUID?
    fun getCspName(): String?
    fun getServiceId(): UUID?
    fun getServiceCode(): String?
    fun getServiceName(): String?
    fun getUnitName(): String?
    fun getTypePriceId(): UUID?
    fun getTypePriceName(): String?
    fun getPrice(): BigDecimal? = BigDecimal.ZERO
    fun getNewPrice(): BigDecimal? = BigDecimal.ZERO
}