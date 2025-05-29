package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

interface StorageStockQuantityProjectionDTO {
    fun getPharmaId(): Long?
    fun getRemainQuantity(): Double?
    fun getPharmaName(): String?
    fun getPharmaCode(): String?
    fun getActivePharmaIngredient(): String?
    fun getPharmaUnitUseId(): Long?
    fun getPharmaUnitUseName(): String?
}