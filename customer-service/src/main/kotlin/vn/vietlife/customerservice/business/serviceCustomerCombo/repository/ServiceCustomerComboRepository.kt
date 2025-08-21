package vn.vietlife.customerservice.business.serviceCustomerCombo.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request.SearchServiceCustomerComboRequestDTO
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection.ServiceCustomerComboProjection
import vn.vietlife.customerservice.business.serviceCustomerCombo.entity.ServiceComboCustomer
import java.util.*

interface ServiceCustomerComboRepository : JpaRepository<ServiceComboCustomer, UUID> {

    @Query(
        """
        SELECT 
              scc.id AS id,
              p.code            as customerCode,
               p.full_name       as customerName,
               gender.name       as customerGender,
               p.year_of_birth   as customerYearOfBirth,
               p.full_address    as customerFullAdd,
               sc.name           as comboName,
               sc.code            as comboCode,
               scc.price_sell    as priceSell,
               e.full_name       as employeeName,
               scc.contract_time AS contractTime,
               scc.active_time   as activeTime,
               scc.expire_time   as expiredTime,
               scc.is_active     as isActive,
               :#{#search.status} AS status
        FROM hms.service_combo_customer scc
             LEFT JOIN hms.patient p ON scc.customer_id = p.id AND p.is_deleted = false AND p.is_active = true
             LEFT JOIN system.sys_category gender
                       ON p.gender = gender.id AND gender.is_deleted = false AND gender.is_active = true
             LEFT JOIN system.sys_service_combo sc ON scc.combo_id = sc.id AND sc.is_deleted = false AND sc.is_active = true
             LEFT JOIN system.sys_employee e ON scc.employee_id = e.id AND e.is_deleted = false AND e.is_active = true
         WHERE scc.is_deleted = false
         AND (COALESCE(:#{#search.patientCode}, NULL) IS NULL OR p.code = :#{#search.patientCode})
         AND (COALESCE(:#{#search.patientId}, NULL) IS NULL OR scc.customer_id = :#{#search.patientId})
         AND (COALESCE(:#{#search.patientName}, NULL) IS NULL OR LOWER(p.full_name) ILIKE LOWER(CONCAT('%', :#{#search.patientName}, '%')))
         AND (COALESCE(:#{#search.employeeId}, NULL) IS NULL OR e.id = :#{#search.employeeId})
         AND (COALESCE(:#{#search.comboName}, NULL) IS NULL OR sc.name = :#{#search.comboName})
         AND (COALESCE(:#{#search.activeDateFrom}, NULL) IS NULL OR scc.active_time >= :#{#search.activeDateFrom})
         AND (COALESCE(:#{#search.activeDateTo}, NULL) IS NULL OR scc.active_time <= :#{#search.activeDateTo})
         AND (COALESCE(:#{#search.expiredDateFrom}, NULL) IS NULL OR scc.expire_time >= :#{#search.expiredDateFrom})
         AND (COALESCE(:#{#search.expiredDateTo}, NULL) IS NULL OR scc.expire_time <= :#{#search.expiredDateTo})
         AND (COALESCE(:#{#search.contractDateFrom}, NULL) IS NULL OR scc.contract_time >= :#{#search.contractDateFrom})
         AND (COALESCE(:#{#search.contractDateTo}, NULL) IS NULL OR scc.contract_time <= :#{#search.contractDateTo})
         AND (COALESCE(:#{#search.isActive}, NULL) IS NULL OR scc.is_active = :#{#search.isActive})
         AND (COALESCE(:#{#search.status}, NULL) IS NULL OR (
                                case when :#{#search.status} = 0 then CURRENT_TIMESTAMP <scc.active_time OR scc.active_time is null
                                    when :#{#search.status} = 2 then scc.expire_time <=CURRENT_TIMESTAMP OR scc.expire_time is null
                                    when :#{#search.status} = 1 then (CURRENT_TIMESTAMP >=scc.active_time OR scc.active_time is null) 
                                            AND (CURRENT_TIMESTAMP <= scc.expire_time OR scc.expire_time is null)
                                    else false
                                end 
                                )
             )
    """, nativeQuery = true
    )
    fun search(search: SearchServiceCustomerComboRequestDTO, pageable: Pageable): Page<ServiceCustomerComboProjection>

    fun findFirstByIdAndIsDeleted(
        id: UUID,
        isDeleted: Boolean = false
    ): ServiceComboCustomer?
}