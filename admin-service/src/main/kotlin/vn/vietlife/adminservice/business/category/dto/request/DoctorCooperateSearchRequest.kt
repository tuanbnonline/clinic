package vn.vietlife.adminservice.business.category.dto.request

import java.util.UUID

data class DoctorCooperateSearchRequest(
    val partnerIds: List<UUID>,
    val doctorName: String?
)
