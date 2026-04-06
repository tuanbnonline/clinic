package vn.vietlife.adminservice.mobile.business.doctor.dto.response

import java.util.UUID

data class SearchDoctorResponse(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var fullName: String? = null,
) {
    companion object {
        fun from(p: SearchDoctorProjection): SearchDoctorResponse {
            return SearchDoctorResponse(
                id = p.getId(),
                code = p.getCode(),
                name = p.getName(),
                fullName = p.getFullName()
            )
        }
    }
}
