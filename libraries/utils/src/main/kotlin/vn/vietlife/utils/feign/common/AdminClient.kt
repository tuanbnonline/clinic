package vn.vietlife.utils.feign.common

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.cloud.openfeign.SpringQueryMap
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.core.constant.admin.InvoiceType
import vn.vietlife.utils.feign.config.FeignConfig
import vn.vietlife.utils.feign.dto.request.CategorySearchModel
import vn.vietlife.utils.feign.dto.request.CommonSearchModel
import vn.vietlife.utils.feign.dto.request.admin.SaveStoragePharmaFeignRequest
import vn.vietlife.utils.feign.dto.request.admin.SearchPharmaFeignRequest
import vn.vietlife.utils.feign.dto.response.*
import vn.vietlife.utils.feign.dto.response.admin.InvoiceSeriesDetailFeignResponse
import vn.vietlife.utils.feign.dto.response.admin.InvoiceSeriesFeignResponse
import vn.vietlife.utils.feign.dto.response.admin.PharmaFeignResponse
import vn.vietlife.utils.feign.dto.response.admin.StorageFeignResponse
import vn.vietlife.utils.payload.FeignResponse
import vn.vietlife.utils.payload.FeignResponsePage
import java.math.BigDecimal
import java.util.*

@FeignClient(name = "his-core", contextId = "adminClient", configuration = [FeignConfig::class])
interface AdminClient {
    @GetMapping("/api/v1/common/category/{categoryName}/search")
    fun <T> searchCommon(
        @PathVariable categoryName: String,
        @SpringQueryMap searchModel: CommonSearchModel,
        @SpringQueryMap pageable: Pageable = Pageable.ofSize(10),
    ): FeignResponsePage<T>

    @GetMapping("/api/v1/common/category/{categoryName}/{id}")
    fun <T> getByTableNameAndId(
        @PathVariable categoryName: String,
        @PathVariable id: UUID,
    ): FeignResponse<T>

    @GetMapping("/api/v1/category/{id}")
    fun getByCategoryById(
        @PathVariable id: UUID,
    ): FeignResponse<CategoryFeignResponseDTO>

    @GetMapping("/api/v1/category/search")
    fun search(
        @SpringQueryMap searchModel: CategorySearchModel,
        @RequestParam pageNumber: Int,
        @RequestParam pageSize: Int,
    ): FeignResponsePage<CategoryFeignResponseDTO>

    @GetMapping("api/v1/administrative-division/{id}")
    fun getAdministrativeDivisionsById(@PathVariable id: UUID): FeignResponse<AdministrativeDivisionResponse>

    @GetMapping("/api/v1/service-combo/{serviceComboId}/details")
    fun getServiceComboDetailByComboId(@PathVariable serviceComboId: UUID): FeignResponse<List<ServiceComboDetailFeignResponse>>


    @GetMapping("/api/v1/services/{id}")
    fun getServiceById(
        @PathVariable id: UUID,
    ): FeignResponse<ServiceFeignResponse>

    @GetMapping("/api/v1/services/{id}/details")
    fun getServiceByIdDetail(
        @PathVariable id: UUID,
    ): FeignResponse<ServiceFeignResponse>

    @GetMapping("/api/v1/services/details")
    fun findAllServiceDetailByIdIn(
        @RequestParam ids: Set<UUID>,
        pageable: Pageable = Pageable.unpaged(),
    ): FeignResponse<List<ServiceFeignResponse>>

    @GetMapping("/api/v1/services/ids/details")
    fun findAllServiceDetailByIdIn(
        @RequestParam ids: Set<UUID>,
    ): FeignResponse<List<ServiceFeignResponse>>

    @GetMapping("/api/v1/service-groups/{serviceGroupId}")
    fun getServiceGroupById(@PathVariable serviceGroupId: UUID): FeignResponse<ServiceGroupFeignResponse>

    @GetMapping("/api/v1/service-groups/search")
    fun findAllServiceGroupByIdIn(
        @RequestParam ids: Set<UUID>,
        pageable: Pageable = Pageable.unpaged(),
    ): FeignResponsePage<ServiceGroupFeignResponse>

    @GetMapping("/api/v1/users/{userId}/site-menus/{siteId}")
    fun getUserMenu(
        @PathVariable userId: UUID,
        @PathVariable siteId: UUID,
    ): FeignResponse<UserSiteMenuFeignResponse>

    @GetMapping("api/v1/pharma-price-rate/by-type-and-group")
    fun getPharmaPriceRateByTypeIdAndGroupId(
        @RequestParam typeId: UUID,
        @RequestParam groupId: UUID?,
    ): FeignResponse<PharmaPriceRateFeignResponse>

    @GetMapping("api/v1/pharma-price-rate/by-pharma-and-price")
    fun getPharmaPriceRateByPharma(
        @RequestParam pharmaId: UUID,
        @RequestParam price: BigDecimal?,
    ): FeignResponse<PharmaPriceRateFeignResponse>

    @GetMapping("/api/v1/employees/{employeeId}")
    fun getEmployeeById(@PathVariable employeeId: UUID): FeignResponse<EmployeeResponseDTO>

    @GetMapping("/api/v1/common/category/{categoryName}/{id}")
    fun getCategoryById(
        @PathVariable categoryName: String,
        @PathVariable id: UUID,
    ): FeignResponse<CategoryFeignResponseDTO>

