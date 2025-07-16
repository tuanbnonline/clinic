package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import vn.vietlife.adminservice.business.category.service.impl.EmployeePartnerService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/employee-partners")
class EmployeePartnerController(
    private val employeePartnerService: EmployeePartnerService
) {

    @GetMapping("/{partnerId}/orgs")
    fun getEmployeePartnerOrgs(@PathVariable partnerId: Long, pageable: Pageable) =
        BaseResponse(employeePartnerService.getEmployeePartnerOrgs(partnerId, pageable))

    @PostMapping("/{partnerId}/orgs")
    fun createEmployeePartnerOrg(@PathVariable partnerId: Long, @RequestBody employeePartnerOrg: EmployeePartnerOrg) =
        BaseResponse(employeePartnerService.createEmployeePartnerOrg(partnerId, employeePartnerOrg))

    @PutMapping("/{partnerId}/orgs/{employeePartnerOrgId}")
    fun updateEmployeePartnerOrg(
        @PathVariable partnerId: Long,
        @PathVariable employeePartnerOrgId: Long,
        @RequestBody employeePartnerOrg: EmployeePartnerOrg
    ) = BaseResponse(
        employeePartnerService.updateEmployeePartnerOrg(
            partnerId,
            employeePartnerOrgId,
            employeePartnerOrg
        )
    )

    @DeleteMapping("/{partnerId}/orgs/{employeePartnerOrgId}")
    fun deleteEmployeePartnerOrg(
        @PathVariable partnerId: Long,
        @PathVariable employeePartnerOrgId: Long
    ) = BaseResponse(employeePartnerService.deleteEmployeePartnerOrg(partnerId, employeePartnerOrgId))

    @GetMapping("/{partnerId}/sales")
    fun getEmployeePartnerSales(@PathVariable partnerId: Long, pageable: Pageable) =
        BaseResponse(employeePartnerService.getEmployeePartnerSales(partnerId, pageable))

    @PostMapping("/{partnerId}/sales")
    fun createEmployeePartnerSale(
        @PathVariable partnerId: Long,
        @RequestBody employeePartnerSale: EmployeePartnerSale
    ) =
        BaseResponse(employeePartnerService.createEmployeePartnerSale(partnerId, employeePartnerSale))

    @PutMapping("/{partnerId}/sales/{employeePartnerSaleId}")
    fun updateEmployeePartnerSale(
        @PathVariable partnerId: Long,
        @PathVariable employeePartnerSaleId: Long,
        @RequestBody employeePartnerSale: EmployeePartnerSale
    ) = BaseResponse(
        employeePartnerService.updateEmployeePartnerSale(
            partnerId,
            employeePartnerSaleId,
            employeePartnerSale
        )
    )

    @DeleteMapping("/{partnerId}/sales/{employeePartnerSaleId}")
    fun deleteEmployeePartnerSale(
        @PathVariable partnerId: Long,
        @PathVariable employeePartnerSaleId: Long
    ) = BaseResponse(employeePartnerService.deleteEmployeePartnerSale(partnerId, employeePartnerSaleId))
}