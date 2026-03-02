package vn.vietlife.customerservice.business.pricePolicy.repository

import org.springframework.stereotype.Repository
import vn.vietlife.constant.MAX_EXPORT_ROWS
import vn.vietlife.customerservice.business.pricePolicy.dto.request.SearchPricePolicyRequest

@Repository
class PricePolicyRepositoryCustomImpl: PricePolicyRepositoryCustom {

    override fun buildExportSqlPricePolicy(
        search: SearchPricePolicyRequest,
        params: MutableList<Any>
    ): String {

        val sql = StringBuilder(
            """
        select pp.id as id,
               pp.site_id as siteId,
               s.name as siteName,
               pp.code as code,
               pp.name as name,
               pp.effective_date as effectiveDate,
               pp.expire_date as expireDate,
               pp.document_number as documentNumber,
               pp.register_type_id as registerTypeId,
               registerType.name as registerTypeName,
               pp.price_type_id as priceTypeId,
               priceType.name as priceTypeName,
               pp.scope as scope,
               COALESCE(pp.max_limit_outpatient, 0) as maxLimitOutpatient,
               COALESCE(pp.max_limit_inpatient, 0) as maxLimitInpatient,
               pp.description as description,
               pp.is_active as isActive,
               pp.is_deleted as isDeleted
        from hms.price_policy pp
             left join system.sys_site s
                 on pp.site_id = s.id
                 and s.is_deleted = false
                 and s.is_active = true
             left join system.sys_category registerType
                 on pp.register_type_id = registerType.id
                 and registerType.is_deleted = false
                 and registerType.is_active = true
             left join system.sys_category priceType
                 on pp.price_type_id = priceType.id
                 and priceType.is_deleted = false
                 and priceType.is_active = true
        where pp.is_deleted = false
        """.trimIndent()
        )

        if (search.registerTypeId != null) {
            sql.append(" AND pp.register_type_id = ? ")
            params.add(search.registerTypeId)
        }

        if (search.pricePolicyId != null) {
            sql.append(" AND pp.id = ? ")
            params.add(search.pricePolicyId)
        }

        if (search.isOverdue != null) {
            sql.append(" AND pp.is_active = ? ")
            params.add(!search.isOverdue)
        }

        if (!search.keyword.isNullOrBlank() && search.keyword != "null") {
            sql.append(
                """
            AND (
                pp.code ILIKE ?
                OR pp.name ILIKE ?
            )
            """.trimIndent()
            )
            val keyword = "%${search.keyword.trim().lowercase()}%"
            params.add(keyword)
            params.add(keyword)
        }

        sql.append(" ORDER BY pp.created_at DESC ")
        sql.append(" LIMIT ? ")
        params.add(MAX_EXPORT_ROWS)

        return sql.toString()
    }
}