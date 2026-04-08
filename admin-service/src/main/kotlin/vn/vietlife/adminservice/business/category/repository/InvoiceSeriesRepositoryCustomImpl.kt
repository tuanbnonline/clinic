package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.InvoiceSeriesSearchModel
import vn.vietlife.utils.DateRangeUtils.toDateRange
import vn.vietlife.utils.query.NativeQueryBuilder
import java.util.UUID

@Repository
class InvoiceSeriesRepositoryCustomImpl: InvoiceSeriesRepositoryCustom {

    override fun buildExportSql(
        siteId: UUID?,
        searchModel: InvoiceSeriesSearchModel,
    ): Pair<String, List<Any>> {

        val qb = NativeQueryBuilder()

        qb.select(
            """
                inv.series_id        AS seriesId,
                inv.site_id          AS siteId,
                inv.invoice_type     AS invoiceType,
                inv.symbol           AS symbol,
                inv.start_no         AS startNo,
                inv.end_no           AS endNo,
                inv.current_no       AS currentNo,
                inv.status           AS status,
                inv.status           AS statusString,
                ss.full_name         AS siteName,
                inv.created_at       AS createdAt,
                inv.created_at       AS createdAtString,
                i.name               AS invoiceOrgName,
                inv.invoice_org_id   AS invoiceOrgId,
                inv.priority         AS priority 
            """
        )

        qb.from(""" system.invoice_series inv """)

        qb.join(""" 
            LEFT JOIN system.sys_site ss 
                ON inv.site_id = ss.id 
                AND ss.is_deleted = FALSE 
                AND ss.is_active = TRUE
        
            LEFT JOIN hms.invoice_org i 
                ON inv.invoice_org_id = i.id 
        """)

        qb.where(""" 1 = 1
              AND inv.is_deleted = FALSE 
              AND inv.is_active = TRUE 
          """)

        qb.eq("inv.site_id", siteId)
            .eq("inv.invoice_type", searchModel.invoiceType)
            .eq("inv.status", searchModel.status)
            .between(
                "inv.created_at",
                (searchModel.fromDate to searchModel.toDate).toDateRange()
            )

        qb.orderBy(" inv.created_at ASC ")

        return qb.buildDataQuery()
    }

}