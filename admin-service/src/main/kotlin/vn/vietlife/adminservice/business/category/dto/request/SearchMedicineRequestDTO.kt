package vn.vietlife.adminservice.business.category.dto.request

data class SearchMedicineRequestDTO(
    var keyword: String? = null,
    var groupMedicineId: Long? = null,
    var isInactive: Boolean? = null,
    var typeMedicineId: Long? = null,
)
