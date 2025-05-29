package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockBookingDetail

interface StorageStockBookingDetailRepository : JpaRepository<StorageStockBookingDetail, Long> {
    fun findByPharmaIdAndStorageId(pharmaId: Long, storageId: Long): MutableList<StorageStockBookingDetail>
    fun deleteByPharmaIdAndStorageIdAndPsdId(pharmaId: Long, storageId: Long, psdId: Long)

    fun findFirstByPharmaIdAndBatchNumberAndStorageId(
        pharmaId: Long,
        batchNumber: String,
        storageId: Long
    ): StorageStockBookingDetail?


}