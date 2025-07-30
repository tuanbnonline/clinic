package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockBooking

interface StorageStockBookingRepository : JpaRepository<StorageStockBooking, Long> {

    fun findFirstByPharmaIdAndStorageId(pharmaId: Long, storageId: Long): StorageStockBooking?

    @Query(
        """
        select ssb.bookingValue
        from StorageStockBooking ssb
        where ssb.storageId = :storageId
        and ssb.pharmaId = :pharmaId
    """
    )
    fun getBookingByPharmaIdAndStorageId(pharmaId: Long, storageId: Long): StorageStockBooking?

}