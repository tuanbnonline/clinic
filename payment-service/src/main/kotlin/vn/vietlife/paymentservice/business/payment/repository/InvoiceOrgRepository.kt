package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceOrgSearchRequest
import vn.vietlife.paymentservice.business.payment.dto.response.InvoiceOrgSearchResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponse
import vn.vietlife.paymentservice.business.payment.entity.InvoiceOrg
import java.util.*

@Repository
interface InvoiceOrgRepository : JpaRepository<InvoiceOrg, UUID>, InvoiceOrgRepositoryCustom {

    @Query(
        """
    SELECT io.id                  AS id,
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
FROM hms.invoice_org io
         LEFT JOIN system.sys_category invoiceType ON io.invoice_type = invoiceType.id
         LEFT JOIN system.sys_category bank ON io.bank_id = bank.id
WHERE io.is_deleted = FALSE AND (coalesce(:#{#searchModel.invoiceType}, null) IS NULL OR io.invoice_type = :#{#searchModel.invoiceType})
AND (coalesce(:#{#searchModel.invoiceOrgName}, null) is null or
    lower(io.name) like concat('%', lower(:#{#searchModel.invoiceOrgName}), '%'))
AND (coalesce(:#{#searchModel.taxNumber}, null) is null or
    lower(io.tax_number) like concat('%', lower(:#{#searchModel.taxNumber}), '%'))
    """,
        nativeQuery = true
    )
    fun search(searchModel: InvoiceOrgSearchRequest, pageable: Pageable): Page<InvoiceOrgSearchResponse>

    @Query(
        """
    SELECT io.*
FROM hms.invoice_org io
         LEFT JOIN system.invoice_series ivs ON io.id = ivs.invoice_org_id
WHERE ivs.symbol = :symbol
    """,
        nativeQuery = true
    )
    fun findByInvoiceSeriesSymbol(symbol: String): InvoiceOrg?
}