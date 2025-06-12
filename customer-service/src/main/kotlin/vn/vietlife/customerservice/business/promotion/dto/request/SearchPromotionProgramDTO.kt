package vn.vietlife.customerservice.business.promotion.dto.request

data class SearchPromotionProgramDTO(
    var programName: String? = null,
    var isActive: Boolean? = null,
    var siteId: Long? = null,
    var typeId: String? = null,
)