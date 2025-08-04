package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.cloud.openfeign.SpringQueryMap
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.utils.feign.dto.request.CategorySearchModel
import vn.vietlife.utils.feign.dto.response.*
import vn.vietlife.utils.feign.dto.request.CommonSearchModel
import vn.vietlife.utils.feign.dto.response.AdministrativeDivisionResponse
import vn.vietlife.utils.feign.dto.response.CategoryFeignResponseDTO
import vn.vietlife.utils.feign.dto.response.EmployeeResponseDTO
import vn.vietlife.utils.feign.dto.response.ServiceComboDetailFeignResponse
import vn.vietlife.utils.feign.dto.response.ServiceFeignResponse
import vn.vietlife.utils.feign.dto.response.ServiceGroupResponse
import vn.vietlife.utils.feign.dto.response.ServiceParameterFeignResponse
import vn.vietlife.utils.feign.dto.response.UserSiteMenuFeignResponse
import vn.vietlife.utils.feign.dto.response.*
import vn.vietlife.utils.payload.FeignResponse
import vn.vietlife.utils.payload.FeignResponsePage
import java.math.BigDecimal

@FeignClient(name = "admin-service")
interface AdminClient {
    @GetMapping("/api/v1/common/category/{categoryName}/search")
    fun <T> searchCommon(
        @PathVariable categoryName: String,
        @SpringQueryMap searchModel: CommonSearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ): FeignResponsePage<T>

    @GetMapping("/api/v1/category/search")
    fun search(
        @SpringQueryMap searchModel: CategorySearchModel,
        pageable: Pageable
    ): FeignResponsePage<CategoryFeignResponseDTO>

    @GetMapping("api/v1/administrative-division/{id}")
    fun getAdministrativeDivisionsById(@PathVariable id: Long): FeignResponse<AdministrativeDivisionResponse>

    @GetMapping("/api/v1/service-combo/{serviceComboId}/details")
    fun getServiceComboDetailByComboId(@PathVariable serviceComboId: Long): FeignResponse<List<ServiceComboDetailFeignResponse>>

    @PostMapping("/api/v1/survey-responses/{surveyResponseId}/examination")
    fun saveExamSurveyResponse(
        @PathVariable surveyResponseId: Long,
        @RequestBody data: Map<String, Long>
    ): FeignResponse<Nothing>

    @PostMapping("/api/v1/survey-responses/{surveyResponseId}/answers")
    fun saveSurveyResponseAnswers(
        @PathVariable surveyResponseId: Long,
        @RequestBody data: List<Map<String, Any?>>
    ): FeignResponse<Nothing>

    @GetMapping("/api/v1/survey-responses/register-exam-patient")
    fun getSurveyByRegisterExamPatient(
        @RequestParam registerId: Long,
        @RequestParam examId: Long,
        @RequestParam patientId: Long
    ): FeignResponse<Map<String, Any?>>

    @GetMapping("/api/v1/services/{id}")
    fun getServiceById(
        @PathVariable id: Long
    ): FeignResponse<ServiceFeignResponse>

    @GetMapping("/api/v1/services/{id}/details")
    fun getServiceByIdDetail(
        @PathVariable id: Long
    ): FeignResponse<ServiceFeignResponse>

    @GetMapping("/api/v1/services/details")
    fun getAllServiceDetailByIdIn(
        @RequestParam ids: List<Long>
    ): FeignResponse<List<ServiceFeignResponse>>

    @GetMapping("/api/v1/service-parameters/search")
    fun getAllServiceParameterByServiceIdIn(
        @RequestParam serviceIds: List<Long>
    ): FeignResponse<List<ServiceParameterFeignResponse>>

    @GetMapping("/api/v1/service-groups/{serviceGroupId}")
    fun getServiceGroupById(@PathVariable serviceGroupId: Long): FeignResponse<ServiceGroupResponse>

    @GetMapping("/api/v1/service-groups/search")
    fun searchServiceGroup(@RequestParam id: Set<Long>): FeignResponsePage<ServiceGroupResponse>

    @GetMapping("/api/v1/users/{userId}/site-menus/{siteId}")
    fun getUserMenu(
        @PathVariable userId: Long,
        @PathVariable siteId: Long
    ): FeignResponse<UserSiteMenuFeignResponse>

    @GetMapping("api/v1/pharma-price-rate/by-type-and-group")
    fun getPharmaPriceRateByTypeIdAndGroupId(
        @RequestParam typeId: Long,
        @RequestParam groupId: Long?,
    ): FeignResponse<PharmaPriceRateFeignResponse>

    @GetMapping("api/v1/pharma-price-rate/by-pharma-and-price")
    fun getPharmaPriceRateByPharma(
        @RequestParam pharmaId: Long,
        @RequestParam price: BigDecimal?,
    ): FeignResponse<PharmaPriceRateFeignResponse>

    @GetMapping("/api/v1/employees/{employeeId}")
    fun getEmployeeById(@PathVariable employeeId: Long): FeignResponse<EmployeeResponseDTO>

}