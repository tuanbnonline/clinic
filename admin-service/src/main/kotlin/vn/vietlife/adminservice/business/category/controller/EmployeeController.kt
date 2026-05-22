package vn.vietlife.adminservice.business.category.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.adminservice.business.category.dto.request.DoctorCooperateSearchRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchCollaboratingDoctorRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchEmployeeRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchListEmployeeSaleLineRequest
import vn.vietlife.adminservice.business.category.dto.response.CollaboratingDoctorProjection
import vn.vietlife.adminservice.business.category.dto.response.CollaboratingDoctorSaleLineProjection
import vn.vietlife.adminservice.business.category.service.impl.EmployeeService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import vn.vietlife.utils.string.StringFormat
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/employees")
class EmployeeController(
    private val employeeService: EmployeeService,
) {

    @GetMapping
    fun searchEmployees(search: SearchEmployeeRequestDTO, pageable: Pageable) =
        BaseResponse(employeeService.search(search, pageable))


    @GetMapping("/{employeeId}")
    fun getById(@PathVariable employeeId: UUID) = BaseResponse(employeeService.findByEmployeeId(employeeId))

    @GetMapping("/collaborating-doctors")
    fun getCollaboratingDoctors(
        code: String,
        name: String,
        pageable: Pageable,
    ): BaseResponse<Page<CollaboratingDoctorProjection>> {
        val codeQuery = StringFormat.addWildcards(code)
        val nameQuery = StringFormat.addWildcards(name)
        return BaseResponse(employeeService.getCollaboratingDoctors(codeQuery, nameQuery, pageable))
    }

    @GetMapping("/collaborating-doctors-simple")
    fun getCollaboratingDoctorsSimple(
        search: SearchEmployeeRequestDTO, pageable: Pageable,
    ) = BaseResponse(employeeService.getEmployeeCollaboratingDoctor(search, pageable))

    @GetMapping("/collaborating-doctors/{id}")
    fun getCollaboratingDoctorById(
        @PathVariable id: UUID,
    ) = BaseResponse(employeeService.getCollaboratingDoctorsById(id))


    @GetMapping("/doctors")
    fun getDoctors() = BaseResponse(employeeService.getDoctors())

    @GetMapping("/getListUser")
    fun getListUser() = BaseResponse(employeeService.getListUserToPacs())

    @GetMapping("site-id-login/{siteId}")
    fun getBySiteIdLogin(@PathVariable siteId: UUID) = BaseResponse(employeeService.getBySiteIdLogin(siteId))

    @GetMapping("collaborating-doctors/export")
    fun export(searchModel: SearchCollaboratingDoctorRequest, response: HttpServletResponse) =
        employeeService.exportJdbcStreaming(searchModel, response)

    @PostMapping("/sale-line")
    fun getListEmployeeBySaleLine(
        @RequestBody searchModel: SearchListEmployeeSaleLineRequest, pageable: Pageable,
    ) = BaseResponse(employeeService.getListEmployeeBySaleLine(searchModel, pageable))

    @PostMapping("/collaborating-doctors/sale-line/search")
    fun getCollaboratingDoctorsSaleLine(
        @RequestBody search: DoctorCooperateSearchRequest,
        pageable: Pageable,
    ): BaseResponse<Page<CollaboratingDoctorSaleLineProjection>> {
        return BaseResponse(employeeService.getCollaboratingDoctorsSaleLine(search, pageable))
    }
}