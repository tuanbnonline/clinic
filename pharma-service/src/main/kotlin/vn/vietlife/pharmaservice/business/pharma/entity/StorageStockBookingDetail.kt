package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*

@Entity
@Table(name = "storage_stock_booking_detail")
class StorageStockBookingDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var storageId: Long? = null,
    var pharmaId: Long? = null,
    var bookingValue: Double? = null,
    var batchNumber: String? = null,
    var psdId: Long? = null,
)
