package vn.vietlife.customerservice.business.promotion.dto.request

data class SearchPromotionProgramDTO(
    var programName: String? = null,
    var status: String? = null,
    var siteId: Long? = null,
    var group: String? = null,
)