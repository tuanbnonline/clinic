package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "hms", name = "storage_stock_booking_detail")
class StorageStockBookingDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var storageId: UUID? = null,
    var pharmaId: UUID? = null,
    var bookingValue: Double? = null,
    var batchNumber: String? = null,
    var psdId: UUID? = null,
)
