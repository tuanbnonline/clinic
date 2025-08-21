package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockBookingDetail
import java.util.*

interface StorageStockBookingDetailRepository : JpaRepository<StorageStockBookingDetail, UUID> {
    fun findByPharmaIdAndStorageId(pharmaId: UUID, storageId: UUID): MutableList<StorageStockBookingDetail>
    fun deleteByPharmaIdAndStorageIdAndPsdId(pharmaId: UUID, storageId: UUID, psdId: UUID)

    fun findFirstByPharmaIdAndBatchNumberAndStorageId(
        pharmaId: UUID,
        batchNumber: String,
        storageId: UUID
    ): StorageStockBookingDetail?


}