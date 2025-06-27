package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

interface PharmaTemplateDetailProjection {
    fun getId(): Long?
    fun getPharmaId(): Long?
    fun getPharmaName(): String?
    fun getTotal(): Int?
    fun getUnitId(): Long?
    fun getUnitName(): String?
    fun getFrequency(): Long?
    fun getFrequencyName(): String?
    fun getQuantityPerTime(): Int?
    fun getDuration(): Int?
    fun getNote(): String?
}