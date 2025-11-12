package vn.vietlife.reportservice.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.register.dto.projection.RegisterProjection
import vn.vietlife.reportservice.register.dto.projection.RegisterServiceProjection
import java.util.*

interface RegisterReportRepository : JpaRepository<PrintReportEntity, UUID> {

    @Query(
        """
        select  p.code as patientCode,
                r.code as registerCode,
                p.full_name as patientName,
                gender.name as patientGender,
                p.full_address as patientAddress,
                r.register_date as registerDate,
                p.phone_number as patientPhonenumber,
                registerType.name as registerType,
                source.name as registerSource,
                reason.name as registerReason,
                r.register_note as registerNote,
                emp.full_name as registerEmpName
        from hms.register r 
            left join hms.patient p on r.patient_id = p.id
            left join system.sys_category gender on p.gender = gender.id and gender.is_deleted = false
            left join system.sys_category reason on r.reason = reason.id and reason.is_deleted = false
            left join system.sys_category registerType on r.register_type = registerType.id and registerType.is_deleted = false
            left join system.sys_category source on r.resource_visit = source.id and source.is_deleted = false
            left join system.sys_employee emp on r.register_emp_id = emp.id and emp.is_deleted = false
            
        where r.id = :registerId
    """, nativeQuery = true
    )
    fun getRegisterGeneral(registerId: UUID): RegisterProjection

    @Query(
        """
        select rs.*, priceType.name as priceTypeName,
            service.name as serviceName,
            dept.name as deptServiceName,
            serviceType.name as serviceTypeName,
            serviceType.code as serviceTypeCode,
            service.unit_name as unitName,
            serviceGroup.name as serviceGroupName,
            rs.user_service as userService,
            emp.full_name as userServiceName,
            coalesce(rs.price*rs.quantity,0) as payment
        from hms.register_service rs
        left join system.sys_category priceType on rs.type_price_id = priceType.id and priceType.is_deleted = false
        left join system.sys_category serviceType on serviceType.id = rs.service_type_id and serviceType.is_deleted = false
        left join system.sys_service_group serviceGroup on serviceGroup.id = rs.service_group_id and serviceGroup.is_deleted = false
        left join system.sys_service service on service.id = rs.service_id and service.is_deleted = false
        left join system.sys_department dept on rs.dept_service = dept.id and dept.is_deleted = false
        left join system.sys_employee emp on rs.user_service = emp.id and emp.is_deleted = false
        left join hms.exam ex on ex.id = rs.exam_id and ex.is_deleted = false
        where rs.register_id = :registerId
        and rs.is_deleted = false
    """, nativeQuery = true
    )
    fun getRegisterServices(
        registerId: UUID,
    ): List<RegisterServiceProjection>
}