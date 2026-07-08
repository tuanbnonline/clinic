package vn.vietlife.customerservice.business.serviceCustomerCombo.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.customer.CustomerPaymentStatus
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request.SearchServiceCustomerComboRequestDTO
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.ServiceComboCustomerAmount
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.ServiceComboCustomerResponse
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection.ServiceComboProjection
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection.ServiceCustomerComboProjection
import vn.vietlife.customerservice.business.serviceCustomerCombo.entity.ServiceComboCustomer
import java.util.*

interface ServiceCustomerComboRepository : JpaRepository<ServiceComboCustomer, UUID>, ServiceCustomerComboRepositoryCustom {

    @Query(
        """
        select 
              scc.id as id,
              p.code            as customerCode,
               p.full_name       as customerName,
               gender.name       as customerGender,
               p.year_of_birth   as customerYearOfBirth,
               p.full_address    as customerFullAdd,
               sc.name           as comboName,
               sc.code            as comboCode,
               scc.price_sell    as priceSell,
               e.full_name       as employeeName,
               scc.contract_time as contractTime,
               scc.active_time   as activeTime,
               scc.expire_time   as expiredTime,
               scc.is_active     as isActive,
               scc.payment_status  as paymentStatus,
               :#{#search.status} as status
        from hms.service_combo_customer scc
             join hms.patient p on scc.customer_id = p.id and p.is_deleted = false and p.is_active = true
             left join system.sys_category gender
                       on p.gender = gender.id and gender.is_deleted = false and gender.is_active = true
             left join system.sys_service_combo sc on scc.combo_id = sc.id and sc.is_deleted = false and sc.is_active = true
             left join system.sys_employee e on scc.employee_id = e.id and e.is_deleted = false and e.is_active = true
         where scc.is_deleted = false
         and (coalesce(:#{#search.patientCode},null) is null or p.code = :#{#search.patientCode} )
         and (coalesce(:#{#search.patientId},null) is null or scc.customer_id = :#{#search.patientId} )
         and (coalesce(:#{#search.patientName},null) is null or lower(p.full_name) like concat('%',lower(:#{#search.patientName}),'%'))
         and (coalesce(:#{#search.employeeId},null) is null or e.id = :#{#search.employeeId} )
         and (coalesce(:#{#search.comboName},null) is null or sc.name = :#{#search.comboName} )
         and (coalesce(:#{#search.activeDateFrom},null) is null or scc.active_time >= :#{#search.activeDateFrom} )
         and (coalesce(:#{#search.activeDateTo},null) is null or scc.active_time <= :#{#search.activeDateTo} )
         and (coalesce(:#{#search.expiredDateFrom},null) is null or scc.expire_time >= :#{#search.expiredDateFrom} )
         and (coalesce(:#{#search.expiredDateTo},null) is null or scc.expire_time <= :#{#search.expiredDateTo} )
         and (coalesce(:#{#search.contractDateFrom},null) is null or scc.contract_time >= :#{#search.contractDateFrom} )
         and (coalesce(:#{#search.contractDateTo},null) is null or scc.contract_time <= :#{#search.contractDateTo} )
         and (coalesce(:#{#search.isActive},null) is null or scc.is_active = :#{#search.isActive} )
         and (coalesce(:#{#search.serviceCustomerComboId},null) is null or scc.id = :#{#search.serviceCustomerComboId} )
         and (coalesce(:#{#search.status},null) is null or (
                                case when :#{#search.status} = 0 then CURRENT_TIMESTAMP <scc.active_time or scc.active_time is null
                                    when :#{#search.status} = 2 then scc.expire_time <=CURRENT_TIMESTAMP or scc.expire_time is null
                                    when :#{#search.status} = 1 then (CURRENT_TIMESTAMP >=scc.active_time or scc.active_time is null) 
                                            and (CURRENT_TIMESTAMP <= scc.expire_time or scc.expire_time is null)
                                    else false
                                end 
                                )
             )
    """, nativeQuery = true
    )
    fun search(search: SearchServiceCustomerComboRequestDTO, pageable: Pageable): Page<ServiceCustomerComboProjection>

