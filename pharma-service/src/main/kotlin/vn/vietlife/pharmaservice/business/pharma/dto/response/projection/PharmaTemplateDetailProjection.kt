package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface PharmaTemplateDetailProjection {
    fun getId(): UUID?
    fun getPharmaId(): UUID?
    fun getPharmaName(): String?
    fun getTotal(): Int?
    fun getRouteId(): UUID?
    fun getUnitId(): UUID?
    fun getFrequency(): UUID?
    fun getFrequencyQuantity(): Int?
    fun getQuantityPerTime(): Int?
    fun getDuration(): Int?
    fun getNote(): String?
}