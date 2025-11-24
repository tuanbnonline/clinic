package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.EmployeeSpecialityProjection
import vn.vietlife.adminservice.business.category.dto.response.EmployeeSpecialtyDTO
import vn.vietlife.adminservice.business.category.entity.EmployeeSpecialty
import java.util.UUID


@Repository
interface EmployeeSpecialtyRepository : ICategoryRepository<EmployeeSpecialty> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.EmployeeSpecialtyDTO(
            c, e.name, "specialtyName"
        )
        from EmployeeSpecialty c
            left join Employee e on c.employeeId = e.id and e.isActive = true and e.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<EmployeeSpecialtyDTO>

    @Query(
        """
         SELECT
             ses.id,
             ses.employee_id as employeeId,
             ses.specialty_id as specialityId,
             scat_speciality.name as specialityName
         FROM system.sys_employee_specialty ses
         LEFT JOIN system.sys_employee se ON se.id = ses.employee_id
         LEFT JOIN system.sys_category scat_speciality ON scat_speciality.id = ses.specialty_id AND scat_speciality.group_code = :categoryGroupCode
         WHERE se.is_active = TRUE
         AND se.is_deleted = FALSE
         AND scat_speciality.is_active = TRUE
         AND scat_speciality.is_deleted = FALSE
         AND ses.employee_id = :employeeId
    """, nativeQuery = true
    )
    fun getEmployeeSpecialityByEmployeeId(
        employeeId: UUID,
        categoryGroupCode: String,
    ): List<EmployeeSpecialityProjection>
}