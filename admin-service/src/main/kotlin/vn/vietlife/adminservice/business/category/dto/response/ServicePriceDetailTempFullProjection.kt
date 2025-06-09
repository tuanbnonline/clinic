package vn.vietlife.adminservice.business.category.dto.response

import java.math.BigDecimal

interface ServicePriceDetailTempFullProjection {
    fun getId(): String?
    fun getCspId(): Long?
    fun getCspName(): String?
    fun getServiceId(): Long?
    fun getServiceCode(): String?
    fun getServiceName(): String?
    fun getUnitName(): String?
    fun getTypePriceId(): Long?
    fun getTypePriceName(): String?
    fun getPrice(): BigDecimal? = BigDecimal.ZERO
    fun getNewPrice(): BigDecimal? = BigDecimal.ZERO
}