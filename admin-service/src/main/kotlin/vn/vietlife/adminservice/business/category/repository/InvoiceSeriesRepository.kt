package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.InvoiceSeriesSearchModel
import vn.vietlife.adminservice.business.category.dto.response.InvoiceSeriesProjection
import vn.vietlife.adminservice.business.category.dto.response.InvoiceSeriesSearchDataModel
import vn.vietlife.adminservice.business.category.entity.InvoiceSeries
import vn.vietlife.core.constant.admin.InvoiceSeriesStatus
import vn.vietlife.core.constant.admin.InvoiceType
import java.util.*

@Repository
interface InvoiceSeriesRepository : JpaRepository<InvoiceSeries, UUID>, InvoiceSeriesRepositoryCustom {

    @Query(
        """
       SELECT inv.*,
       ss.full_name    AS siteName,
       i.name         AS invoiceOrgName
FROM system.invoice_series inv
         LEFT JOIN system.sys_site ss ON inv.site_id = ss.id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
         LEFT JOIN hms.invoice_org i ON inv.invoice_org_id = i.id
WHERE inv.is_deleted = FALSE AND inv.is_active = TRUE
  AND (coalesce(:siteId, NULL) IS NULL OR inv.site_id = :siteId)
  AND (coalesce(:#{#searchModel.invoiceType}, NULL) IS NULL OR inv.invoice_type = :#{#searchModel.invoiceType})
  AND (coalesce(:#{#searchModel.status}, NULL) IS NULL OR inv.status = :#{#searchModel.status})
  AND (
    coalesce(:#{#searchModel.fromDate}, null) IS NULL
        OR inv.created_at >= TO_TIMESTAMP(:#{#searchModel.fromDate}, 'YYYY-MM-DD')
    )
  AND (
    coalesce(:#{#searchModel.toDate}, null) IS NULL
        OR inv.created_at < TO_TIMESTAMP(:#{#searchModel.toDate}, 'YYYY-MM-DD') + interval '1 day'
    )
    """, nativeQuery = true
    )
    fun search(
        searchModel: InvoiceSeriesSearchModel,
        siteId: UUID?,
        pageable: Pageable
    ): Page<InvoiceSeriesSearchDataModel>

    @Query(
        """
        SELECT inv.*
FROM system.invoice_series inv
          JOIN system.sys_category sc ON inv.invoice_org_id = sc.id AND sc.code = :categoryCode
          JOIN system.sys_group_category gc ON sc.group_id = gc.id AND gc.code = :groupCategoryCode
WHERE 1 = 1
  AND (coalesce(:#{#invoiceType}, NULL) IS NULL OR inv.invoice_type = :#{#invoiceType.name})
  AND (coalesce(:#{#status}, NULL) IS NULL OR inv.status = :#{#status.name})
    """, nativeQuery = true
    )
    fun findByInvoiceTypeAndCategoryCodeAndGroupCategoryCodeAndStatusIsActive(
        invoiceType: InvoiceType,
        categoryCode: String,
        groupCategoryCode: String,
        status: InvoiceSeriesStatus
    ): InvoiceSeries?

    fun findBySymbol(symbol: String): InvoiceSeries?

    fun findAllByInvoiceType(invoiceType: InvoiceType): List<InvoiceSeries>?

    @Query(
        """
        select i.*,
                io.id as orgId,
                io.code as orgCode,
                io.name as orgName,
                io.invoice_type as orgInvoiceType,
                io.tax_number as orgTaxNumber,
                io.administrative_unit as orgAdministrativeUnit,
                io.org_address as orgOrgAddress,
                io.org_full_address as orgOrgFullAddress,
                io.representative_name as orgRepresentativeName,
                io.phone_number as orgPhoneNumber,
                io.email as orgEmail,
                io.fax as orgFax,
                io.bank_number as orgBankNumber,
                io.bank_id as orgBankId
        from system.invoice_series i 
            left join hms.invoice_org io on i.invoice_org_id = io.id and i.is_deleted = false
        where i.series_id = :seriesId
    """, nativeQuery = true
    )
    fun getDetailById(seriesId: UUID): InvoiceSeriesProjection

    @Query(
        """
        select i.*,
                io.id as orgId,
                io.code as orgCode,
                io.name as orgName,
                io.invoice_type as orgInvoiceType,
                io.tax_number as orgTaxNumber,
                io.administrative_unit as orgAdministrativeUnit,
                io.org_address as orgOrgAddress,
                io.org_full_address as orgOrgFullAddress,
                io.representative_name as orgRepresentativeName,
                io.phone_number as orgPhoneNumber,
                io.email as orgEmail,
                io.fax as orgFax,
                io.bank_number as orgBankNumber,
                io.bank_id as orgBankId
        from system.invoice_series i 
            left join hms.invoice_org io on i.invoice_org_id = io.id and i.is_deleted = false
        where i.symbol = :symbol
    """, nativeQuery = true
    )
    fun getDetailBySymbol(symbol: String): InvoiceSeriesProjection

}