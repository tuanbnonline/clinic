package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.outpatientservice.business.register.dto.request.PrescribedService
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.RegisterServiceCoordinationRequest
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.RegisterServiceDeptRequest
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.RegisterServiceFunctionalTestRequest
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.SearchRegisterServiceRequest
import vn.vietlife.outpatientservice.business.register.dto.response.registerservice.RegisterServiceStatistics
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/register-service")
class RegisterServiceController(
    private val registerServiceService: RegisterServiceService,
    private val requestUtils: RequestUtils,
) {

    @GetMapping("/search")
    fun search(search: SearchRegisterServiceRequest, pageable: Pageable) =
        BaseResponse(registerServiceService.search(search, pageable))

    @GetMapping("/{id}")
    fun findRegisterServiceById(@PathVariable id: UUID) = BaseResponse(registerServiceService.findById(id))

    @PutMapping("update-list-register-service")
    fun updateLstRegisterService(
        @RequestBody lstRegisterService: List<RegisterServiceEntity>,
    ) = BaseResponse(registerServiceService.updateLstRegisterService(lstRegisterService))

    @GetMapping("/waiting-patient")
    fun getWaitingPatientService(@RequestParam serviceId: UUID) =
        BaseResponse(registerServiceService.getWaitingPatientService(serviceId))

    @GetMapping("/waiting-patient-services")
    fun getWaitingPatientServices(@RequestParam serviceIds: List<UUID>) =
        BaseResponse(registerServiceService.getWaitingPatientServices(serviceIds))

    @GetMapping("/{registerId}/prescribed")
    fun getStandalonePrescribedServices(@PathVariable registerId: UUID) =
        BaseResponse(registerServiceService.getPrescribedServices(registerId))

    @PostMapping("/{registerId}/prescribed")
    fun saveStandalonePrescribedServices(
        @PathVariable registerId: UUID,
        @RequestBody prescribedServices: List<PrescribedService>,
    ) = BaseResponse(registerServiceService.savePrescribedServices(registerId, prescribedServices))

    @GetMapping("/coordination")
    fun getLstRSCoordination(request: RegisterServiceCoordinationRequest, pageable: Pageable) =
        BaseResponse(registerServiceService.getLstRSCoordination(request, pageable))

    @GetMapping("/statistics")
    fun statisticsRegisterService(
        request: RegisterServiceCoordinationRequest,
        pageable: Pageable
    ): BaseResponse<List<RegisterServiceStatistics>> {
        request.siteId = requestUtils.getSiteId()!!
        return BaseResponse(registerServiceService.statisticsRegisterService(request, pageable))
    }

    @PutMapping("/dept-service")
    fun updateDeptService(
        @RequestBody registerService: RegisterServiceDeptRequest,
    ) = BaseResponse(registerServiceService.updateDeptService(registerService))

    @GetMapping("{serviceTypeCode}/paraclinical-test/search")
    fun getLstRSParaclinicalTest(
        @PathVariable serviceTypeCode: String?,
        request: RegisterServiceFunctionalTestRequest,
        pageable: Pageable,
    ) = BaseResponse(registerServiceService.getLstRSParaclinicalTest(serviceTypeCode, request, pageable))

    @GetMapping("get-price/{registerServiceId}")
    fun getPrice(@PathVariable registerServiceId: UUID) =
        BaseResponse(registerServiceService.getPrice(registerServiceId))

    @GetMapping("/{registerServiceId}/information-service")
    fun findInforRegisterServiceById(@PathVariable registerServiceId: UUID) =
        BaseResponse(registerServiceService.findInforRegisterServiceById(registerServiceId))

    @GetMapping("/{id}/details")
    fun getByIdDetails(@PathVariable id: UUID) = BaseResponse(registerServiceService.findByIdDetail(id))

    @GetMapping("by-register-order")
    fun getByRegisterOrder(registerOrderId: UUID) =
        BaseResponse(registerServiceService.getByRegisterOrder(registerOrderId))

    @PutMapping("update-execute-parachlinical")
    fun updateRegisterServiceWhenExecuteParaclinical(
        registerServiceId: UUID, registerServiceStatus: RegisterServiceStatus,
        userService: UUID?, isFilm: Boolean
    ) = BaseResponse(
        registerServiceService.updateRegisterServiceWhenExecuteParaclinical(
            registerServiceId, registerServiceStatus,
            userService, isFilm
        )
    )

    @PutMapping("update-cancel-parachlinical")
    fun updateStatusRegisterServiceWhenCancelParaclinical(
        registerServiceId: UUID, registerServiceStatus: RegisterServiceStatus
    ) = BaseResponse(
        registerServiceService.updateStatusRegisterServiceWhenCancelParaclinical(registerServiceId, registerServiceStatus)
    )

}