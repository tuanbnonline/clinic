package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchEmployeeRequestDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import vn.vietlife.adminservice.business.category.exception.*
import vn.vietlife.adminservice.business.category.repository.EmployeePartnerOrgRepository
import vn.vietlife.adminservice.business.category.repository.EmployeePartnerSaleRepository
import vn.vietlife.adminservice.business.category.repository.EmployeeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.time.LocalDate

@Service
class EmployeeService(
    override val repository: EmployeeRepository,
    private val employeePartnerOrgRepository: EmployeePartnerOrgRepository,
    private val employeePartnerSaleRepository: EmployeePartnerSaleRepository,
    objectMapper: ObjectMapper
) : ACategoryService<Employee>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.EMPLOYEE

    fun search(search: SearchEmployeeRequestDTO, pageable: Pageable): Page<Employee> {
        return repository.search(search, pageable)
    }

    fun findByEmployeeId(employeeId: Long) = repository.findByEmployeeId(employeeId) ?: throw EmployeeNotFoundException(
        "employeeNotFound",
        "Employee not found"
    )

    fun getCollaboratingDoctors(code: String, name: String, pageable: Pageable) =
        repository.findCollaboratingDoctors(code, name, pageable)

    fun getEmployeePartnerOrgs(partnerId: Long, pageable: Pageable) =
        employeePartnerOrgRepository.findByPartnerId(partnerId, pageable)

    fun createEmployeePartnerOrg(partnerId: Long, employeePartnerOrg: EmployeePartnerOrg): EmployeePartnerOrg {
        employeePartnerOrg.partnerId = partnerId
        return employeePartnerOrgRepository.save(employeePartnerOrg)
    }

    fun updateEmployeePartnerOrg(
        partnerId: Long,
        employeePartnerOrgId: Long,
        employeePartnerOrg: EmployeePartnerOrg
    ): EmployeePartnerOrg {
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

    fun getEmployeePartnerSales(partnerId: Long, pageable: Pageable) =
        employeePartnerSaleRepository.findByPartnerId(partnerId, pageable)

    fun createEmployeePartnerSale(partnerId: Long, employeePartnerSale: EmployeePartnerSale): EmployeePartnerSale {
        employeePartnerSale.partnerId = partnerId
        return employeePartnerSaleRepository.save(employeePartnerSale)
    }

    fun updateEmployeePartnerSale(
        partnerId: Long,
        employeePartnerSaleId: Long,
        employeePartnerSale: EmployeePartnerSale
    ): EmployeePartnerSale {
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

    fun validateDate(fromDate: LocalDate?, toDate: LocalDate?) {
        if (fromDate == null) {
        }
    }
}
