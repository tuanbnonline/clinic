package vn.vietlife.pharmaservice.business.pharmaStandard.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.request.StoragePharmaStandardRequest
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.response.StoragePharmaStandardDetailResponse
import vn.vietlife.pharmaservice.business.pharmaStandard.entity.StoragePharmaStandard
import vn.vietlife.pharmaservice.business.pharmaStandard.entity.StoragePharmaStandardDetail
import vn.vietlife.pharmaservice.business.pharmaStandard.repository.StoragePharmaStandardDetailRepository
import java.util.*

@Service
class StoragePharmaStandardDetailService(
    private val storagePharmaStandardDetailRepository: StoragePharmaStandardDetailRepository,
    private val modelMapper: ModelMapper,
) {
    fun saveAll(
        storagePharmaStandard: StoragePharmaStandard,
        request: StoragePharmaStandardRequest,
    ): List<StoragePharmaStandardDetail> {
        return request.details.map {
            val detail = modelMapper.map(it, StoragePharmaStandardDetail::class.java)
            detail.storageUsageStandardId = storagePharmaStandard.id
            detail.id = null
            detail
        }.also {
            storagePharmaStandardDetailRepository.saveAll(it)

        }
    }

    fun findByStoragePharmaStandardId(id: UUID): List<StoragePharmaStandardDetailResponse> {
        return storagePharmaStandardDetailRepository.findAllByStorageUsageStandardId(id)
    }

    fun deleteAllByStoragePharmaStandardId(id: UUID) {
        return storagePharmaStandardDetailRepository.deleteAllByStorageUsageStandardId(id)
    }
}