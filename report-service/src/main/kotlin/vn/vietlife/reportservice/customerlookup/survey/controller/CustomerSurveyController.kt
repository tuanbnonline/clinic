package vn.vietlife.reportservice.customerlookup.survey.controller

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.customerlookup.survey.dto.request.CustomerSurveySearchRequest
import vn.vietlife.reportservice.customerlookup.survey.service.CustomerSurveyService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/report/customer/lookup/survey")
class CustomerSurveyController(val customerSurveyService: CustomerSurveyService) {

    @GetMapping()
    fun customerSurveySearch(searchModel: CustomerSurveySearchRequest, pageable: Pageable) =
        BaseResponse(customerSurveyService.customerSurveySearch(searchModel.normalize(), pageable))

    @GetMapping("/export")
    fun customerSurveyExport(
        searchModel: CustomerSurveySearchRequest,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(customerSurveyService.customerSurveyExport(searchModel.normalize())))
    }
}