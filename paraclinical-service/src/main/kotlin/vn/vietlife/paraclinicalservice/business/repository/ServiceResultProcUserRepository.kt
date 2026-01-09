package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.business.dto.response.SurgeryProcedureResultUser
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultProcUser
import java.util.*

@Repository
interface ServiceResultProcUserRepository : JpaRepository<ServiceResultProcUser, UUID> {
    fun deleteAllByServiceResultProcId(serviceResultProcId: UUID)
    fun deleteAllByServiceDetailId(registerServiceId: UUID): Int

    @Query(
        """
        select srpu.*,role.name as roleName,emp.full_name as employeeName,proTitle.name as proTitleName
        from hms.service_result_proc_user srpu 
            left join system.sys_category role on srpu.role_id = role.id and role.is_deleted = false and role.is_active = true
            left join system.sys_employee emp on srpu.employee_id = emp.id and emp.is_deleted = false and emp.is_active = true
            left join system.sys_category proTitle on emp.pro_title_id = proTitle.id and proTitle.is_deleted = false and proTitle.is_active = true
        where srpu.service_result_proc_id = :serviceResultProcId
    """, nativeQuery = true
    )
    fun findByServiceResultProcUserId(serviceResultProcId: UUID):
            MutableList<SurgeryProcedureResultUser>

    @Query(
        """
        select srpu.*,role.name as roleName,emp.full_name as employeeName,proTitle.name as proTitleName
        from hms.service_result_proc_user srpu 
            left join system.sys_category role on srpu.role_id = role.id and role.is_deleted = false and role.is_active = true
            left join system.sys_employee emp on srpu.employee_id = emp.id and emp.is_deleted = false and emp.is_active = true
            left join system.sys_category proTitle on emp.pro_title_id = proTitle.id and proTitle.is_deleted = false and proTitle.is_active = true
        where srpu.service_detail_id = :registerServiceId
    """, nativeQuery = true
    )
    fun findByRegisterServiceId(registerServiceId: UUID): MutableList<SurgeryProcedureResultUser>
}