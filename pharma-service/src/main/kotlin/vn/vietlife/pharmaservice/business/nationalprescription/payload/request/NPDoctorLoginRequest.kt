package vn.vietlife.pharmaservice.business.nationalprescription.payload.request

import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.annotation.JsonNaming

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
class NPDoctorLoginRequest(
    val maLienThongCoSoKhamChuaBenh: String,
    val maLienThongBacSi: String,
    val password: String,
) {

}