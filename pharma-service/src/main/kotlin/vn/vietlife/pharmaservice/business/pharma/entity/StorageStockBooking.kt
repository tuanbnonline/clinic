package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "storage_stock_booking")
class StorageStockBooking(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var storageId: Long? = null,
    var pharmaId: Long? = null,
    var bookingValue: Double? = null,
) : BaseEntity()
