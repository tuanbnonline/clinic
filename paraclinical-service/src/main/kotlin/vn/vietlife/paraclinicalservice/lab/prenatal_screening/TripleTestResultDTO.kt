package vn.vietlife.paraclinicalservice.lab.prenatal_screening

import com.fasterxml.jackson.annotation.JsonProperty
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderRequest
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderResponse

class TripleServiceTestResultRequest(
    var note: String? = null,

    @get:JsonProperty("AFP")
    var AFP: String? = null,  // kết quả chất AFP
    @get:JsonProperty("hCG")
    var hCG: String? = null,  // kết quả chất hCG
    @get:JsonProperty("uE3")
    var uE3: String? = null,  // kết quả uE3
    @get:JsonProperty("GA")
    var GA: String? = null, // Tuổi thai (theo siêu âm)
    var risks: List<RiskTestResultItem>? = null,
): ResultHeaderRequest()

class TripleServiceTestResultResponse(
    var note: String? = null,

    @get:JsonProperty("AFP")
    var AFP: String? = null,  // kết quả chất AFP
    @get:JsonProperty("hCG")
    var hCG: String? = null,  // kết quả chất hCG
    @get:JsonProperty("uE3")
    var uE3: String? = null,  // kết quả uE3
    @get:JsonProperty("GA")
    var GA: String? = null, // Tuổi thai (theo siêu âm)
    var risks: List<RiskTestResultItem>? = null,
): ResultHeaderResponse()

