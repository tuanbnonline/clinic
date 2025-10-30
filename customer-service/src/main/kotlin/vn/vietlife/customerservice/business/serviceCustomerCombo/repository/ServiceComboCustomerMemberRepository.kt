package vn.vietlife.customerservice.business.serviceCustomerCombo.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection.ServiceComboCustomerMemberProjection
import vn.vietlife.customerservice.business.serviceCustomerCombo.entity.ServiceComboCustomerMember
import java.util.UUID

interface ServiceComboCustomerMemberRepository : JpaRepository<ServiceComboCustomerMember, UUID> {

    @Query(
        """
        select 
               sccm.id as serviceComboCustomerMemberId,
               scc.id as serviceComboCustomerId,
               p.code            as customerCode,
               p.full_name       as customerName,
               gender.name       as customerGender,
               gender.id         as customerGenderId,
               p.year_of_birth   as customerYearOfBirth,
               p.date_of_birth   as customerDateOfBirth,
               p.full_address    as customerFullAdd,
               p.email           as customerEmail,
               p.phone_number    as customerPhoneNumber,
               national.name     as customerNational,
               national.id       as customerNationalId,
               sc.name           as comboName,
               sc.code           as comboCode,
               sc.id             as comboId,
               scc.price_sell    as priceSell,
               e.full_name       as employeeName,
               scc.contract_time as contractTime,
               scc.contract_number as contractNumber,
               scc.active_time   as activeTime,
               scc.expire_time   as expiredTime,
               scc.is_active     as isActive,
               scc.payment_status  as paymentStatus,
               sccm.is_main_customer as isMainCustomer
        from hms.service_combo_customer_member sccm
             left join hms.service_combo_customer scc on scc.id = sccm.service_combo_customer_id and scc.is_deleted = false and scc.is_active = true
             left join hms.patient p on sccm.customer_id = p.id and p.is_deleted = false and p.is_active = true
             left join system.sys_category gender
                       on p.gender = gender.id and gender.is_deleted = false and gender.is_active = true
             left join system.sys_service_combo sc on scc.combo_id = sc.id and sc.is_deleted = false and sc.is_active = true
             left join system.sys_employee e on scc.employee_id = e.id and e.is_deleted = false and e.is_active = true
             left join system.sys_category national on p.national_id = national.id and national.is_deleted = false and national.is_active = true
         where sccm.is_deleted = false
         and sccm.is_active = true
         and (coalesce(:serviceComboCustomerId, null) is null or sccm.service_combo_customer_id = :serviceComboCustomerId)
         order by sccm.created_at desc 
    """, nativeQuery = true
    )
    fun list(serviceComboCustomerId: UUID, pageable: Pageable): Page<ServiceComboCustomerMemberProjection>


    @Query(
        value = """
        SELECT COUNT(*) > 0
        FROM hms.service_combo_customer_member sccm
        WHERE sccm.service_combo_customer_id = :serviceComboCustomerId
        AND sccm.is_main_customer = true
        AND sccm.is_deleted = false
        AND sccm.is_active = true
    """,
        nativeQuery = true
    )
    fun checkHasMainCustomer(serviceComboCustomerId: UUID?): Boolean

    @Query(
        value = """
        select 
               sccm.id as serviceComboCustomerMemberId,
               scc.id as serviceComboCustomerId,
               p.code            as customerCode,
               p.full_name       as customerName,
               gender.name       as customerGender,
               gender.id         as customerGenderId,
               p.year_of_birth   as customerYearOfBirth,
               p.date_of_birth   as customerDateOfBirth,
               p.full_address    as customerFullAdd,
               p.email           as customerEmail,
               p.phone_number    as customerPhoneNumber,
               national.name     as customerNational,
               national.id       as customerNationalId,
               sc.name           as comboName,
               sc.code           as comboCode,
               sc.id             as comboId,
               scc.price_sell    as priceSell,
               e.full_name       as employeeName,
               scc.contract_time as contractTime,
               scc.contract_number as contractNumber,
               scc.active_time   as activeTime,
               scc.expire_time   as expiredTime,
               scc.is_active     as isActive,
               scc.payment_status  as paymentStatus,
               sccm.is_main_customer as isMainCustomer
        from hms.service_combo_customer_member sccm
             left join hms.service_combo_customer scc on scc.id = sccm.service_combo_customer_id and scc.is_deleted = false and scc.is_active = true
             left join hms.patient p on sccm.customer_id = p.id and p.is_deleted = false and p.is_active = true
             left join system.sys_category gender
                       on p.gender = gender.id and gender.is_deleted = false and gender.is_active = true
             left join system.sys_service_combo sc on scc.combo_id = sc.id and sc.is_deleted = false and sc.is_active = true
             left join system.sys_employee e on scc.employee_id = e.id and e.is_deleted = false and e.is_active = true
             left join system.sys_category national on p.national_id = national.id and national.is_deleted = false and national.is_active = true
         where sccm.is_deleted = false
         and sccm.is_active = true
         and (coalesce(:serviceComboCustomerMemberId, null) is null or sccm.id = :serviceComboCustomerMemberId)
    """,
        nativeQuery = true
    )
    fun detail(serviceComboCustomerMemberId: UUID?): ServiceComboCustomerMemberProjection

    @Query(
        value = """
        SELECT COUNT(*) > 0
        FROM hms.service_combo_customer_member sccm
        WHERE sccm.customer_id = :customerId
        AND sccm.service_combo_customer_id = :serviceComboCustomerId
        AND sccm.is_deleted = false
        AND sccm.is_active = true
    """,
        nativeQuery = true
    )
    fun checkDuplicate(customerId: UUID?, serviceComboCustomerId: UUID?): Boolean

}