package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchesWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StorageStockBookingRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentDetailDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockBooking
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockBookingRepository
import java.lang.Double
import kotlin.Long
import kotlin.RuntimeException
import kotlin.apply

@Service
@Transactional
class StorageStockBookingService(
    val storageStockBookingRepository: StorageStockBookingRepository,
    val storageStockQuantityService: StorageStockQuantityService,
    val stockDocumentDetailService: StockDocumentDetailService,
    val modelMapper: ModelMapper,
) {
    fun createBooking(psdId: Long, entity: StorageStockBookingRequestDTO): MutableList<StockDocumentDetailDTO> {
        if (entity.bookingValue <= 0.0) {
            return mutableListOf()
        }
        var bookingValueRemain = Double.valueOf(entity.bookingValue)
        val rs = mutableListOf<StockDocumentDetailDTO>()

        //Tim tat ca lo sap xep
        val searchBatch = SearchBatchesWithRemainDTO(
            storageId = entity.storageId,
            pharmaId = entity.pharmaId,
        )
        val batches = storageStockQuantityService.searchBatchesWithRemain(
            searchBatch,
            Pageable.unpaged(Sort.by(Sort.Order(Sort.Direction.ASC, "expireDate")))
        ).content
        //Tim tong thuoc da book trong chung tu
        val pharmaIsBooking =
            storageStockBookingRepository.findFirstByPharmaIdAndStorageId(entity.pharmaId, entity.storageId)
        var quantityIsBooking = stockDocumentDetailService.getNumBookingByPsdIdAndPharmaId(psdId, entity.pharmaId)
        val batchIterator = batches.iterator()
        while (batchIterator.hasNext()) {
            val batch = batchIterator.next()
            if (batch.quantity != null) {
                if (quantityIsBooking!! > 0.0) {
                    //Tru di so luong thuoc da duoc book cua tung batch
                    val batchRemain = batch.quantity!! - quantityIsBooking
                    when {
                        batchRemain > 0.0 -> {
                            batch.quantity = batchRemain
                            quantityIsBooking = 0.0
                        }

                        batchRemain <= 0.0 -> {
                            batch.quantity = 0.0
                            quantityIsBooking = -batchRemain
                        }
                    }
                }


                //Neu batch.quantity > bookingValueClone lay toan bo trong batch, ket thuc luon
                //Neu batch.quantity <= bookingValueClone lay toan bo trong batch va nhay den batch tiep theo
                if (batch.quantity!! > 0) {
                    when {
                        batch.quantity!! > bookingValueRemain -> {
                            rs.add(
                                StockDocumentDetailDTO(
                                    pharmaId = entity.pharmaId,
                                    quantity = bookingValueRemain.toInt(),
                                    batchNumber = batch.batchNumber,
                                ).apply {
                                    modelMapper.map(entity, this)
                                }
                            )
                            bookingValueRemain = 0.0
                        }

                        batch.quantity!! <= bookingValueRemain -> {
                            rs.add(
                                StockDocumentDetailDTO(
                                    pharmaId = entity.pharmaId,
                                    quantity = batch.quantity!!.toInt(),
                                    batchNumber = batch.batchNumber,
                                ).apply {
                                    modelMapper.map(entity, this)
                                }
                            )
                            bookingValueRemain -= batch.quantity!!
                        }
                    }
                }
            }

            if (bookingValueRemain == 0.0) {
                break
            }
        }
        //Duyet qua het batch ma van khong du thuoc
        if (bookingValueRemain > 0) {
            throw RuntimeException("Book nhieu thuoc hon tong so thuoc")
        }
        if (pharmaIsBooking == null) {
            storageStockBookingRepository.save(modelMapper.map(entity, StorageStockBooking::class.java))
        } else {
            storageStockBookingRepository.save(modelMapper.map(pharmaIsBooking.apply {
                bookingValue = bookingValue?.plus(entity.bookingValue) ?: entity.bookingValue
            }, StorageStockBooking::class.java))
        }
        return rs
    }

}