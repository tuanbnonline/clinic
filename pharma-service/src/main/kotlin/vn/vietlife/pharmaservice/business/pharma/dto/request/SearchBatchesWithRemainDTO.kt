package vn.vietlife.pharmaservice.business.pharma.dto.request

data class SearchBatchesWithRemainDTO(
    val keyword: String? = null,
    val pharmaId: Long? = null,
    val storageId: Long? = null,
)
