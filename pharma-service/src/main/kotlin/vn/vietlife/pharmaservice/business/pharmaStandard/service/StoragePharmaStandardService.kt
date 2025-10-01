package vn.vietlife.pharmaservice.business.pharmaStandard.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.request.SearchStoragePharmaStandardRequest
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.request.StoragePharmaStandardRequest
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.response.StoragePharmaStandardProjection
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.response.StoragePharmaStandardResponse
import vn.vietlife.pharmaservice.business.pharmaStandard.entity.StoragePharmaStandard
import vn.vietlife.pharmaservice.business.pharmaStandard.exception.StoragePharmaStandardNotFoundException
import vn.vietlife.pharmaservice.business.pharmaStandard.repository.StoragePharmaStandardRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
class StoragePharmaStandardService(
    private val storagePharmaStandardDetailService: StoragePharmaStandardDetailService,
    private val storagePharmaStandardRepository: StoragePharmaStandardRepository,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
) {
    fun createStoragePharmaStandard(request: StoragePharmaStandardRequest): StoragePharmaStandard {
        val general = modelMapper.map(request.general, StoragePharmaStandard::class.java).apply {
            code = generateCode()
        }
        storagePharmaStandardRepository.save(general)
        storagePharmaStandardDetailService.saveAll(general, request)
        return general
    }

    fun updateStoragePharmaStandard(id: UUID, body: StoragePharmaStandardRequest): StoragePharmaStandard {
        val general = getById(id)
        general.apply {
            name = body.general?.name
            scope = body.general?.scope
            storageId = body.general?.storageId
            isActive = body.general?.isActive
            note = body.general?.note
        }
        storagePharmaStandardRepository.save(general)
        storagePharmaStandardDetailService.deleteAllByStoragePharmaStandardId(id)
        storagePharmaStandardDetailService.saveAll(general, body)
        return general
    }

    fun search(search: SearchStoragePharmaStandardRequest, pageable: Pageable): Page<StoragePharmaStandardProjection> {
        return storagePharmaStandardRepository.search(search, pageable)
    }

    fun getByIdDetail(id: UUID): StoragePharmaStandardResponse {
        val rs = StoragePharmaStandardResponse()
        val general = getById(id)
        modelMapper.map(general, rs.general)
        rs.details = storagePharmaStandardDetailService.findByStoragePharmaStandardId(id)
        return rs
    }

    fun getById(id: UUID): StoragePharmaStandard {
        return storagePharmaStandardRepository.findByIdAndIsDeleted(id)
            ?: throw StoragePharmaStandardNotFoundException("notFound", "Storage pharma standard not found")
    }

    fun deleteStoragePharmaStandard(id: UUID): StoragePharmaStandard {
        return getById(id).apply {
            isDeleted = true
            storagePharmaStandardRepository.save(this)
        }
    }

    private fun generateCode(): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = "DMVT"
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("storage_pharma_standard")}".padStart(2, '0')
        return "${fixCode}.${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName("storage_pharma_standard")
        }
    }


}