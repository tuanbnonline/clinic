package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.stereotype.Repository
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionProgramDTO
import vn.vietlife.utils.DateRangeUtils.toDateRangeLocalDate
import vn.vietlife.utils.query.NativeQueryBuilder
import java.util.*

@Repository
class PromotionProgramRepositoryCustomImpl: PromotionProgramRepositoryCustom {

    override fun buildExportSql(search: SearchPromotionProgramDTO, siteIdLogin: UUID?): Pair<String, List<Any>> {

        val qb = NativeQueryBuilder()

        qb.select(
            """
                pp.id as id,
                pp.type_id as typeId,
                pp.code as code,
                pp.name as name,
                pp.site_id as siteId,
                pp.effective_date as effectiveDate,
                pp.expire_date as expireDate,
                pp.max_usage as maxUsage,
                pp.only_voucher as onlyVoucher,
                pp.only_membershipcard as onlyMembershipcard,
                pp.employee_id as employeeId,
                pp.budget as budget,
                pp.description as description,
                pp.is_active as isActive,
                promoteType.name as typeName,
                site.name as siteName
        """
        )

        qb.from("hms.promotion_program pp")

        qb.join(
            """
            LEFT JOIN system.sys_category promoteType 
                ON pp.type_id = promoteType.id 
                AND promoteType.is_active = true 
                AND promoteType.is_deleted = false
        """
        )

        .join(
            """
            LEFT JOIN system.sys_site site 
                ON pp.site_id = site.id 
                AND site.is_deleted = false 
                AND site.is_active = true
            """
        )

        qb.where("pp.is_deleted = false")
            .eq("pp.site_id", siteIdLogin)
            .likeUnaccent("pp.name", search.programName)
            .eq("pp.is_active", search.isActive)
            .eq("pp.site_id", search.siteId)
            .eq("pp.type_id", search.typeId)
            .between("pp.effective_date",
                (search.fromDate to search.toDate).toDateRangeLocalDate()
            )

        return qb.buildDataQuery()
    }

}