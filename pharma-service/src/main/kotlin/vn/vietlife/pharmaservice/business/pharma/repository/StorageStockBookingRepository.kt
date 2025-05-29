package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockBooking

interface StorageStockBookingRepository : JpaRepository<StorageStockBooking, Long> {

    fun findFirstByPharmaIdAndStorageId(pharmaId: Long, storageId: Long): StorageStockBooking?

}