    @PostMapping("/api/v1/service-parameters/type-data")
    fun getAllTypeDataByUnnestParameterIdAndServiceIdIn(
        @RequestBody param: ServiceParameterTypeDataFeignRequest,
    ): FeignResponse<List<ServiceParameterTypeDataFeignResponse>>

    @GetMapping("/api/v1/service-parameters")
    fun getAllServiceParameterByIdIn(
        @RequestParam ids: Collection<UUID>,
    ): FeignResponse<List<ServiceParameterFeignResponse>>

    @PostMapping("/api/v1/service-parameters")
    fun createOrUpdateServiceParameter(@RequestBody request: Map<String, Any?>): FeignResponse<ServiceParameterFeignResponse>

    @DeleteMapping("/api/v1/service-parameters")
    fun softDeleteAllServiceParameterByIds(@RequestParam ids: List<UUID>): FeignResponse<Unit>

    @GetMapping("/api/v1/machines/{id}")
    fun getMachineById(@PathVariable id: UUID): FeignResponse<MachineFeignResponse>

    @GetMapping("/api/v1/machines")
    fun getAllMachineById(@RequestParam ids: Collection<UUID>): FeignResponse<List<MachineFeignResponse>>

    @GetMapping("/api/v1/services/list-all")
    fun getAllService(): FeignResponse<List<ServiceFeignResponse>>

    @GetMapping("/api/v1/pharmas/list-all")
    fun getAllPharma(): FeignResponse<List<ServiceFeignResponse>>

    @PostMapping("/api/v1/wop/common/category/{categoryName}")
    fun saveCommonCategory(
        @PathVariable categoryName: String,
        @RequestBody category: Map<String, Any>,
    ): FeignResponse<Map<String, Any>>


    @GetMapping("/api/v1/pharma-unit-conversion/conversion-rate")
    fun getConversionRate(
        @RequestParam pharmaId: UUID,
        @RequestParam sourceUnit: UUID,
        @RequestParam destinationUnit: UUID? = null,
        @RequestParam isRound: Boolean = true,
    ): FeignResponse<Double>

    @GetMapping("/api/v1/invoice-series/get-by-type-and-code")
    fun getInvoiceSeriesByTypeAndIssueUnit(
        @RequestParam invoiceType: InvoiceType,
        @RequestParam categoryCode: String,
        @RequestParam groupCategoryCode: String,
    ): FeignResponse<InvoiceSeriesFeignResponse>

    @GetMapping("/api/v1/common/category/{categoryName}/active")
    fun getActiveCategory(
        @RequestParam categoryName: String,
    ): FeignResponse<Map<String, Any>>

    @PostMapping("/api/v1/common/category/{categoryName}/active-ids")
    fun getActiveCategoryByIds(
        @RequestParam categoryName: String,
        @RequestBody categoryIds: List<UUID>,
    ): FeignResponse<List<CategoryFeignResponseDTO>>

    @PostMapping("/api/v1/invoice-series/current-no/{symbol}")
    fun updateInvoiceSeries(
        @PathVariable symbol: String,
    ): FeignResponse<InvoiceSeriesFeignResponse>

    @GetMapping("/api/v1/invoice-series/{seriesId}/details")
    fun getInvoiceDetailById(@PathVariable seriesId: UUID): FeignResponse<InvoiceSeriesDetailFeignResponse>

    @GetMapping("/api/v1/invoice-series/{symbol}/details-by-symbol")
    fun getInvoiceDetailBySymbol(@PathVariable symbol: String): FeignResponse<InvoiceSeriesDetailFeignResponse>

    @GetMapping("/api/v1/site/get-site-pacs-code")
    fun getSitePacsCodeBySiteId(
        @RequestParam siteId: UUID,
    ): FeignResponse<String>

    @GetMapping("/api/v1/service-machine/get-machine-group-code")
    fun getMachineGroupCodeByServiceId(
        @RequestParam serviceId: UUID,
    ): FeignResponse<String>

    @GetMapping("/api/v1/services/check-pacs")
    fun checkServiceToPacs(
        @RequestParam("serviceId") serviceId: UUID,
    ): FeignResponse<Boolean>

    @GetMapping("/api/v1/category/group-code/{groupCode}")
    fun getListByGroupCode(
        @PathVariable groupCode: String,
    ): FeignResponse<List<CategoryFeignResponseDTO>>

    @GetMapping("/api/v1/service-price-details/get-price")
    fun getServicePriceDetail(
        @RequestParam serviceId: UUID,
        @RequestParam priceTypeId: UUID,
    ): FeignResponse<Map<String, Any?>>

    @GetMapping("/api/v1/category/code/{code}")
    fun getCategoryByCode(
        @PathVariable code: String,
    ): FeignResponse<CategoryFeignResponseDTO>

    @PostMapping("/get-all-by-codes")
    fun getAllPharmaByCodes(
        @RequestBody body: SearchPharmaFeignRequest,
    ): FeignResponse<List<PharmaFeignResponse>>

    @GetMapping("/api/v1/storages/by-site-user")
    fun getStoragesBySiteUser(
        @RequestParam siteId: UUID,
        @RequestParam userId: UUID,
    ): FeignResponse<List<StorageFeignResponse>>


    /**
     * Thêm vào danh mục của kho
     */
    @PostMapping("/api/v1/storages/storage-pharma/save-by-ids")
    fun saveStoragesPharmaByIds(
        @RequestBody request: SaveStoragePharmaFeignRequest,
    ): FeignResponse<Array<*>>

}