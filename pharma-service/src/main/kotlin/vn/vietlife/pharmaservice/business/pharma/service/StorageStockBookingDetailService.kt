package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockBookingDetail
import vn.vietlife.pharmaservice.business.pharma.exception.StorageStockBookingDetailNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockBookingDetailRepository
import java.util.*


@Service
@Transactional
class StorageStockBookingDetailService(
    val storageStockBookingDetailRepository: StorageStockBookingDetailRepository,
    val stockDocumentPatientService: StockDocumentPatientService,
    val modelMapper: ModelMapper,
) {
    fun deleteBookingWithBatch(pharmaId: UUID, storageId: UUID, psdId: UUID) {
        return storageStockBookingDetailRepository.deleteByPharmaIdAndStorageIdAndPsdId(pharmaId, storageId, psdId)
    }

    fun findByPharmaIdAndBatchNumberAndStorageId(
        pharmaId: UUID,
        batchNumber: String,
        storageId: UUID,
    ): StorageStockBookingDetail {
        return storageStockBookingDetailRepository.findFirstByPharmaIdAndBatchNumberAndStorageId(
            pharmaId,
            batchNumber,
            storageId
        ) ?: throw StorageStockBookingDetailNotFoundException("notFound", "Storage Stock Booking Detail not found")
    }

    fun findByPharmaIdAndBatchNumberAndStorageIdNotThrow(
        pharmaId: UUID,
        batchNumber: String,
        storageId: UUID,
    ): StorageStockBookingDetail? {
        return storageStockBookingDetailRepository.findFirstByPharmaIdAndBatchNumberAndStorageId(
            pharmaId,
            batchNumber,
            storageId
        )
    }

    fun createBookingWithBatch(psdId: UUID, storageId: UUID, dtos: List<StockDocumentPatientDTO>) {
        if (dtos.isNotEmpty()) {
            val pharmaId = dtos.first().pharmaId!!
            dtos.forEach {
                storageStockBookingDetailRepository.save(
                    StorageStockBookingDetail(
                        storageId = storageId,
                        bookingValue = it.quantity,
                        batchNumber = it.batchNumber,
                        pharmaId = pharmaId,
                        psdId = psdId
                    )
                )
            }
        }
    }

    fun save(entity: StorageStockBookingDetail): StorageStockBookingDetail {
        return storageStockBookingDetailRepository.save(entity)
    }


    fun getByPharmaIdAndStorageId(pharmaId: UUID, storageId: UUID): MutableList<StorageStockBookingDetail> {
        return storageStockBookingDetailRepository.findByPharmaIdAndStorageId(pharmaId, storageId)
    }

    fun restoreBookingByPatientDeclined(psdId: UUID) {
        stockDocumentPatientService.getStockDocumentPatientsByPsdId(psdId).forEach {
            findByPharmaIdAndBatchNumberAndStorageIdNotThrow(
                storageId = it.getStorageOutId()!!,
                pharmaId = it.getPharmaId()!!,
                batchNumber = it.getBatchNumber()!!,
            )?.apply {
                this.bookingValue = this.bookingValue?.minus(it.getQuantity()!!)
                storageStockBookingDetailRepository.save(this)
            }
        }
    }

    fun addBookingByPatientUnDeclined(psdId: UUID) {
        stockDocumentPatientService.getStockDocumentPatientsByPsdId(psdId).forEach {
            findByPharmaIdAndBatchNumberAndStorageId(
                storageId = it.getStorageOutId()!!,
                pharmaId = it.getPharmaId()!!,
                batchNumber = it.getBatchNumber()!!,
            ).apply {
                this.bookingValue = this.bookingValue?.plus(it.getQuantity()!!)
                storageStockBookingDetailRepository.save(this)
            }
        }
    }
}