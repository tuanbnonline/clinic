package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockBookingDetail
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockBookingDetailRepository


@Service
@Transactional
class StorageStockBookingDetailService(
    val storageStockBookingDetailRepository: StorageStockBookingDetailRepository,
    val modelMapper: ModelMapper,
) {
    fun deleteBookingWithBatch(pharmaId: Long, storageId: Long, psdId: Long) {
        return storageStockBookingDetailRepository.deleteByPharmaIdAndStorageIdAndPsdId(pharmaId, storageId, psdId)
    }

    fun createBookingWithBatch(psdId: Long, storageId: Long, dtos: List<StockDocumentPatientDTO>) {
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

    fun getByPharmaIdAndStorageId(pharmaId: Long, storageId: Long): MutableList<StorageStockBookingDetail> {
        return storageStockBookingDetailRepository.findByPharmaIdAndStorageId(pharmaId, storageId)
    }

}