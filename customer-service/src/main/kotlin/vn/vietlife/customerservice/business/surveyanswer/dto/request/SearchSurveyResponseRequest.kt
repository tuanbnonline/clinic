package vn.vietlife.customerservice.business.surveyanswer.dto.request

data class SearchSurveyResponseRequest(
    val keyword: String? = null,
    val surveyName: String? = null,
    val customerName: String? = null,
    val phoneNumber: String? = null,
)