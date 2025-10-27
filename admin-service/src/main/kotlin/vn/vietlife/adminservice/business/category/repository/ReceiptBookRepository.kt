package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.ReceiptBookSearchModel
import vn.vietlife.adminservice.business.category.dto.response.ReceiptBookSearchDataModel
import vn.vietlife.adminservice.business.category.entity.ReceiptBook
import java.util.*

@Repository
interface ReceiptBookRepository : JpaRepository<ReceiptBook, UUID> {

    @Query(
        """
       SELECT rk.*,
       ss.full_name    AS siteName
FROM system.receipt_book rk
         LEFT JOIN system.sys_site ss ON rk.site_id = ss.id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
WHERE 1 = 1
  AND (coalesce(:siteId, NULL) IS NULL OR rk.site_id = :siteId)
  AND (coalesce(:#{#searchModel.invoiceType}, NULL) IS NULL OR rk.invoice_type = :#{#searchModel.invoiceType})
  AND (coalesce(:#{#searchModel.status}, NULL) IS NULL OR rk.status = :#{#searchModel.status})
  AND (
    coalesce(:#{#searchModel.fromDate}, null) IS NULL
        OR rk.created_at >= TO_TIMESTAMP(:#{#searchModel.fromDate}, 'YYYY-MM-DD')
    )
  AND (
    coalesce(:#{#searchModel.toDate}, null) IS NULL
        OR rk.created_at < TO_TIMESTAMP(:#{#searchModel.toDate}, 'YYYY-MM-DD') + interval '1 day'
    )
    """, nativeQuery = true
    )
    fun search(searchModel: ReceiptBookSearchModel, siteId: UUID?, pageable: Pageable): Page<ReceiptBookSearchDataModel>

}