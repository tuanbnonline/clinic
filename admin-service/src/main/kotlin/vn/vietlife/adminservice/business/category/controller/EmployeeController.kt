package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchEmployeeRequestDTO
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import vn.vietlife.adminservice.business.category.service.impl.EmployeeService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import vn.vietlife.utils.string.StringFormat

@RestController
@RequestMapping("$ENDPOINT_PREFIX/employees")
class EmployeeController(
    private val employeeService: EmployeeService
) {

    @GetMapping
    fun searchEmployees(search: SearchEmployeeRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(employeeService.search(search, pageable))
    }

    @GetMapping("/{employeeId}")
    fun getById(@PathVariable employeeId: Long) = BaseResponse(employeeService.findByEmployeeId(employeeId))

    @GetMapping("/collaborating-doctors")
    fun getCollaboratingDoctors(code: String, name: String, pageable: Pageable): BaseResponse {
        val codeQuery = StringFormat.addWildcards(code)
        val nameQuery = StringFormat.addWildcards(name)
        return BaseResponse(employeeService.getCollaboratingDoctors(codeQuery, nameQuery, pageable))
    }

    @GetMapping("/collaborating-doctor/{partnerId}/orgs")
    fun getEmployeePartnerOrgs(@PathVariable partnerId: Long, pageable: Pageable) =
        BaseResponse(employeeService.getEmployeePartnerOrgs(partnerId, pageable))

    @PostMapping("/collaborating-doctor/{partnerId}/orgs")
    fun createEmployeePartnerOrg(@PathVariable partnerId: Long, employeePartnerOrg: EmployeePartnerOrg) =
        employeeService.createEmployeePartnerOrg(partnerId, employeePartnerOrg)

    @PutMapping("/collaborating-doctor/{partnerId}/orgs/{employeePartnerOrgId}")
    fun updateEmployeePartnerOrg(
        @PathVariable partnerId: Long,
        @PathVariable employeePartnerOrgId: Long,
        employeePartnerOrg: EmployeePartnerOrg
    ) = employeeService.updateEmployeePartnerOrg(partnerId, employeePartnerOrgId, employeePartnerOrg)

    @GetMapping("/collaborating-doctor/{partnerId}/sales")
    fun getEmployeePartnerSales(@PathVariable partnerId: Long, pageable: Pageable) =
        BaseResponse(employeeService.getEmployeePartnerSales(partnerId, pageable))

    @PostMapping("/collaborating-doctor/{partnerId}/sales")
    fun createEmployeePartnerSale(@PathVariable partnerId: Long, employeePartnerSale: EmployeePartnerSale) =
        employeeService.createEmployeePartnerSale(partnerId, employeePartnerSale)

    @PutMapping("/collaborating-doctor/{partnerId}/sales/{employeePartnerSaleId}")
    fun updateEmployeePartnerSale(
        @PathVariable partnerId: Long,
        @PathVariable employeePartnerSaleId: Long,
        employeePartnerSale: EmployeePartnerSale
    ) = employeeService.updateEmployeePartnerSale(partnerId, employeePartnerSaleId, employeePartnerSale)
}