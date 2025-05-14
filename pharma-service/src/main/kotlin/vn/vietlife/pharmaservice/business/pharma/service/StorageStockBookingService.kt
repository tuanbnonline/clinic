package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchesWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StorageStockBookingRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPatientDTO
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
    val stockBookingDetailService: StorageStockBookingDetailService,
    val modelMapper: ModelMapper,
    private val storageStockBookingDetailService: StorageStockBookingDetailService,
) {
    fun createBooking(psdId: Long, entity: StorageStockBookingRequestDTO): MutableList<StockDocumentPatientDTO> {
        if (entity.bookingValue <= 0.0) {
            return mutableListOf()
        }
        val rs = mutableListOf<StockDocumentPatientDTO>()

        //Tim tat ca lo sap xep
        val batches = storageStockQuantityService.searchBatchesWithRemain(
            SearchBatchesWithRemainDTO(
                storageId = entity.storageId,
                pharmaId = entity.pharmaId,
            ),
            Pageable.unpaged(Sort.by(Sort.Order(Sort.Direction.ASC, "expireDate")))
        ).content
        //Xoa tat cả thuoc da giu cho trong lo di, phan lo lai tu dau
        storageStockBookingDetailService.deleteBookingWithBatch(pharmaId = entity.pharmaId, entity.storageId, psdId)
        //Phải kiem tra trung (lo,thuoc,kho) khi luu chung tu
        val bookedBatchMap = storageStockBookingDetailService.getByPharmaIdAndStorageId(
            pharmaId = entity.pharmaId,
            storageId = entity.storageId
        ).associateBy { it.batchNumber }
        //Tinh so luong con lai cua moi batch
        //Co the toi uu bang cach truy van ra luon
        batches.forEach {
            it.quantity = it.quantity!! - (bookedBatchMap[it.batchNumber]?.bookingValue ?: 0.0)
        }

//        //Tim tong thuoc da book trong chung tu, so thuoc cũ đang được book
//        val pharmaIsBooking =
//            storageStockBookingRepository.findFirstByPharmaIdAndStorageId(entity.pharmaId, entity.storageId)
//        //Cong them so thuoc dang duoc book vao bang booking
//        //Luu them vao bang booking detail
//        if (pharmaIsBooking == null) {
//            storageStockBookingRepository.save(modelMapper.map(entity, StorageStockBooking::class.java))
//        } else {
//            storageStockBookingRepository.save(modelMapper.map(pharmaIsBooking.apply {
//                bookingValue = bookingValue?.plus(entity.bookingValue) ?: entity.bookingValue
//            }, StorageStockBooking::class.java))
//        }

//        val quantityIsBooking = stockDocumentDetailService.getNumBookingByPsdIdAndPharmaId(psdId, entity.pharmaId)
        var bookingValueRemain = Double.valueOf(entity.bookingValue)

        val batchIterator = batches.iterator()
        while (batchIterator.hasNext()) {
            val batch = batchIterator.next()
            //Neu batch.quantity > bookingValueClone lay toan bo trong batch, ket thuc luon
            //Neu batch.quantity <= bookingValueClone lay toan bo trong batch va nhay den batch tiep theo
            if (batch.quantity != null && batch.quantity!! > 0) {
                when {
                    batch.quantity!! > bookingValueRemain -> {
                        rs.add(
                            StockDocumentPatientDTO(
                                pharmaId = entity.pharmaId,
                                quantity = bookingValueRemain,
                                batchNumber = batch.batchNumber,
                            ).apply {
                                modelMapper.map(entity, this)
                            }
                        )
                        bookingValueRemain = 0.0
                    }

                    batch.quantity!! <= bookingValueRemain -> {
                        rs.add(
                            StockDocumentPatientDTO(
                                pharmaId = entity.pharmaId,
                                quantity = batch.quantity,
                                batchNumber = batch.batchNumber,
                            ).apply {
                                modelMapper.map(entity, this)
                            }
                        )
                        bookingValueRemain -= batch.quantity!!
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

        stockBookingDetailService.createBookingWithBatch(psdId, entity.storageId, rs)
        return rs
    }

}