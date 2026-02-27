package vn.vietlife.paymentservice.business.workingshiftcash.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.workingshiftcash.dto.request.SearchWorkingShiftCashRequest
import vn.vietlife.paymentservice.business.workingshiftcash.dto.response.WorkingShiftCashProjection
import vn.vietlife.paymentservice.business.workingshiftcash.entity.WorkingShiftCash
import java.time.LocalDateTime
import java.util.UUID

@Repository
interface WorkingShiftCashRepository : JpaRepository<WorkingShiftCash, UUID> {

    @Query(
        """
            select working_shift_cash.id as id,
                   working_shift_cash.status as status,
                   working_shift_cash_category.code as shiftCode,
                   working_shift_cash.opened_at as openedAt,
                   open_by_employee.full_name as openedBy,
                   working_shift_cash.closed_at as closedAt,
                   close_by_employee.full_name as closedBy,
                    COALESCE(working_shift_cash.opening_cash, 0) as openingCash,
                    COALESCE(working_shift_cash.expected_cash, 0) as expectedCash,
                    COALESCE(working_shift_cash.withdrawn_cash, 0) as withdrawnCash,
                    COALESCE(working_shift_cash.remaining_cash, 0) as remainingCash
            from hms.working_shift_cash working_shift_cash
                 left join system.sys_category working_shift_cash_category
                     on working_shift_cash_category.id = working_shift_cash.working_shift_id
                 left join system.sys_employee open_by_employee 
                     on open_by_employee.id = working_shift_cash.opened_by
                 left join system.sys_employee close_by_employee 
                     on close_by_employee.id = working_shift_cash.closed_by
            where working_shift_cash.is_deleted = false
                  and working_shift_cash.is_active = true
                  and (coalesce(:#{#searchParam.shiftCode},null) is null or working_shift_cash_category.code ILIKE CONCAT('%', lower(:#{#searchParam.shiftCode}), '%'))
                  and (coalesce(:#{#searchParam.staffOpenShift},null) is null or open_by_employee.full_name ILIKE CONCAT('%', lower(:#{#searchParam.staffOpenShift}), '%'))
                  and (coalesce(:#{#searchParam.staffCloseShiftFrom},null) is null or working_shift_cash.closed_at >= :staffCloseShiftFrom)
                  and (coalesce(:#{#searchParam.staffCloseShiftTo},null) is null or working_shift_cash.closed_at <= :staffCloseShiftTo)
              ORDER BY working_shift_cash.created_at DESC 
        """,
        nativeQuery = true
    )
    fun search(
        @Param("staffCloseShiftFrom") staffOpenShiftFrom: LocalDateTime?,
        @Param("staffCloseShiftTo") staffOpenShiftTo: LocalDateTime?,
        searchParam: SearchWorkingShiftCashRequest,
        pageable: Pageable
    ): Page<WorkingShiftCashProjection>

    @Query(
        value = """
        select working_shift_cash.id as id,
               working_shift_cash.status as status,
               working_shift_cash_category.code as shiftCode,
               working_shift_cash.opened_at as openedAt,
               open_by_employee.full_name as openedBy,
               working_shift_cash.closed_at as closedAt,
               close_by_employee.full_name as closedBy,
               COALESCE(working_shift_cash.opening_cash, 0) as openingCash,
                COALESCE(working_shift_cash.expected_cash, 0) as expectedCash,
                COALESCE(working_shift_cash.withdrawn_cash, 0) as withdrawnCash,
                COALESCE(working_shift_cash.remaining_cash, 0) as remainingCash,
                COALESCE(working_shift_cash.official_cash, 0) as officialCash,
                COALESCE(working_shift_cash.actual_cash, 0) as actualCash,
                COALESCE(working_shift_cash.difference, 0) as difference
        from hms.working_shift_cash working_shift_cash
             left join system.sys_category working_shift_cash_category
                 on working_shift_cash_category.id = working_shift_cash.working_shift_id
             left join system.sys_employee open_by_employee 
                 on open_by_employee.id = working_shift_cash.opened_by
             left join system.sys_employee close_by_employee 
                 on close_by_employee.id = working_shift_cash.closed_by
        where working_shift_cash.id = :id
          and working_shift_cash.is_deleted = false
          and working_shift_cash.is_active = true
    """,
        nativeQuery = true
    )
    fun findDetailByWorkingShiftCashId(
        @Param("id") id: UUID,
    ): WorkingShiftCashProjection?


    @Query(
        value = """
        select *
        from hms.working_shift_cash
        where working_shift_cash.id = :id
          and working_shift_cash.is_deleted = false
          and working_shift_cash.is_active = true
    """,
        nativeQuery = true
    )
    fun findByWorkingShiftCashId(
        @Param("id") id: UUID,
    ): WorkingShiftCash?

}