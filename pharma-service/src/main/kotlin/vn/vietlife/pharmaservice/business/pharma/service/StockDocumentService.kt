package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository

@Service
class StockDocumentService(
    private val stockDocumentRepository: StockDocumentRepository,
    private val modelMapper: ModelMapper,
    private val i18n: I18n,
) {
    fun search(search: SearchStockDocumentDTO, pageable: Pageable): Page<StockDocumentDTO> {
        return stockDocumentRepository.search(search, pageable)
    }

    fun getById(id: Long): StockDocument {
        return stockDocumentRepository.findFirstByIdAndIsActiveTrueAndIsDeletedFalse(id)
            ?: throw StockDocumentNotFoundException(
                "notFound",
                i18n.getMessage("stockDocument.notFound")
            )
    }

    fun create(stockDocument: StockDocumentRequestDTO): StockDocument {
        val entity = StockDocument().apply {
            modelMapper.map(stockDocument, this)
        }
        return stockDocumentRepository.save(entity)
    }
    fun create(stockDocumentEntity: StockDocument): StockDocument {
        return stockDocumentRepository.save(stockDocumentEntity)
    }

    fun update(id: Long, stockDocument: StockDocumentRequestDTO): StockDocument {
        getById(id)
        val entity = StockDocument().apply {
            modelMapper.map(stockDocument, this)
            this.id = id
        }
        return stockDocumentRepository.save(entity)
    }

    fun delete(id: Long): Long {
        getById(id).run {
            this.isDeleted = true
            stockDocumentRepository.save(this)
        }
        return id
    }
}