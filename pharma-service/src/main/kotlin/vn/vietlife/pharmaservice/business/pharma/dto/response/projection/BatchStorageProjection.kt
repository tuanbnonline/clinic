package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.time.LocalDate
import java.util.*

interface BatchStorageProjection {
    fun getStorageStockQuantityId(): UUID?
    fun getBatchNumber(): String?
    fun getPriceCost(): Double?
    fun getExpireDate(): LocalDate?
    fun getQuantity(): Long?
}