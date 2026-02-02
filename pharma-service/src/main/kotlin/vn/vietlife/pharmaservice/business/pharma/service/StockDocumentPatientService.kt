package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockpres.StockPresDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentPresException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentPatientRepository
import vn.vietlife.utils.feign.common.AdminClient
import java.util.*

@Service
class StockDocumentPatientService(
    private val stockDocumentPatientRepository: StockDocumentPatientRepository,
    private val adminClient: AdminClient,
) {
    fun search(search: SearchStockDocumentPatientDTO, pageable: Pageable): Page<StockDocumentPatient> {
        return stockDocumentPatientRepository.search(search, pageable)
    }

    fun getByIdMoreDetail(id: UUID): StockDocumentPatientDTO {
        return StockDocumentPatientDTO(
            stockDocumentPatientRepository.findByIdAndIsActiveTrueAndIsDeletedFalse(id)
                ?: throw RuntimeException("Không tìm thấy chứng từ xuất của bệnh nhân")
        )
    }

    fun getById(id: UUID): StockDocumentPatient {
        return stockDocumentPatientRepository.findByIdAndIsActiveTrueAndIsDeletedFalse(id)
            ?: throw RuntimeException("Không tìm thấy chứng từ xuất của bệnh nhân")

    }

    fun create(model: StockDocumentPatient): StockDocumentPatientDTO {
        return StockDocumentPatientDTO(
            stockDocumentPatientRepository.save(model)
        )
    }

    fun update(id: UUID, model: StockDocumentPatient): StockDocumentPatientDTO {
        getById(id)
        return StockDocumentPatientDTO(stockDocumentPatientRepository.save(model.apply { this.id = id }))
    }

    fun delete(id: UUID) {
        getById(id).apply {
            this.isDeleted = true
            stockDocumentPatientRepository.save(this)
        }
    }

    fun deleteByPsdDetailIds(psdDetailIds: List<UUID>) {
        stockDocumentPatientRepository.findByPsdDetailIdInAndIsActiveTrueAndIsDeletedFalse(psdDetailIds).forEach {
            it.isDeleted = true
            stockDocumentPatientRepository.save(it)
        }
    }

    fun deleteAllByIds(ids: Collection<UUID>) {
        ids.forEach {
            delete(it)
        }
    }

    fun getStockDocumentPatientsByPsdId(psdId: UUID): List<StockPresDetailItemProjection> {
        return stockDocumentPatientRepository.getStockDocumentPatientsByPsdId(psdId)
    }

    fun getByPsdDetailId(psdDetailId: UUID): StockDocumentPatient {
        return stockDocumentPatientRepository.findByPsdDetailIdAndIsActiveTrueAndIsDeletedFalse(psdDetailId)
            ?: throw StockDocumentPresException("notFound", "Không tìm thấy chi tiết chứng từ của đơn thuốc")
    }

    fun save(patientDetail: StockDocumentPatient): StockDocumentPatient {
        return stockDocumentPatientRepository.save(patientDetail)

    }
}