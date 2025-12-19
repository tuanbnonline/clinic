package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockBooking
import java.util.*

interface StorageStockBookingRepository : JpaRepository<StorageStockBooking, UUID> {

    fun findFirstByPharmaIdAndStorageId(pharmaId: UUID, storageId: UUID): StorageStockBooking?

    @Query(
        """
        select ssb
        from StorageStockBooking ssb
        where ssb.storageId = :storageId
        and ssb.pharmaId = :pharmaId
        and ssb.batchNumber = :batchNumber
    """
    )
    fun getBookingByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
    ): StorageStockBooking?
    fun deleteByStorageIdAndPharmaId(storageId: UUID, pharmaId: UUID): Int?


    fun findFirstByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
    ): StorageStockBooking?
}