package vn.vietlife.pharmaservice.business.pharma.dto.request

data class SearchPharmaWithRemainDTO(
    val keyword: String? = null,
    val name: String? = null,
    val storageId: Long? = null,
    val pharmaId: Long? = null,
)
