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
import vn.vietlife.pharmaservice.business.pharma.exception.StorageStockQuantityNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockQuantityRepository

@Service
@Transactional
class StorageStockQuantityService(
    val storageStockQuantityRepository: StorageStockQuantityRepository
) {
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

    fun create(entity: StorageStockQuantity): StorageStockQuantity {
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

    fun distributeBatchByPharmaIdAndStorageId(
        pharmaId: Long,
        storageId: Long,
        quantity: Int,
        ignoreBooking: Boolean = true,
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
        when (ignoreBooking) {
            true -> {

            }

            false -> TODO("NOT implemented yet")
        }



        return rs
    }


    fun checkPharmaWithRemain(pharmaIds: List<Long>, storageId: Long) =
        storageStockQuantityRepository.checkPharmaRemain(pharmaIds.toTypedArray(), storageId)
}