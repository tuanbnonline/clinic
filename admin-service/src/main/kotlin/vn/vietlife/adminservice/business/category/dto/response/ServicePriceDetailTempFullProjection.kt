package vn.vietlife.adminservice.business.category.dto.response

import java.math.BigDecimal
import java.util.*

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