    @Query(
        """
        select 
              scc.id as id,
              p.code            as customerCode,
               p.full_name       as customerName,
               gender.name       as customerGender,
               p.year_of_birth   as customerYearOfBirth,
               p.full_address    as customerFullAdd,
               sc.name           as comboName,
               sc.code            as comboCode,
               scc.price_sell    as priceSell,
               e.full_name       as employeeName,
               scc.contract_time as contractTime,
               scc.active_time   as activeTime,
               scc.expire_time   as expiredTime,
               scc.is_active     as isActive,
               scc.payment_status  as paymentStatus,
               :#{#search.status} as status,
               sccm.is_main_customer as isMainCustomer
        from hms.service_combo_customer scc
             left join hms.patient p on scc.customer_id = p.id and p.is_deleted = false and p.is_active = true
             left join system.sys_category gender
                       on p.gender = gender.id and gender.is_deleted = false and gender.is_active = true
             left join system.sys_service_combo sc on scc.combo_id = sc.id and sc.is_deleted = false and sc.is_active = true
             left join system.sys_employee e on scc.employee_id = e.id and e.is_deleted = false and e.is_active = true
             left join hms.service_combo_customer_member sccm on scc.id = sccm.service_combo_customer_id and sccm.is_deleted = false
         where scc.is_deleted = false
         and (coalesce(:#{#search.patientCode},null) is null or p.code = :#{#search.patientCode} )
         and (coalesce(:#{#search.patientId},null) is null or sccm.customer_id = :#{#search.patientId} )
         and (coalesce(:#{#search.patientName},null) is null or lower(p.full_name) like concat('%',lower(:#{#search.patientName}),'%'))
         and (coalesce(:#{#search.employeeId},null) is null or e.id = :#{#search.employeeId} )
         and (coalesce(:#{#search.comboName},null) is null or sc.name = :#{#search.comboName} )
         and (coalesce(:#{#search.activeDateFrom},null) is null or scc.active_time >= :#{#search.activeDateFrom} )
         and (coalesce(:#{#search.activeDateTo},null) is null or scc.active_time <= :#{#search.activeDateTo} )
         and (coalesce(:#{#search.expiredDateFrom},null) is null or scc.expire_time >= :#{#search.expiredDateFrom} )
         and (coalesce(:#{#search.expiredDateTo},null) is null or scc.expire_time <= :#{#search.expiredDateTo} )
         and (coalesce(:#{#search.contractDateFrom},null) is null or scc.contract_time >= :#{#search.contractDateFrom} )
         and (coalesce(:#{#search.contractDateTo},null) is null or scc.contract_time <= :#{#search.contractDateTo} )
         and (coalesce(:#{#search.isActive},null) is null or scc.is_active = :#{#search.isActive} )
         and (coalesce(:#{#search.serviceCustomerComboId},null) is null or scc.id = :#{#search.serviceCustomerComboId} )
         and (coalesce(:#{#search.status},null) is null or (
                                case when :#{#search.status} = 0 then CURRENT_TIMESTAMP <scc.active_time or scc.active_time is null
                                    when :#{#search.status} = 2 then scc.expire_time <=CURRENT_TIMESTAMP or scc.expire_time is null
                                    when :#{#search.status} = 1 then (CURRENT_TIMESTAMP >=scc.active_time or scc.active_time is null) 
                                            and (CURRENT_TIMESTAMP <= scc.expire_time or scc.expire_time is null)
                                    else false
                                end 
                                )
             )
    """, nativeQuery = true
    )
    fun searchWithMember(
        search: SearchServiceCustomerComboRequestDTO,
        pageable: Pageable,
    ): Page<ServiceCustomerComboProjection>

    fun findFirstByIdAndIsDeleted(
        id: UUID,
        isDeleted: Boolean = false
    ): ServiceComboCustomer?

    @Query(
        """
        SELECT scc.id              AS id,
       scc.contract_number AS contractNumber,
       sc.name             AS comboName
FROM hms.service_combo_customer scc
         LEFT JOIN system.sys_service_combo sc ON scc.combo_id = sc.id AND sc.is_deleted = FALSE AND sc.is_active = TRUE
WHERE scc.is_deleted = FALSE
  -- QC-CRUD #5: cột là enum hms.customer_payment_status, so sánh "= 1" (ordinal) gây
  -- "operator does not exist"; 1 = PAID theo thứ tự UNPAID/PAID/PARTIALLY_PAID
  AND scc.payment_status = cast('PAID' as hms.customer_payment_status)
  AND scc.active_time <= CURRENT_TIMESTAMP
  AND scc.expire_time >= CURRENT_TIMESTAMP
  AND scc.customer_id = :patientId
  AND (cast(:siteId as uuid) IS NULL
    OR scc.site_id = cast(:siteId as uuid))
    """, nativeQuery = true
    )
    fun findByPatientId(patientId: UUID, siteId: UUID?): List<ServiceComboCustomerResponse>

    @Query(
        """
        select sc.id,sc.name
        from hms.service_combo_customer scc 
            left join system.sys_service_combo sc on sc.id = scc.combo_id and sc.is_deleted = false and sc.is_active = true
        where scc.is_deleted = false and scc.is_active = true
        and scc.id in (:ids)
    """, nativeQuery = true
    )
    fun getAllServiceComboByServiceCustomerComboIds(ids: List<UUID>): List<ServiceComboProjection>

    @Query(
        """
        SELECT scc.id AS serviceComboCustomerId,
        scc.price_sell AS priceCell, 
        scc.price_base AS priceBase
        FROM hms.service_combo_customer scc
        WHERE scc.id = :serviceComboCustomerId
        AND scc.payment_status = cast(:#{#paymentStatus.name} as hms.customer_payment_status )
    """, nativeQuery = true
    )
    fun getTotalAmountByServiceComboCustomerId(
        serviceComboCustomerId: UUID,
        paymentStatus: CustomerPaymentStatus = CustomerPaymentStatus.UNPAID
    ): ServiceComboCustomerAmount?


    @Query(
        value = """
        select 
               scc.id as id,
               p.full_name       as customerName,
               sc.code           as comboCode,
               sc.name           as comboName,
               sc.id             as comboId,
               scc.contract_number as contractNumber,
               scc.is_active as isActive
        from hms.service_combo_customer scc
             left join hms.patient p on scc.customer_id = p.id and p.is_deleted = false and p.is_active = true
             left join system.sys_service_combo sc on scc.combo_id = sc.id and sc.is_deleted = false and sc.is_active = true
         where scc.is_deleted = false
         and (coalesce(:serviceComboCustomerId, null) is null or scc.id = :serviceComboCustomerId)
    """,
        nativeQuery = true
    )
    fun getServiceComboCustomerForMember(serviceComboCustomerId: UUID?): ServiceComboProjection

}