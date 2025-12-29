package vn.vietlife.paymentservice.integration.mb.dto.response

import com.fasterxml.jackson.annotation.JsonProperty

data class MBLoginFeignResponse(
    @field:JsonProperty("access_token")
    val accessToken: String,

    @field:JsonProperty("token_type")
    val tokenType: String,

    @field:JsonProperty("expires_in")
    val expiresIn: Long,

    @field:JsonProperty("scope")
    val scope: String? = null,

    @field:JsonProperty("issued_at")
    val issuedAt: Long,
) {
}