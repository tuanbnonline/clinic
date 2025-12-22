package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "storage_stock_booking")
class StorageStockBooking(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var storageId: UUID? = null,
    var pharmaId: UUID? = null,
    var bookingValue: Double? = null,
    var batchNumber: String? = null,
) : BaseEntity()
