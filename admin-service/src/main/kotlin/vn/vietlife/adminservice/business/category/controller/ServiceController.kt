package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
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
    ): BaseResponse {
        return BaseResponse(serviceService.searchCommon(searchModel, pageable))
    }

    @GetMapping("/lis-search")
    fun searchLisService(
        searchModel: LisServiceSearchRequest,
        pageable: Pageable = Pageable.ofSize(10)
    ): BaseResponse {
        return BaseResponse(serviceService.search(searchModel, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(serviceService.findById(id))
    }

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(serviceService.findByIdDetail(id))
    }

    @GetMapping("/details")
    fun getAllDetailById(@RequestParam ids: List<UUID>): BaseResponse {
        return BaseResponse(serviceService.findAllDetailByIdIn(ids))
    }

    @GetMapping("/unit")
    fun getServicesUnit() = BaseResponse(serviceService.getServicesUnit())

    @GetMapping("price/by-group")
    fun getServicesByGroup(groupId: UUID, keyword: String?, registerTypeId: UUID, pageable: Pageable) =
        BaseResponse(serviceService.findServicePriceByGroup(groupId, keyword, registerTypeId, pageable))

    @GetMapping("/by-speciality")
    fun getBySpeciality(speciality: UUID) = BaseResponse(serviceService.getBySpeciality(speciality))

    @GetMapping("/examination")
    fun getExaminationServices() = BaseResponse(serviceService.getExaminationServices())

    @GetMapping("/list-all")
    fun getAllService() = BaseResponse(serviceService.getAllService())

    @GetMapping("/by-group")
    fun getByGroup(serviceGroupId: UUID) = BaseResponse(serviceService.getByGroup(serviceGroupId))
}