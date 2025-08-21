package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockBooking
import java.util.*

interface StorageStockBookingRepository : JpaRepository<StorageStockBooking, UUID> {

    fun findFirstByPharmaIdAndStorageId(pharmaId: UUID, storageId: UUID): StorageStockBooking?

    @Query(
        """
        SELECT ssb
        FROM StorageStockBooking ssb
        WHERE ssb.storageId = :storageId
        AND ssb.pharmaId = :pharmaId
    """
    )
    fun getBookingByPharmaIdAndStorageId(pharmaId: UUID, storageId: UUID): StorageStockBooking?
    fun deleteByStorageIdAndPharmaId(storageId: UUID, pharmaId: UUID): StorageStockBooking?

}