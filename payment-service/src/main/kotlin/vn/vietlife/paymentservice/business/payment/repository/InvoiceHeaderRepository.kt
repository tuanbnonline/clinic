package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceHeaderSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceOrgSearchRequest
import vn.vietlife.paymentservice.business.payment.dto.response.BuyerResponse
import vn.vietlife.paymentservice.business.payment.dto.response.InvoiceHeaderSearchDataModel
import vn.vietlife.paymentservice.business.payment.dto.response.InvoiceOrgSearchResponse
import vn.vietlife.paymentservice.business.payment.entity.InvoiceHeader
import java.time.LocalDateTime
import java.util.*

@Repository
interface InvoiceHeaderRepository : JpaRepository<InvoiceHeader, UUID>, InvoiceHeaderRepositoryCustom {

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
       ih.status         AS status,
       ih.created_at     AS createdAt,
       ins.symbol        AS symbol
FROM hms.invoice_header ih
         LEFT JOIN system.sys_user su ON ih.created_by = su.id
         LEFT JOIN system.sys_employee se ON su.employee_id = se.id
         LEFT JOIN system.invoice_series ins ON ih.series_id = ins.series_id

WHERE 1 = 1
  AND (coalesce(:#{#search.invoiceNumber}, null) IS NULL OR
       lower(ih.invoice_number) like concat('%', lower(:#{#search.invoiceNumber}), '%'))
         AND (coalesce(:#{#search.symbol}, null) IS NULL OR
       lower(ins.symbol) like concat('%', lower(:#{#search.symbol}), '%'))
         AND (coalesce(:#{#search.createdBy}, null) IS NULL OR
       lower(se.full_name) like concat('%', lower(:#{#search.createdBy}), '%'))
        AND (coalesce(:fromDate,null) is null or ih.created_at >= :fromDate)
        AND (coalesce(:toDate,null) is null or ih.created_at <= :toDate)
        and (coalesce(:#{#search.status},null) is null or ih.status = cast(:#{#search.status?.name} as hms.invoice_header_status) )
    """,
        nativeQuery = true
    )
    fun search(fromDate: LocalDateTime?,
               toDate: LocalDateTime?, search: InvoiceHeaderSearchModel, pageable: Pageable): Page<InvoiceHeaderSearchDataModel>

    @Query(
        """
    SELECT ih.buyer_address           AS buyerAddress,
       ih.buyer_bank              AS buyerBank,
       ih.buyer_tax_code          AS buyerTaxCode,
       ih.buyer_bank_account      AS buyerBankAccount,
       ih.buyer_citizen_id_number AS buyerCitizenIdNumber,
       ih.buyer_email             AS buyerEmail,
       ih.buyer_name              AS buyerName,
       ih.buyer_phone             AS buyerPhone
    FROM hms.invoice_header ih
         LEFT JOIN hms.invoice_fee ife ON ih.id = ife.invoice_id
         LEFT JOIN hms.fee f ON ife.fee_id = f.id
    WHERE f.pid = :patientId
    ORDER BY ih.created_at DESC
    LIMIT 1;
    """,
        nativeQuery = true
    )
    fun getInfoBuyerByPatientId(patientId: UUID): BuyerResponse?
}