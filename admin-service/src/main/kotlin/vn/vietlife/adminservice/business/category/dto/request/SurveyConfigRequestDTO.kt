package vn.vietlife.adminservice.business.category.dto.request

import com.fasterxml.jackson.databind.JsonNode

data class SurveyConfigRequestDTO(
    var config: JsonNode? = null,
)
