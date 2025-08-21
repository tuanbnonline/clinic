package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.EmployeeSpecialtyDTO
import vn.vietlife.adminservice.business.category.entity.EmployeeSpecialty


@Repository
interface EmployeeSpecialtyRepository : ICategoryRepository<EmployeeSpecialty> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.EmployeeSpecialtyDTO(
            c, e.name, "specialtyName"
        )
        FROM EmployeeSpecialty c
            LEFT JOIN Employee e ON c.employeeId = e.id AND e.isActive = true AND e.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<EmployeeSpecialtyDTO>
}