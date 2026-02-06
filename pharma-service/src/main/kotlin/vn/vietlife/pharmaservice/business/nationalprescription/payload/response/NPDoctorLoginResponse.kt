package vn.vietlife.pharmaservice.business.nationalprescription.payload.response

import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.annotation.JsonNaming

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
class NPDoctorLoginResponse(
    val token: String,
    val tokenType: String,
) {
}