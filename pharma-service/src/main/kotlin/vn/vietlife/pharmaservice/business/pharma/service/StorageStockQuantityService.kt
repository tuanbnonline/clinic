package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.dto.DistributedBatchPharma
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchesWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchPharmaWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StorageStockQuantityDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StorageStockQuantityProjectionDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.exception.StorageStockQuantityNotEnoughException
import vn.vietlife.pharmaservice.business.pharma.exception.StorageStockQuantityNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockQuantityRepository

@Service
@Transactional
class StorageStockQuantityService(
    val storageStockQuantityRepository: StorageStockQuantityRepository,
    private val storageStockBookingService: StorageStockBookingService
) {
    fun getStockByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: Long,
        storageId: Long,
        batchNumber: String
    ): StorageStockQuantity {
        return storageStockQuantityRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId, storageId, batchNumber
        ) ?: throw StorageStockQuantityNotFoundException("notFound", "Not found storage stock quantity")
    }

    fun getTotalQuantityByPharmaIdAndStorageId(
        pharmaId: Long,
        storageId: Long
    ): Double {
        return storageStockQuantityRepository.getTotalQuantityByPharmaIdAndStorageId(
            pharmaId,
            storageId
        )
    }

    fun searchPharmaWithRemain(
        search: SearchPharmaWithRemainDTO,
        pageable: Pageable
    ): Page<StorageStockQuantityProjectionDTO> {
        return storageStockQuantityRepository.searchPharmaWithRemain(search, pageable)
    }

    fun searchBatchesWithRemain(
        search: SearchBatchesWithRemainDTO,
        pageable: Pageable
    ): Page<StorageStockQuantityDTO> {
        return storageStockQuantityRepository.searchBatchesWithRemain(search, pageable)
    }

    fun save(entity: StorageStockQuantity): StorageStockQuantity {
        return storageStockQuantityRepository.save(entity)
    }

    fun getById(id: Long): StorageStockQuantity {
        return storageStockQuantityRepository.findById(id)
            .orElseThrow { StorageStockQuantityNotFoundException("notFound", "Not found") }
    }

    fun delete(id: Long) {
        return getById(id).run {
            storageStockQuantityRepository.delete(this)
        }
    }

    //TODO: Kiểm tra kĩ phần này
    fun distributeBatchByPharmaIdAndStorageId(
        pharmaId: Long,
        storageId: Long,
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
            Sort.by(Sort.Order(Sort.Direction.ASC, "expireDate"))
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
                var booking = storageStockBookingService.getBookingByPharmaIdAndStorageId(
                    storageId = storageId,
                    pharmaId = pharmaId,
                ).bookingValue ?: 0.0
                while (quantityRemain > 0 && batchIterator.hasNext()) {
                    val currentBatch = batchIterator.next()
                    if (currentBatch.quantity == null || currentBatch.quantity!! <= 0.0) {
                        continue
                    }
                    if (booking >= currentBatch.quantity!!) {
                        booking -= currentBatch.quantity!!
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
                                quantity = remainInBatch,
                                expireDate = currentBatch.expireDate,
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
        dto: DistributedBatchPharma
    ): StorageStockQuantity {
        val stock = storageStockQuantityRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            dto.pharmaId!!, dto.storageId!!, dto.batchNumber!!
        ) ?: throw StorageStockQuantityNotFoundException(
            "notFound",
            "Not found with pharmaId ${dto.pharmaId} and batchNumber ${dto.batchNumber} and storageId ${dto.storageId}"
        )
        val booking = storageStockBookingService.getBookingByPharmaIdAndStorageIdAndBatchNumber(
            storageId = dto.storageId!!,
            pharmaId = dto.pharmaId!!,
            batchNumber = dto.batchNumber!!,
        )

        if (stock.quantity != null && stock.quantity!! - (booking.bookingValue ?: 0.0) < dto.quantity!!) {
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


    fun checkPharmaWithRemain(pharmaIds: List<Long>, storageId: Long) =
        storageStockQuantityRepository.checkPharmaRemain(pharmaIds.toTypedArray(), storageId)
}