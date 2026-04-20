package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceOrgSearchRequest
import vn.vietlife.utils.query.NativeQueryBuilder

@Repository
class InvoiceOrgRepositoryCustomImpl: InvoiceOrgRepositoryCustom {

    override fun buildExportSql(searchModel: InvoiceOrgSearchRequest): Pair<String, List<Any>> {

        val qb = NativeQueryBuilder()

        qb.select(
            """
        io.id                  AS id,
        io.code                AS code,
        invoiceType.name       AS invoiceType,
        io.name                AS invoiceOrgName,
        io.tax_number          AS taxNumber,
        io.org_address         AS orgAddress,
        io.representative_name AS representativeName,
        io.phone_number        AS phoneNumber,
        io.email               AS email,
        io.fax                 AS fax,
        io.bank_number         AS bankNumber,
        bank.name              AS bankName
        """
        )

        qb.from("hms.invoice_org io")

        qb.join(
            """
        LEFT JOIN system.sys_category invoiceType 
            ON io.invoice_type = invoiceType.id

        LEFT JOIN system.sys_category bank 
            ON io.bank_id = bank.id
        """
        )

        qb.where("io.is_deleted = FALSE")

        qb.eq("io.invoice_type", searchModel.invoiceType)
            .like("io.name", searchModel.invoiceOrgName)
            .like("io.tax_number", searchModel.taxNumber)

        return qb.buildDataQuery()
    }


}