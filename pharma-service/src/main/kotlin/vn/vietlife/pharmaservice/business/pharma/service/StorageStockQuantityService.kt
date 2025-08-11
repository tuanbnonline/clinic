package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchOrdered
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchesWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchPharmaWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StorageStockQuantityDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StorageStockQuantityProjectionDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.exception.StorageStockQuantityNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockQuantityRepository

@Service
@Transactional
class StorageStockQuantityService(
    private val storageStockQuantityRepository: StorageStockQuantityRepository,
) {
    fun getStockByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: Long,
        storageId: Long,
        batchNumber: String,
    ): StorageStockQuantity {
        return storageStockQuantityRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId, storageId, batchNumber
        ) ?: throw StorageStockQuantityNotFoundException("notFound", "Not found storage stock quantity")
    }


    fun getTotalQuantityByPharmaIdAndStorageId(
        pharmaId: Long,
        storageId: Long,
    ): Double {
        return storageStockQuantityRepository.getTotalQuantityByPharmaIdAndStorageId(
            pharmaId,
            storageId
        )
    }

    fun searchPharmaWithRemain(
        search: SearchPharmaWithRemainDTO,
        pageable: Pageable,
    ): Page<StorageStockQuantityProjectionDTO> {
        return storageStockQuantityRepository.searchPharmaWithRemain(search, pageable)
    }

    fun searchBatchesWithRemain(
        search: SearchBatchesWithRemainDTO,
        pageable: Pageable,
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

    fun checkPharmaWithRemain(pharmaIds: List<Long>, storageId: Long) =
        storageStockQuantityRepository.checkPharmaRemain(pharmaIds.toTypedArray(), storageId)

    fun getStockQuantityByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: Long,
        storageId: Long, batchNumber: String,
    ) {
        return
    }

    fun plusQuantityByStorageStock(
        quantity: Long,
        storageStockQuantity: StorageStockQuantity,
    ) {
        val current = storageStockQuantityRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            storageStockQuantity.pharmaId!!, storageStockQuantity.storageId!!, storageStockQuantity.batchNumber!!
        )
        if (current == null) {
            storageStockQuantityRepository.save(storageStockQuantity)
        } else {
            current.quantity = current.quantity?.plus(quantity)
            storageStockQuantityRepository.save(current)
        }
    }

    fun getTotalQuantityByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: Long,
        storageId: Long,
        batchNumber: String,
    ): Double {
        return storageStockQuantityRepository.getTotalQuantityByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId,
            storageId,
            batchNumber
        )
    }

    fun getBatchesOrdered(search: SearchBatchOrdered): List<StorageStockQuantity> {
        return storageStockQuantityRepository.getBatchesOrdered(search)
    }
}