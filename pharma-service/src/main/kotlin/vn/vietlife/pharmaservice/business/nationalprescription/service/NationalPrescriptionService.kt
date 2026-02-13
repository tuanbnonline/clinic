package vn.vietlife.pharmaservice.business.nationalprescription.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import vn.vietlife.pharmaservice.business.nationalprescription.payload.request.LoaiDonThuoc
import vn.vietlife.pharmaservice.business.nationalprescription.payload.request.NPDoctorLoginRequest
import vn.vietlife.pharmaservice.business.nationalprescription.payload.request.NPSubmissionRequest
import vn.vietlife.pharmaservice.business.nationalprescription.payload.request.NPUpdateRequest
import vn.vietlife.pharmaservice.business.nationalprescription.payload.response.NPDoctorLoginResponse
import vn.vietlife.pharmaservice.business.nationalprescription.payload.response.NPResponse
import vn.vietlife.pharmaservice.business.nationalprescription.payload.response.NPSubmissionResponse
import java.util.concurrent.ConcurrentHashMap

@Service
class NationalPrescriptionService(
    private val restClient: RestClient,
    private val cache: NPDoctorTokenCache
) {
    @Value("\${national-prescription.code}")
    private lateinit var code: String

    @Value("\${national-prescription.api-url}")
    private lateinit var apiUrl: String

    @Value("\${national-prescription.main-url}")
    private lateinit var mainUrl: String

    @Value("\${national-prescription.app-name}")
    private lateinit var appName: String

    @Value("\${national-prescription.app-key}")
    private lateinit var appKey: String

    private val lockMap = ConcurrentHashMap<String, Any>()

    fun getToken(doctorLogin: NPDoctorLoginRequest): String {
        val key = buildKey(doctorLogin)
        val now = System.currentTimeMillis()

        val cached = cache.cache[key]
        if (cached != null && now < cached.expireAt) {
            return cached.token
        }

        // tránh multi thread login cùng lúc
        val lock = lockMap.computeIfAbsent(key) { Any() }

        synchronized(lock) {
            val cached2 = cache.cache[key]
            if (cached2 != null && now < cached2.expireAt) {
                return cached2.token
            }

            val res = npLogin(doctorLogin)

            val expireAt =
                now + (7 * 24 * 3600 * 1000L) - 5 * 60 * 1000 // token 7 ngày trừ 5 phút

            cache.cache[key] = NPDoctorToken(res.token, expireAt)

            return res.token
        }
    }

    private fun buildKey(login: NPDoctorLoginRequest): String {
        return "${login.maLienThongBacSi}@${login.maLienThongCoSoKhamChuaBenh}"
    }

    fun npLogin(doctorLogin: NPDoctorLoginRequest): NPDoctorLoginResponse {
        return retry {
            restClient.post()
                .uri("$apiUrl/api/auth/dang-nhap-bac-si")
                .body(doctorLogin)
                .retrieve()
                .body<NPDoctorLoginResponse>()!!
        }
    }

//    fun prescriptionData(patient: Patient) {
//        val prescription =
//
//    }

    fun pushPrescription(
        request: NPSubmissionRequest,
        doctorLogin: NPDoctorLoginRequest
    ): NPSubmissionResponse {

        val key = buildKey(doctorLogin)

        return retry(times = 3) {
            val token = getToken(doctorLogin)

            try {
                callPushPrescription(request, token)
            } catch (e: HttpClientErrorException.Unauthorized) {
                // 🔥 token chết sớm → clear cache → login lại
                cache.cache.remove(key)

                val newToken = getToken(doctorLogin)
                callPushPrescription(request, newToken)
            }
        }
    }

    private fun callPushPrescription(
        request: NPSubmissionRequest,
        token: String
    ): NPSubmissionResponse {


        return restClient.post()
            .uri("$apiUrl/api/v1/gui-don-thuoc")
            .header("Authorization", "Bearer $token")
            .body(request)
            .retrieve()
            .body<NPSubmissionResponse>()!!
    }

    fun getPrescription(prescriptionCode: String): NPResponse {
        return retry {
            restClient.get()
                .uri("$mainUrl/api/v1/thong-tin-don-thuoc/$prescriptionCode")
                .header("app-name", appName)
                .header("app-key", appKey)
                .retrieve()
                .body<NPResponse>()!!
        }
    }

    fun updatePrescription(request: NPUpdateRequest): Any {
        return retry(times = 3) {
            restClient.post()
                .uri("$mainUrl/api/v1/cap-nhat-don-thuoc")
                .header("app-name", appName)
                .header("app-key", appKey)
                .body(request)
                .retrieve()
                .body<Any>()!!
        }
    }

    fun <T> retry(
        times: Int = 3,
        initialDelay: Long = 400,
        block: () -> T
    ): T {
        var delayMs = initialDelay
        var last: Exception? = null

        repeat(times) {
            try {
                return block()
            } catch (e: Exception) {
                last = e
                Thread.sleep(delayMs)
                delayMs *= 2
            }
        }

        throw last ?: RuntimeException("Retry failed")
    }

    fun generatePrescriptionCode(prescriptionType: LoaiDonThuoc) : String{
        val first5 = code.substring(0, 5)
        val chars = "0123456789abcdefghijklmnopqrstuvwxyz"
        val second7 =  (1..7)
            .map { chars.random() }
            .joinToString("")

        return "$first5$second7-${prescriptionType.type}"
    }
}