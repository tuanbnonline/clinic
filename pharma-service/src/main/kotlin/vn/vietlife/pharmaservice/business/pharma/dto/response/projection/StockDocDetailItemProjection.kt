package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface StockDocDetailItemProjection {
    fun getId(): UUID?
    fun getPharmaId(): UUID?
    fun getPharmaName(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
}