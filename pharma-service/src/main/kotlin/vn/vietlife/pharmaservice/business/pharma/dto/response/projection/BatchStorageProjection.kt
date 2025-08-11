package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.time.LocalDate

interface BatchStorageProjection {
    fun getStorageStockQuantityId(): Long?
    fun getBatchNumber(): String?
    fun getPriceCost(): Double?
    fun getExpireDate(): LocalDate?
    fun getQuantity(): Long?
}