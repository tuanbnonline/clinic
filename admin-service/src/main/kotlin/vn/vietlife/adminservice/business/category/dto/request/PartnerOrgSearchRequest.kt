package vn.vietlife.adminservice.business.category.dto.request

import java.util.UUID

data class PartnerOrgSearchRequest(
    val partnerIds: List<UUID>,
    val hospitalName: String?
)
