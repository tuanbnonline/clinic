package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

interface PharmaTypeStorageProjection {
    fun getPharmaId(): Long?
    fun getPharmaName(): String?
    fun getPharmaCode(): String?
    fun getRemainQuantity(): Long?
}