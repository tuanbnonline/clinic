package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.PartnerOrgSearchRequest
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import vn.vietlife.adminservice.business.category.service.impl.EmployeePartnerService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/employee-partners")
class EmployeePartnerController(
    private val employeePartnerService: EmployeePartnerService
) {

    @GetMapping("/{partnerId}/orgs")
    fun getEmployeePartnerOrgs(@PathVariable partnerId: UUID, pageable: Pageable) =
        BaseResponse(employeePartnerService.getEmployeePartnerOrgs(partnerId, pageable))

    @PostMapping("/{partnerId}/orgs")
    fun createEmployeePartnerOrg(@PathVariable partnerId: UUID, @RequestBody employeePartnerOrg: EmployeePartnerOrg) =
        BaseResponse(employeePartnerService.createEmployeePartnerOrg(partnerId, employeePartnerOrg))

    @PutMapping("/{partnerId}/orgs/{employeePartnerOrgId}")
    fun updateEmployeePartnerOrg(
        @PathVariable partnerId: UUID,
        @PathVariable employeePartnerOrgId: UUID,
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
        @PathVariable partnerId: UUID,
        @PathVariable employeePartnerOrgId: UUID
    ) = BaseResponse(employeePartnerService.deleteEmployeePartnerOrg(partnerId, employeePartnerOrgId))

    @GetMapping("/{partnerId}/sales")
    fun getEmployeePartnerSales(@PathVariable partnerId: UUID, pageable: Pageable) =
        BaseResponse(employeePartnerService.getEmployeePartnerSales(partnerId, pageable))

    @PostMapping("/{partnerId}/sales")
    fun createEmployeePartnerSale(
        @PathVariable partnerId: UUID,
        @RequestBody employeePartnerSale: EmployeePartnerSale
    ) =
        BaseResponse(employeePartnerService.createEmployeePartnerSale(partnerId, employeePartnerSale))

    @PutMapping("/{partnerId}/sales/{employeePartnerSaleId}")
    fun updateEmployeePartnerSale(
        @PathVariable partnerId: UUID,
        @PathVariable employeePartnerSaleId: UUID,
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
        @PathVariable partnerId: UUID,
        @PathVariable employeePartnerSaleId: UUID
    ) = BaseResponse(employeePartnerService.deleteEmployeePartnerSale(partnerId, employeePartnerSaleId))

    @PostMapping("/orgs/search")
    fun getEmployeePartnerOrgList(
        @RequestBody request: PartnerOrgSearchRequest,
        pageable: Pageable
    ) = BaseResponse(
        employeePartnerService.getEmployeePartnerOrgList(
            request,
            pageable
        )
    )
}