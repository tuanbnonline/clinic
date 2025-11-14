package vn.vietlife.reportservice.customerlookup.survey.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.reportservice.customerlookup.survey.dto.request.CustomerSurveySearchRequest
import vn.vietlife.reportservice.customerlookup.survey.dto.response.CustomerSurveyProjection
import vn.vietlife.reportservice.customerlookup.survey.repository.CustomerSurveyRepository

@Service
class CustomerSurveyService(
    val customerSurveyRepository: CustomerSurveyRepository,
) {

    fun customerSurveySearch(
        searchModel: CustomerSurveySearchRequest,
        pageable: Pageable,
    ): Page<CustomerSurveyProjection> {
        return customerSurveyRepository.customerSurveySearch(searchModel, pageable)
    }

    fun customerSurveyExport(search: CustomerSurveySearchRequest): ByteArray {
        val result = customerSurveySearch(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "customerSurvey.xlsx",
            map,
        )
    }

}
