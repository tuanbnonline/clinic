package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.pharmaservice.business.pharma.dto.DistributedBatchPharma
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchesWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StorageStockBookingRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockBooking
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.exception.*
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockBookingRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockQuantityRepository
import java.util.*

@Service
@Transactional
class StorageStockBookingService(
    private val storageStockBookingRepository: StorageStockBookingRepository,
    private val storageStockQuantityRepository: StorageStockQuantityRepository,
    private val storageStockQuantityService: StorageStockQuantityService,
    private val stockBookingDetailService: StorageStockBookingDetailService,
    private val storageStockBookingDetailService: StorageStockBookingDetailService,
) {
    fun getByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
    ): StorageStockBooking? {
        return storageStockBookingRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId, storageId, batchNumber
        )
    }


    fun createBooking(psdId: UUID, entity: StorageStockBookingRequestDTO): MutableList<StockDocumentPatientDTO> {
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
        var bookingValueRemain = entity.bookingValue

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
                            )
                        )
                        bookingValueRemain = 0.0
                    }

                    batch.quantity!! <= bookingValueRemain -> {
                        rs.add(
                            StockDocumentPatientDTO(
                                pharmaId = entity.pharmaId,
                                quantity = batch.quantity,
                                batchNumber = batch.batchNumber,
                            )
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

//    fun getBookingByPharmaIdAndStorageIdAndBatchNumber(
//        pharmaId: UUID,
//        storageId: UUID,
//        batchNumber: String,
//    ): StorageStockBookingDetail {
//        return stockBookingDetailService.findByPharmaIdAndBatchNumberAndStorageId(
//            pharmaId = pharmaId,
//            storageId = storageId,
//            batchNumber = batchNumber
//        )
//    }

    fun getBookingByPharmaIdAndStorageId(
        pharmaId: UUID,
        storageId: UUID,
    ): StorageStockBooking? {
        return storageStockBookingRepository.getBookingByPharmaIdAndStorageId(
            pharmaId = pharmaId,
            storageId = storageId
        )
    }

    fun bookingPharma(pharmaId: UUID, storageId: UUID, quantity: Double) {
        val totalQuantity = storageStockQuantityService.getTotalQuantityByPharmaIdAndStorageId(
            pharmaId = pharmaId,
            storageId = storageId,
        )
        val booking = getBookingByPharmaIdAndStorageId(
            pharmaId = pharmaId,
            storageId = storageId
        ) ?: StorageStockBooking(
            pharmaId = pharmaId,
            storageId = storageId,
            bookingValue = 0.0
        )
        if (totalQuantity - (booking.bookingValue ?: 0.0) < quantity) {
            throw StorageStockBookingDetailNotEnoughException("notEnough", "Book nhieu thuoc hon so thuốc trong lô")
        }
        booking.bookingValue = booking.bookingValue!! + quantity
        storageStockBookingRepository.save(booking)

    }

    fun bookingPharmaDistributed(distributed: List<DistributedBatchPharma>): List<StorageStockBooking> {
        return distributed.map {
            //Lay so thuoc dang booking voi pharmaId, storageId, batchNumber
            //Neu co thi cong vao so luong, neu khong thi tao moi voi so luong
            val booking = getByPharmaIdAndStorageIdAndBatchNumber(
                it.pharmaId, it.storageId, it.batchNumber
            )?.apply {
                bookingValue = bookingValue?.plus(it.quantity ?: 0.0) ?: 0.0
            } ?: StorageStockBooking(
                storageId = it.storageId,
                pharmaId = it.pharmaId,
                bookingValue = it.quantity,
                batchNumber = it.batchNumber,
            )
            storageStockBookingRepository.save(booking)
        }
    }

    fun removeBooking(pharmaId: UUID, storageId: UUID, batchNumber: String, quantity: Double): StorageStockBooking? {
        return storageStockBookingRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId, storageId, batchNumber
        )?.run {
            bookingValue = bookingValue?.minus(quantity)
            storageStockBookingRepository.save(this)
        }
    }

    //TODO: Kiểm tra kĩ phần này
    fun distributeBatchByPharmaIdAndStorageId(
        pharmaId: UUID,
        storageId: UUID,
        quantity: Double,
        ignoreBooking: Boolean = false,
    ): List<DistributedBatchPharma> {
        if (quantity <= 0) {
            return emptyList()
        }
        //Tim cac lo thuoc pharmaId trong kho storage
        val rs = mutableListOf<DistributedBatchPharma>()
        val batches = storageStockQuantityRepository.findAllByPharmaIdAndStorageId(
            pharmaId, storageId,
            Sort.by(
                Sort.Order(Sort.Direction.ASC, "expireDate"),
                Sort.Order(Sort.Direction.DESC, "docDate")
            )
        )
        if (batches.isEmpty()) {
            return emptyList()
        }
        var quantityRemain = quantity
        val batchIterator = batches.iterator()
        when (ignoreBooking) {
            true -> {
                while (quantityRemain > 0 && batchIterator.hasNext()) {
                    val currentBatch = batchIterator.next()
                    if (currentBatch.quantity == null || currentBatch.quantity!! <= 0.0) {
                        continue
                    }

                    if (currentBatch.quantity!! >= quantityRemain) {
                        rs.add(
                            DistributedBatchPharma(
                                storageId = storageId,
                                pharmaId = pharmaId,
                                batchNumber = currentBatch.batchNumber!!,
                                pricePurchase = currentBatch.pricePurchase,
                                priceCost = currentBatch.priceCost,
                                priceSell = currentBatch.priceSell,
                                quantity = quantityRemain,
                                expireDate = currentBatch.expireDate,
                            )
                        )
                        quantityRemain = 0.0
                    } else {
                        rs.add(
                            DistributedBatchPharma(
                                storageId = storageId,
                                pharmaId = pharmaId,
                                batchNumber = currentBatch.batchNumber!!,
                                pricePurchase = currentBatch.pricePurchase,
                                priceCost = currentBatch.priceCost,
                                priceSell = currentBatch.priceSell,
                                quantity = currentBatch.quantity!!,
                                expireDate = currentBatch.expireDate,
                            )
                        )
                        quantityRemain -= currentBatch.quantity!!
                    }
                }
                if (quantityRemain > 0) {
                    throw StorageStockQuantityNotEnoughException("notEnough", "Not enough quantity pharma ")
                }
            }

            false -> {
                var booking = getBookingByPharmaIdAndStorageId(
                    storageId = storageId,
                    pharmaId = pharmaId,
                )?.bookingValue ?: 0.0
                while (quantityRemain > 0 && batchIterator.hasNext()) {
                    //B1: Phân lô cho những thuốc booking (xem lại có thể không cần phân lô chỉ cần đảm bảo đủ thuốc cho booking)
                    //Nghĩa là có thể ktra: Tổng đã book + số lượng <= số lượng trong kho
                    //B2: Sau khi phân lô cho các thuốc đang booking thì phân lô tiếp cho thuốc hiện tại
                    //Cụ thể,

                    val currentBatch = batchIterator.next()
                    if (currentBatch.quantity == null || currentBatch.quantity!! <= 0.0) {
                        continue
                    }
                    if (booking >= currentBatch.quantity!!) {
                        booking -= currentBatch.quantity!!
                    }
                    if (0 < booking && booking < currentBatch.quantity!!) {
                        booking = 0.0
                        currentBatch.quantity = currentBatch.quantity!! - booking
                    }
                    if (booking > 0) {
                        //Nghĩa là trừ booking, nếu booking chưa hết thì phải phân lô cho nó
                        //Phải trừ hết trong booking mới được phân lô tiếp.
                        continue
                    }
                    val remainInBatch = currentBatch.quantity!! - booking
                    booking = 0.0


                    if (remainInBatch >= quantityRemain) {
                        rs.add(
                            DistributedBatchPharma(
                                storageId = storageId,
                                pharmaId = pharmaId,
                                batchNumber = currentBatch.batchNumber!!,
                                pricePurchase = currentBatch.pricePurchase,
                                priceCost = currentBatch.priceCost,
                                priceSell = currentBatch.priceSell,
                                quantity = quantityRemain,
                                expireDate = currentBatch.expireDate,
                                docRef = currentBatch.docRef,
                                docDate = currentBatch.docDate
                            )
                        )
                        quantityRemain = 0.0
                    } else {
                        rs.add(
                            DistributedBatchPharma(
                                storageId = storageId,
                                pharmaId = pharmaId,
                                batchNumber = currentBatch.batchNumber!!,
                                pricePurchase = currentBatch.pricePurchase,
                                priceCost = currentBatch.priceCost,
                                priceSell = currentBatch.priceSell,
                                quantity = remainInBatch,
                                expireDate = currentBatch.expireDate,
                                docRef = currentBatch.docRef,
                                docDate = currentBatch.docDate
                            )
                        )
                        quantityRemain -= remainInBatch
                    }
                }
                if (quantityRemain > 0) {
                    throw StorageStockQuantityNotEnoughException("notEnough", "Not enough quantity pharma ")
                }
            }
        }

        return rs
    }

    fun minusStockQuantity(
        dto: DistributedBatchPharma,
    ): StorageStockQuantity {
        val stock = storageStockQuantityRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            dto.pharmaId!!, dto.storageId!!, dto.batchNumber!!
        ) ?: throw StorageStockQuantityNotFoundException(
            "notFound",
            "Not found with pharmaId ${dto.pharmaId} and batchNumber ${dto.batchNumber} and storageId ${dto.storageId}"
        )
        val totalQuantity = storageStockQuantityService.getTotalQuantityByPharmaIdAndStorageId(
            pharmaId = dto.pharmaId!!,
            storageId = dto.storageId!!
        )
        val bookingEntity = getBookingByPharmaIdAndStorageId(
            storageId = dto.storageId,
            pharmaId = dto.pharmaId!!,
        )
        //Số pharma có thể bị trừ, nếu bị trừ lớn hơn số này thì sẽ báo lỗi
        val canMinus = totalQuantity - (bookingEntity?.bookingValue ?: 0.0)
        val checkBooking = canMinus < dto.quantity!!
        if (checkBooking) {
            throw StorageStockQuantityNotEnoughException(
                "notEnough",
                "Not enough quantity pharma of ${stock.pharmaId},${stock.batchNumber},${stock.storageId} ",
                mapOf(
                    "pharmaId" to stock.pharmaId,
                    "batchNumber" to stock.batchNumber,
                    "storageId" to stock.storageId
                )
            )
        }

        val bookingByBatch = storageStockBookingRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            dto.pharmaId, dto.storageId, dto.batchNumber
        )

        if (stock.quantity != null && stock.quantity!! - (bookingByBatch?.bookingValue ?: 0.0) < dto.quantity!!) {
            throw StorageStockQuantityNotEnoughException(
                "notEnough",
                "Not enough quantity pharma of ${stock.pharmaId},${stock.batchNumber},${stock.storageId} ",
                mapOf(
                    "pharmaId" to stock.pharmaId,
                    "batchNumber" to stock.batchNumber,
                    "storageId" to stock.storageId
                )
            )
        }
        return stock.apply {
            this.quantity = this.quantity?.minus(dto.quantity!!)
            storageStockQuantityRepository.save(this)
        }
    }

    fun addPharma(
        stockQuantity: StorageStockQuantity,
    ): StorageStockQuantity {

        return storageStockQuantityRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId = stockQuantity.pharmaId!!,
            storageId = stockQuantity.storageId!!,
            batchNumber = stockQuantity.batchNumber!!,
        )?.apply {
            this.quantity = this.quantity?.plus(quantity!!)
            storageStockQuantityRepository.save(this)
        } ?: storageStockQuantityRepository.save(
            stockQuantity.apply { id = null }
        )
    }

    fun removeBooking(storageId: UUID, pharmaId: UUID, quantity: Double): StorageStockBooking? {
        return storageStockBookingRepository.findFirstByPharmaIdAndStorageId(
            storageId = storageId,
            pharmaId = pharmaId,
        )?.run {
            this.bookingValue = this.bookingValue?.minus(quantity)
            if (this.bookingValue!! < 0) {
                throw StorageStockBookingException("notFound", "Storage stock booking quantity negative")
            }
            if (this.bookingValue!! == 0.0) {
                storageStockBookingRepository.deleteByStorageIdAndPharmaId(storageId, pharmaId)
                StorageStockBooking()
            } else {
                storageStockBookingRepository.save(this)
            }
        } ?: throw StorageStockBookingNotFoundException("notFound", "Storage stock booking not found")
    }

}