package vn.vietlife.reportservice.customerlookup.survey.service

import org.springframework.transaction.annotation.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.reportservice.customerlookup.survey.dto.request.CustomerSurveySearchRequest
import vn.vietlife.reportservice.customerlookup.survey.dto.response.CustomerSurveyProjection
import vn.vietlife.reportservice.customerlookup.survey.repository.CustomerSurveyRepository
import vn.vietlife.reportservice.utils.DateRangeUtils
import vn.vietlife.utils.RequestUtils

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class CustomerSurveyService(
    val customerSurveyRepository: CustomerSurveyRepository,
    private val requestUtils: RequestUtils,
) {

    fun customerSurveySearch(
        searchModel: CustomerSurveySearchRequest,
        pageable: Pageable,
    ): Page<CustomerSurveyProjection> {
        val (registerDateStart, registerDateEnd) =
            DateRangeUtils.toDateTimeRange(
                searchModel.registerDateStart,
                searchModel.registerDateEnd
            )
        return customerSurveyRepository.customerSurveySearch(requestUtils.getSiteId(), registerDateStart, registerDateEnd, searchModel, pageable)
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
