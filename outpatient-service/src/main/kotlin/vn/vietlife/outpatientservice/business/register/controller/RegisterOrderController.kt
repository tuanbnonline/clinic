package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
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
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.SearchOtherMedicalServiceOrdersListRequest
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.SearchRegisterServiceRequest
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.UpdateRegisterOrderRequest
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.StatusOtherMedicalServiceOrdersListRequest
import vn.vietlife.outpatientservice.business.register.dto.response.registerservice.RegisterServiceStatistics
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.service.RegisterOrderService
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.payload.BaseResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/register-order")
class RegisterOrderController(
    private val registerServiceService: RegisterOrderService,
    private val requestUtils: RequestUtils,
) {

    fun updateRegisterOrderExecuting(@RequestParam registerOrderIds: List<UUID>): Any {
        return BaseResponse(registerServiceService.updateRegisterOrderExecuting(registerOrderIds))
    }

}