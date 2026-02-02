package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface LackPharmaProjection {
    fun getPharmaId(): UUID?
    fun getPharmaName(): String?
    fun getPharmaCode(): String?
    fun getUnitId(): String?
    fun getUnitName(): String?
    fun getLackQuantity(): Double?
}