package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceHeaderSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceOrgSearchRequest
import vn.vietlife.paymentservice.business.payment.dto.response.InvoiceHeaderSearchDataModel
import vn.vietlife.paymentservice.business.payment.dto.response.InvoiceOrgSearchResponse
import vn.vietlife.paymentservice.business.payment.entity.InvoiceHeader
import java.util.*

@Repository
interface InvoiceHeaderRepository : JpaRepository<InvoiceHeader, UUID> {

    @Query(
        """
    SELECT ih.id             AS invoiceHeaderId,
       ih.invoice_number AS invoiceNumber,
       ih.buyer_name     AS buyerName,
       ih.buyer_company  AS buyerCompany,
       ih.buyer_address  AS buyerAddress,
       ih.buyer_tax_code AS buyerTaxCode,
       ih.buyer_bank     AS buyerBank,
       se.full_name      AS createdBy,
       ih.status         AS status
FROM hms.invoice_header ih
         LEFT JOIN system.sys_user su ON ih.created_by = su.id
         LEFT JOIN system.sys_employee se ON su.employee_id = se.id

WHERE 1 = 1
  AND (coalesce(:#{#search.invoiceNumber}, null) IS NULL OR
       lower(ih.invoice_number) like concat('%', lower(:#{#search.invoiceNumber}), '%'))
    """,
        nativeQuery = true
    )
    fun search(search: InvoiceHeaderSearchModel, pageable: Pageable): Page<InvoiceHeaderSearchDataModel>
}