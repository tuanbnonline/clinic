package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceHeaderSearchModel
import java.time.LocalDateTime

@Repository
class InvoiceHeaderRepositoryCustomImpl: InvoiceHeaderRepositoryCustom {

    override fun buildExportSql(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        searchModel: InvoiceHeaderSearchModel,
        params: MutableList<Any>
    ): String {

        val sql = StringBuilder()

        sql.append(
            """
        SELECT 
            ih.id             AS invoiceHeaderId,
            ih.invoice_number AS invoiceNumber,
            ih.buyer_name     AS buyerName,
            ih.buyer_company  AS buyerCompany,
            ih.buyer_address  AS buyerAddress,
            ih.buyer_tax_code AS buyerTaxCode,
            ih.buyer_bank     AS buyerBank,
            se.full_name      AS createdBy,
            ih.status         AS status,
            ih.created_at     AS createdAt,
            ins.symbol        AS symbol

        FROM hms.invoice_header ih

        LEFT JOIN system.sys_user su 
            ON ih.created_by = su.id

        LEFT JOIN system.sys_employee se 
            ON su.employee_id = se.id

        LEFT JOIN system.invoice_series ins 
            ON ih.series_id = ins.series_id

        WHERE 1 = 1
        """
        )

        if (!searchModel.invoiceNumber.isNullOrBlank() && searchModel.invoiceNumber != "null") {
            sql.append(
                """
            AND ih.invoice_number ILIKE ?
            """
            )
            params.add("%${searchModel.invoiceNumber!!.trim().lowercase()}%")
        }

        if (!searchModel.symbol.isNullOrBlank() && searchModel.symbol != "null") {
            sql.append(
                """
            AND ins.symbol ILIKE ?
            """
            )
            params.add("%${searchModel.symbol!!.trim().lowercase()}%")
        }

        if (!searchModel.createdBy.isNullOrBlank() && searchModel.createdBy != "null") {
            sql.append(
                """
            AND unaccent(se.full_name) ILIKE unaccent(?)
            """
            )
            params.add("%${searchModel.createdBy!!.trim().lowercase()}%")
        }

        if (fromDate != null) {
            sql.append(" AND ih.created_at >= ? ")
            params.add(fromDate)
        }

        if (toDate != null) {
            sql.append(" AND ih.created_at <= ? ")
            params.add(toDate)
        }

        if (searchModel.status != null) {
            sql.append(" AND ih.status = CAST(? AS hms.invoice_header_status) ")
            params.add(searchModel.status!!.name)
        }

        sql.append(" ORDER BY ih.last_updated_at DESC ")

        return sql.toString()
    }

}