package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentPatientProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient
import vn.vietlife.pharmaservice.business.pharma.feign.AdminClient
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentPatientRepository

@Service
class StockDocumentPatientService(
    private val stockDocumentPatientRepository: StockDocumentPatientRepository,
    private val adminClient: AdminClient,
) {
    fun search(search: SearchStockDocumentPatientDTO, pageable: Pageable): Page<StockDocumentPatient> {
        return stockDocumentPatientRepository.search(search, pageable)
    }

    fun getByIdMoreDetail(id: Long): StockDocumentPatientDTO {
        return StockDocumentPatientDTO(
            stockDocumentPatientRepository.findByIdAndIsActiveTrueAndIsDeletedFalse(id)
                ?: throw RuntimeException("Unknown error occurred")
        )
    }

    fun getById(id: Long): StockDocumentPatient {
        return stockDocumentPatientRepository.findByIdAndIsActiveTrueAndIsDeletedFalse(id)
            ?: throw RuntimeException("Unknown error occurred")

    }

    fun create(model: StockDocumentPatient): StockDocumentPatientDTO {
        return StockDocumentPatientDTO(
            stockDocumentPatientRepository.save(model)
        )
    }

    fun update(id: Long, model: StockDocumentPatient): StockDocumentPatientDTO {
        getById(id)
        return StockDocumentPatientDTO(stockDocumentPatientRepository.save(model.apply { this.id = id }))
    }

    fun delete(id: Long) {
        getById(id).apply {
            this.isDeleted = true
            stockDocumentPatientRepository.save(this)
        }
    }

    fun deleteByPsdDetailIds(psdDetailIds: List<Long>) {
        stockDocumentPatientRepository.findByPsdDetailIdInAndIsActiveTrueAndIsDeletedFalse(psdDetailIds).forEach {
            it.isDeleted = true
            stockDocumentPatientRepository.save(it)
        }
    }

    fun getStockDocumentPatientsByPsdId(psdId: Long): List<StockDocumentPatientProjection> {
        return stockDocumentPatientRepository.getStockDocumentPatientsByPsdId(psdId)
    }
}