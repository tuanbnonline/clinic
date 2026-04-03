package vn.vietlife.adminservice.mobile.business.doctor.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.mobile.business.doctor.dto.response.SearchDoctorProjection
import vn.vietlife.core.constant.FixedCategoryCode
import java.util.UUID

@Repository
interface MobileDoctorRepository : JpaRepository<Employee, UUID> {

    @Query(
        value = """
            SELECT employee.id,
               employee.code,
               employee.name,
               employee.full_name as fullName
            FROM system.sys_employee employee
             LEFT JOIN system.sys_category category
               ON category.id = employee.pro_title_id
             WHERE employee.is_deleted = false
             AND employee.is_active = true
             AND category.code = :doctorCode
             ORDER BY employee.order_num DESC, employee.full_name ASC
        """,
        nativeQuery = true
    )
    fun search(
        pageable: Pageable,
        doctorCode: String = FixedCategoryCode.EMPLOYEE_DOCTOR_TITLE_CODE.code
    ): Page<SearchDoctorProjection>

}