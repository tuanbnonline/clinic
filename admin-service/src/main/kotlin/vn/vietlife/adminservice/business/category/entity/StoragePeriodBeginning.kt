package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.StoragePeriodBeginningStatusEnumType
import vn.vietlife.core.constant.admin.StoragePeriodBeginningStatus
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "STORAGE_PERIOD_BEGINNING", name = "Tồn đầu kỳ kho")
@Entity
@Table(schema = "system", name = "sys_storage_period_beginning")
@ErrorCode("SSPB")
class StoragePeriodBeginning(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var storagePeriodId: UUID? = null, //sys_stock_period.id
    var storageId: UUID? = null, //sys_storage.id
    var pharmaId: UUID? = null, //sys_pharma.id
    var pharmaCode: String? = null,

    var unitId: UUID? = null, //storage_stock_quantity.unit_storage_id
    var batchNumber: String? = null, //storage_stock_quantity
    //Id phiếu nhập
    var docRef: UUID? = null, //storage_stock_quantity.doc_ref
    //Mã phiếu nhập
    var docCode: String? = null,
    var pricePurchase: BigDecimal? = null, //storage_stock_quantity
    var priceCost: BigDecimal? = null, //storage_stock_quantity
    var priceSell: BigDecimal? = null, //storage_stock_quantity
    var quantity: Double? = null, //storage_stock_quantity
    var expireDate: LocalDate? = null, //storage_stock_quantity
    @Column(columnDefinition = "system.storage_period_beginning_status")
    @Type(StoragePeriodBeginningStatusEnumType::class)
    var status: StoragePeriodBeginningStatus? = null,
    var isActive: Boolean? = false,

    @Transient
    var pharmaName: String? = null,
    @Transient
    var unitName: String? = null,
    @Transient
    var pharmaStockDocumentCode: String? = null,
    @Transient
    var value: String? = null,
    @Transient
    var startDate: LocalDate? = null,
    @Transient
    var endDate: LocalDate? = null,
) : BaseEntity()