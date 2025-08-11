package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentDetailDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentDetailRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentDetailProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository

@Service
class StockDocumentDetailService(
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val modelMapper: ModelMapper,
    private val i18n: I18n,
) {
    fun search(search: SearchStockDocumentDetailDTO, pageable: Pageable): Page<StockDocumentDetailProjection> {
        return stockDocumentDetailRepository.search(search, pageable)
    }

    fun getById(id: Long): StockDocumentDetail {
        return stockDocumentDetailRepository.findFirstByIdAndIsActiveTrueAndIsDeletedFalse(id)
            ?: throw StockDocumentNotFoundException(
                "notFound",
                i18n.getMessage("stockDocumentDetail.notFound")
            )
    }

    fun create(body: StockDocumentDetailRequestDTO): StockDocumentDetail {
        val entity = StockDocumentDetail().apply {
            modelMapper.map(body, this)
        }
        return stockDocumentDetailRepository.save(entity)
    }

    fun create(entity: StockDocumentDetail): StockDocumentDetail {
        return stockDocumentDetailRepository.save(entity)
    }

    fun update(id: Long, body: StockDocumentDetailRequestDTO): StockDocumentDetail {
        getById(id)
        val entity = StockDocumentDetail().apply {
            modelMapper.map(body, this)
            this.id = id
        }
        return stockDocumentDetailRepository.save(entity)
    }

    fun delete(id: Long): Long {
        getById(id).run {
            this.isDeleted = true
            stockDocumentDetailRepository.save(this)
        }
        return id
    }

    fun getNumBookingByPsdIdAndPharmaId(psdId: Long, pharmaId: Long): Double {
        return stockDocumentDetailRepository.getNumBookingByPsdIdAndPharmaId(psdId, pharmaId)
    }

    fun deleteByPharmaIdAndPsdId(pharmaId: Long, psdId: Long): List<Long> {
        return stockDocumentDetailRepository.findByPharmaIdAndPsdIdAndIsActiveTrueAndIsDeletedFalse(pharmaId, psdId)
            .map {
                it.isDeleted = true
                val saved = stockDocumentDetailRepository.save(it)
                saved.id!!
            }
    }

    fun deleteAllByPsdId(psdId: Long) {
        stockDocumentDetailRepository.deleteAllByPsdIdAndIsDeleted(psdId)
    }
}