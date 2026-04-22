package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.SearchCollaboratingDoctorRequest
import vn.vietlife.utils.query.NativeQueryBuilder
import java.util.*

@Repository
class EmployeeRepositoryCustomImpl: EmployeeRepositoryCustom {

    override fun buildExportSql(search: SearchCollaboratingDoctorRequest,
                                hasAllowedIds: Boolean,
                                allowIds: List<UUID>,
                                hrGroupCode: String,
                                proTitleCode: String
    ): Pair<String, List<Any>> {

        val qb = NativeQueryBuilder()

        qb.with(
            "latest_sale",
            """
                SELECT DISTINCT ON (eps.partner_id)
                       eps.partner_id,
                       emp.id,
                       emp.full_name,
                       eps.id AS epsId
                FROM system.sys_employee emp
                JOIN system.sys_employee_partner_sale eps 
                    ON emp.id = eps.employee_id
                WHERE eps.is_deleted = false
                  AND eps.is_active = true
                ORDER BY eps.partner_id, eps.start_date DESC
                """
        )

        qb.with(
            "revenue",
            """
                SELECT
                    e.id AS employee_id,
            
                    SUM(
                        CASE
                            WHEN exam.doctor_id <> e.id
                             AND register_service.user_service <> e.id
                            THEN fee_detail.fee_total_amount
                            ELSE 0
                        END
                    ) AS assignedRevenue,
            
                    SUM(
                        CASE
                            WHEN exam.doctor_id = e.id
                             AND register_service.user_service = e.id
                            THEN fee_detail.fee_total_amount
                            ELSE 0
                        END
                    ) AS additionalRevenue,
            
                    SUM(
                        CASE
                            WHEN exam.doctor_id = e.id
                              OR register_service.user_service = e.id
                            THEN fee_detail.fee_total_amount
                            ELSE 0
                        END
                    ) AS actualRevenue
            
                FROM system.sys_employee e
                LEFT JOIN hms.register 
                    ON register.resource_user = e.id
                LEFT JOIN hms.register_service
                    ON register_service.service_id = register.id
                LEFT JOIN hms.fee_detail
                    ON fee_detail.fee_item_id = register_service.id
                LEFT JOIN hms.exam
                    ON exam.register_id = register.id
            
                WHERE e.is_deleted = false
                  AND e.is_active = true
            
                GROUP BY e.id
                """
        )

        qb.select(
            """
                e.id               AS employeeId,
                e.code             AS employeeCode,
                e.full_name        AS employeeName,
                e.date_of_birth    AS dateOfBirth,
                e.gender_id        AS genderId,
                c.name             AS genderName,
                e.department_id    AS departmentId,
                d.name             AS departmentName,
                e.site_id          AS siteId,
                s.name             AS siteName,
                e.phone            AS phone,
                e.email_work       AS email,
                e.date_of_work     AS dateOfWork,
                e.end_date_of_work AS endDateOfWork,
                sale.id            AS saleId,
                sale.full_name     AS saleName,
                COALESCE(r.assignedRevenue, 0)   AS assignedRevenue,
                COALESCE(r.additionalRevenue, 0) AS additionalRevenue,
                COALESCE(r.actualRevenue, 0)     AS actualRevenue
                """
        )

        qb.from("system.sys_employee e")

        qb.join(
            """
            JOIN system.sys_category hrGroup
                ON e.hr_group_id = hrGroup.id 
                AND hrGroup.is_deleted = false 
                AND hrGroup.is_active = true
        
            JOIN system.sys_category proTitle
                ON e.pro_title_id = proTitle.id 
                AND proTitle.is_deleted = false 
                AND proTitle.is_active = true
        
            LEFT JOIN system.sys_category c 
                ON e.gender_id = c.id 
                AND c.is_deleted = false 
                AND c.is_active = true
        
            LEFT JOIN system.sys_department d 
                ON e.department_id = d.id 
                AND d.is_deleted = false 
                AND d.is_active = true
        
            LEFT JOIN system.sys_site s 
                ON e.site_id = s.id 
                AND s.is_deleted = false 
                AND s.is_active = true
        
            LEFT JOIN latest_sale sale 
                ON sale.partner_id = e.id
        
            LEFT JOIN revenue r 
                ON r.employee_id = e.id
            """
        )

        qb.where("e.is_deleted = false")
        .where("e.is_active = true")
        .eq("hrGroup.code", hrGroupCode)
        .eq("proTitle.code", proTitleCode)
        .like("e.code", search.code)
        .like("e.full_name", search.name)

        .falseOrIn("sale.epsId", allowIds, hasAllowedIds)

        return qb.buildDataQuery()
    }

}