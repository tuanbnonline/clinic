package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.PartnerOrgSearchRequest
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import vn.vietlife.adminservice.business.category.exception.EmployeePartnerOrgNotFoundException
import vn.vietlife.adminservice.business.category.exception.EmployeePartnerOrgValidateException
import vn.vietlife.adminservice.business.category.exception.EmployeePartnerSaleNotFoundException
import vn.vietlife.adminservice.business.category.exception.EmployeePartnerSaleValidateException
import vn.vietlife.adminservice.business.category.repository.EmployeePartnerOrgRepository
import vn.vietlife.adminservice.business.category.repository.EmployeePartnerSaleRepository
import java.time.LocalDate
import java.util.*

@Service
class EmployeePartnerService(
    private val employeePartnerOrgRepository: EmployeePartnerOrgRepository,
    private val employeePartnerSaleRepository: EmployeePartnerSaleRepository,
) {
    fun getEmployeePartnerOrgs(partnerId: UUID, pageable: Pageable) =
        employeePartnerOrgRepository.findByPartnerIdAndIsDeletedFalseOrderByStartDate(partnerId, pageable)

    fun createEmployeePartnerOrg(partnerId: UUID, employeePartnerOrg: EmployeePartnerOrg): EmployeePartnerOrg {
        validateDate(employeePartnerOrg.startDate, employeePartnerOrg.endDate, { code, msg ->
            EmployeePartnerOrgValidateException(code, msg)
        })
        employeePartnerOrg.partnerId = partnerId
        return employeePartnerOrgRepository.save(employeePartnerOrg)
    }

    fun updateEmployeePartnerOrg(
        partnerId: UUID,
        employeePartnerOrgId: UUID,
        employeePartnerOrg: EmployeePartnerOrg
    ): EmployeePartnerOrg {
        validateDate(employeePartnerOrg.startDate, employeePartnerOrg.endDate, { code, msg ->
            EmployeePartnerOrgValidateException(code, msg)
        })

        val savedEmployeePartnerOrg =
            employeePartnerOrgRepository.findById(employeePartnerOrgId).orElseThrow {
                EmployeePartnerOrgNotFoundException(
                    "employeePartnerOrgNotFound",
                    "Employee partner org not found"
                )
            }
        if (savedEmployeePartnerOrg.partnerId != partnerId) {
            throw EmployeePartnerOrgValidateException("parentIdNotMatch", "Employee partner org parent id not match")
        }
        employeePartnerOrg.partnerId = savedEmployeePartnerOrg.partnerId

        return employeePartnerOrgRepository.save(employeePartnerOrg)
    }

    fun deleteEmployeePartnerOrg(partnerId: UUID, employeePartnerOrgId: UUID) {
        val employeePartnerOrg =
            employeePartnerOrgRepository.findById(employeePartnerOrgId).orElseThrow {
                EmployeePartnerOrgNotFoundException(
                    "employeePartnerOrgNotFound",
                    "Employee partner org not found"
                )
            }
        if (employeePartnerOrg.partnerId != partnerId) {
            throw EmployeePartnerOrgValidateException("parentIdNotMatch", "Employee partner org parent id not match")
        }
        employeePartnerOrg.isDeleted = true
        employeePartnerOrgRepository.save(employeePartnerOrg)
    }

    fun getEmployeePartnerSales(partnerId: UUID, pageable: Pageable) =
        employeePartnerSaleRepository.getEmployeePartnerSaleByEmployeeId(partnerId, pageable)

    fun createEmployeePartnerSale(partnerId: UUID, employeePartnerSale: EmployeePartnerSale): EmployeePartnerSale {
        validateDate(employeePartnerSale.startDate, employeePartnerSale.endDate, { code, msg ->
            EmployeePartnerSaleValidateException(code, msg)
        })
        employeePartnerSale.partnerId = partnerId
        return employeePartnerSaleRepository.save(employeePartnerSale)
    }

    fun updateEmployeePartnerSale(
        partnerId: UUID,
        employeePartnerSaleId: UUID,
        employeePartnerSale: EmployeePartnerSale
    ): EmployeePartnerSale {
        validateDate(employeePartnerSale.startDate, employeePartnerSale.endDate, { code, msg ->
            EmployeePartnerSaleValidateException(code, msg)
        })

        val savedEmployeePartnerSale =
            employeePartnerSaleRepository.findById(employeePartnerSaleId).orElseThrow {
                EmployeePartnerSaleNotFoundException(
                    "employeePartnerSaleNotFound",
                    "Employee partner sale not found"
                )
            }
        if (savedEmployeePartnerSale.partnerId != partnerId) {
            throw EmployeePartnerSaleValidateException("parentIdNotMatch", "Employee partner sale parent id not match")
        }
        employeePartnerSale.partnerId = savedEmployeePartnerSale.partnerId

        return employeePartnerSaleRepository.save(employeePartnerSale)
    }

    fun deleteEmployeePartnerSale(partnerId: UUID, employeePartnerSaleId: UUID) {
        val employeePartnerSale =
            employeePartnerSaleRepository.findById(employeePartnerSaleId).orElseThrow {
                EmployeePartnerSaleNotFoundException(
                    "employeePartnerSaleNotFound",
                    "Employee partner sale not found"
                )
            }
        if (employeePartnerSale.partnerId != partnerId) {
            throw EmployeePartnerSaleValidateException("parentIdNotMatch", "Employee partner sale parent id not match")
        }
        employeePartnerSale.isDeleted = true
        employeePartnerSaleRepository.save(employeePartnerSale)
    }

    fun validateDate(
        fromDate: LocalDate?,
        toDate: LocalDate?,
        exceptionFactory: (code: String, message: String) -> RuntimeException
    ) {
        if (fromDate == null) {
            throw exceptionFactory("fromDateEmpty", "From date is empty")
        }
        if (fromDate.isAfter(LocalDate.now())) {
            throw exceptionFactory("fromDateAfterNow", "From date is after now")
        }
        if (toDate != null && fromDate.isAfter(toDate)) {
            throw exceptionFactory("fromDateAfterToDate", "From date is after to date")
        }
    }

    fun getEmployeePartnerOrgList(request: PartnerOrgSearchRequest, pageable: Pageable) =
        employeePartnerOrgRepository.getEmployeePartnerOrgList(request, pageable)
}