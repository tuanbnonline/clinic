package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.StorageExportStatusEnumType
import vn.vietlife.core.constant.pharma.StorageExportStatus
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import java.util.*

@Entity
@Table(schema = "hms", name = "fee_pharma_stock_doc")
@EntityListeners(value = [HasSiteIdEntityListener::class])
class FeePharmaStockDoc(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var feeId: UUID? = null,
    var stockDocId: UUID? = null,
    var paymentStatus: UUID? = null,
    @Type(StorageExportStatusEnumType::class)
    @Column(columnDefinition = "hms.storage_export_status")
    var storageStatus: StorageExportStatus? = null,
) : BaseEntity()