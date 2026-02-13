package vn.vietlife.pharmaservice.business.nationalprescription.service

import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

data class NPDoctorToken(
    val token: String,
    val expireAt: Long
)

@Component
class NPDoctorTokenCache {
    val cache = ConcurrentHashMap<String, NPDoctorToken>()
}