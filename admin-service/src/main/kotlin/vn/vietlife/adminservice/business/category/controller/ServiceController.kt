package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.LisServiceSearchRequest
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.service.impl.ServiceService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/services")
class ServiceController(
    private val serviceService: ServiceService
) {

    @GetMapping("/search")
    fun search(
        searchModel: SearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(serviceService.searchCommon(searchModel, pageable))

    @GetMapping("/lis-search")
    fun searchLisService(
        searchModel: LisServiceSearchRequest,
        pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(serviceService.search(searchModel, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(serviceService.findById(id))

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(serviceService.findByIdDetail(id))

    @GetMapping("/details")
    fun getAllDetailById(@RequestParam ids: List<UUID>) = BaseResponse(serviceService.findAllDetailByIdIn(ids))

    @GetMapping("/ids/details")
    fun getAllDetailByIds(@RequestParam ids: List<UUID>) = BaseResponse(serviceService.findByIdsDetail(ids))

    @GetMapping("/unit")
    fun getServicesUnit() = BaseResponse(serviceService.getServicesUnit())

    @GetMapping("price")
    fun getServicesPrice(registerTypeId: UUID) =
        BaseResponse(serviceService.findServicePrice(registerTypeId))

    @GetMapping("/by-speciality")
    fun getBySpeciality(speciality: UUID) = BaseResponse(serviceService.getBySpeciality(speciality))

    @GetMapping("/examination")
    fun getExaminationServices() = BaseResponse(serviceService.getExaminationServices())

    @GetMapping("/list-all")
    fun getAllService() = BaseResponse(serviceService.getAllService())

    @GetMapping("/by-group")
    fun getByGroup(serviceGroupId: UUID) = BaseResponse(serviceService.getByGroup(serviceGroupId))

    @GetMapping("/by-service-group-type")
    fun getByServiceGroupType(keyword: String, serviceGroupType: String) =
        BaseResponse(serviceService.getByServiceGroupType(keyword, serviceGroupType))

    @GetMapping("getListService")
    fun getListService() =
        BaseResponse(serviceService.getListServiceToPacs())

    @GetMapping("/check-pacs")
    fun checkServiceToPacs(@RequestParam("serviceId") serviceId: UUID) = BaseResponse(serviceService.checkToPacs(serviceId))
}