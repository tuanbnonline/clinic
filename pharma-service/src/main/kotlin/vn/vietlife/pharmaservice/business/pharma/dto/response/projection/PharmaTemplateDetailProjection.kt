package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

interface PharmaTemplateDetailProjection {
    fun getId(): Long?
    fun getPharmaId(): Long?
    fun getPharmaName(): String?
    fun getTotal(): Int?
    fun getRouteId(): Long?
    fun getUnitId(): Long?
    fun getFrequency(): Long?
    fun getQuantityPerTime(): Int?
    fun getDuration(): Int?
    fun getNote(): String?
}