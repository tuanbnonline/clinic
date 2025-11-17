package vn.vietlife.paraclinicalservice.lab.prenatal_screening

import com.fasterxml.jackson.annotation.JsonProperty
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderRequest
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderResponse

class DoubleServiceTestResultRequest(
    var note: String? = null,

    @get:JsonProperty("FbHCG")
    var FbHCG: String? = null, //kết quả chất Fb-HCG
    @get:JsonProperty("PAPPA")
    var PAPPA: String? = null, //kết quả chất PAPP-A
    @get:JsonProperty("NT")
    var NT: String? = null, //kết quả độ mờ da gays
    @get:JsonProperty("GA")
    var GA: String? = null, // Tuổi thai (theo siêu âm)
    var risks: List<RiskTestResultItem>? = null,
): ResultHeaderRequest()

class DoubleServiceTestResultResponse(
    var note: String? = null,

    @get:JsonProperty("FbHCG")
    var FbHCG: String? = null, //kết quả chất Fb-HCG
    @get:JsonProperty("PAPPA")
    var PAPP_A: String? = null, //kết quả chất PAPP-A
    @get:JsonProperty("NT")
    var NT: String? = null, //kết quả độ mờ da gays
    @get:JsonProperty("GA")
    var GA: String? = null, // Tuổi thai (theo siêu âm)
    var risks: List<RiskTestResultItem>? = null,
): ResultHeaderResponse()


