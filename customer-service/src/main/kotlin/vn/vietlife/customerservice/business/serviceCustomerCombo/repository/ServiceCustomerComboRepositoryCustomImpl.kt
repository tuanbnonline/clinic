package vn.vietlife.customerservice.business.serviceCustomerCombo.repository

import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.customer.ServiceCustomerComboStatus
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request.SearchServiceCustomerComboRequestDTO
import vn.vietlife.utils.DateRangeUtils.toDateRangeLocalDate
import vn.vietlife.utils.query.NativeQueryBuilder

@Repository
class ServiceCustomerComboRepositoryCustomImpl: ServiceCustomerComboRepositoryCustom {

    override fun buildExportSql(search: SearchServiceCustomerComboRequestDTO): Pair<String, List<Any>> {

        val qb = NativeQueryBuilder()

        qb.select(
            """
                scc.id                AS id,
                p.code                AS customerCode,
                p.full_name           AS customerName,
                gender.name           AS customerGender,
                p.year_of_birth       AS customerYearOfBirth,
                p.full_address        AS customerFullAdd,
                sc.name               AS comboName,
                sc.code               AS comboCode,
                scc.price_sell        AS priceSell,
                e.full_name           AS employeeName,
                scc.contract_time     AS contractTime,
                scc.active_time       AS activeTime,
                scc.expire_time       AS expiredTime,
                scc.is_active         AS isActive,
                scc.payment_status    AS paymentStatus,
                ?                     AS status
            """
        )

        qb.addParams(search.status?.name ?: "")

        qb.from("hms.service_combo_customer scc")

        qb.join(
            """
                JOIN hms.patient p 
                    ON scc.customer_id = p.id 
                    AND p.is_deleted = false 
                    AND p.is_active = true
            
                LEFT JOIN system.sys_category gender
                    ON p.gender = gender.id 
                    AND gender.is_deleted = false 
                    AND gender.is_active = true
            
                LEFT JOIN system.sys_service_combo sc 
                    ON scc.combo_id = sc.id 
                    AND sc.is_deleted = false 
                    AND sc.is_active = true
            
                LEFT JOIN system.sys_employee e 
                    ON scc.employee_id = e.id 
                    AND e.is_deleted = false 
                    AND e.is_active = true
                """
        )

        qb.where("scc.is_deleted = false")

        qb.eq("p.code", search.patientCode)
        .eq("scc.customer_id", search.patientId)
        .like("p.full_name", search.patientName)
        .eq("e.id", search.employeeId)
        .eq("sc.name", search.comboName)
        .between("scc.active_time",
            (search.activeDateFrom to search.activeDateTo).toDateRangeLocalDate()
        )
        .between("scc.expire_time",
            (search.expiredDateFrom to search.expiredDateTo).toDateRangeLocalDate()
        )
        .between("scc.contract_time",
            (search.contractDateFrom to search.contractDateTo).toDateRangeLocalDate()
        )
        .eq("scc.is_active", search.isActive)
        .eq("scc.id", search.serviceCustomerComboId)

        search.status?.let { status ->
            when (status) {
                ServiceCustomerComboStatus.NEW -> qb.where("CURRENT_TIMESTAMP < scc.active_time OR scc.active_time IS NULL")

                ServiceCustomerComboStatus.EFFECTIVE -> qb.where("""
                    (CURRENT_TIMESTAMP >= scc.active_time OR scc.active_time IS NULL)
                    AND (CURRENT_TIMESTAMP <= scc.expire_time OR scc.expire_time IS NULL)
                """)

                ServiceCustomerComboStatus.EXPIRED -> qb.where("scc.expire_time <= CURRENT_TIMESTAMP OR scc.expire_time IS NULL")
            }
        }

        return qb.buildDataQuery()
    }

}