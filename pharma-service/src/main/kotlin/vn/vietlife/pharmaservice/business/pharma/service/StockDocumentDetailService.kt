package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.I18n
import vn.vietlife.pharmaservice.business.pharma.dto.DistributedBatchPharma
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentDetailDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentDetailRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentDetailProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stocksupplier.PharmaLastestSupplyProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentDetailNotFoundException
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import java.util.*

@Service
@Transactional
class StockDocumentDetailService(
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val modelMapper: ModelMapper,
    private val i18n: I18n,
) {
    fun search(search: SearchStockDocumentDetailDTO, pageable: Pageable): Page<StockDocumentDetailProjection> {
        return stockDocumentDetailRepository.search(search, pageable)
    }

    fun getAllByPsdId(stockDocumentId: UUID?): MutableList<StockDocumentDetailProjection> {
        return search(
            SearchStockDocumentDetailDTO(
                stockDocumentId = stockDocumentId
            ), Pageable.unpaged()
        ).content
    }

    fun getAllDetailByPsdId(stockDocumentId: UUID): List<StockDocumentDetail> {
        return stockDocumentDetailRepository.findByPsdIdAndIsDeletedFalseAndIsActiveTrue(stockDocumentId)
    }

    fun getById(id: UUID): StockDocumentDetail {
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

    fun save(entity: StockDocumentDetail): StockDocumentDetail {
        return stockDocumentDetailRepository.save(entity)
    }

    fun update(id: UUID, body: StockDocumentDetailRequestDTO): StockDocumentDetail {
        getById(id)
        val entity = StockDocumentDetail().apply {
            modelMapper.map(body, this)
            this.id = id
        }
        return stockDocumentDetailRepository.save(entity)
    }

    fun delete(id: UUID): UUID {
        getById(id).run {
            this.isDeleted = true
            stockDocumentDetailRepository.save(this)
        }
        return id
    }

    fun getNumBookingByPsdIdAndPharmaId(psdId: UUID, pharmaId: UUID): Double {
        return stockDocumentDetailRepository.getNumBookingByPsdIdAndPharmaId(psdId, pharmaId)
    }

    fun deleteByPharmaIdAndPsdId(pharmaId: UUID, psdId: UUID): List<UUID> {
        return stockDocumentDetailRepository.findByPharmaIdAndPsdIdAndIsActiveTrueAndIsDeletedFalse(pharmaId, psdId)
            .map {
                it.isDeleted = true
                val saved = stockDocumentDetailRepository.save(it)
                saved.id!!
            }
    }

    fun deleteAllByPsdId(psdId: UUID) {
        stockDocumentDetailRepository.findAllByPsdIdAndIsDeleted(psdId).map {
            it.isDeleted = true
            it
        }.also {
            stockDocumentDetailRepository.saveAll(it)
        }
    }

    fun getAllByPsdIdAndPharmaId(psdId: UUID, pharmaId: UUID): List<StockDocumentDetail> {
        return stockDocumentDetailRepository.findByPsdIdAndPharmaIdAndIsDeletedAndIsActive(psdId, pharmaId)
    }

    fun createMultiple(body: List<StockDocumentDetailRequestDTO>): List<StockDocumentDetail> {
        return body.map {
            create(it)
        }
    }

    fun createAllByDistributed(
        distributedPharma: List<DistributedBatchPharma>,
        psdId: UUID,
        presDetailId: UUID? = null,
    ): List<StockDocumentDetail> {
        return distributedPharma.map {
            it.toStockDocumentDetail(psdId, presDetailId = presDetailId)
        }.run {
            stockDocumentDetailRepository.saveAll(this)
        }
    }

    fun getPharmaLatestSupply(pharmaId: UUID, purposeId: UUID): PharmaLastestSupplyProjection? {
        return stockDocumentDetailRepository.getPharmaLatestSupply(pharmaId, purposeId)
    }

    fun findDetailByPharmaIdDocReceiptIdAndBatchNumber(
        pharmaId: UUID,
        docReceiptId: UUID,
        batchNumber: String
    ): StockDocumentDetail {
        return stockDocumentDetailRepository.findByPharmaIdAndPsdIdAndBatchNumberAndIsDeletedFalseAndIsActiveTrue(
            pharmaId,
            docReceiptId,
            batchNumber
        ) ?: throw StockDocumentDetailNotFoundException("notFound", "Không tìm thấy chi tiết chứng từ")
    }

    fun saveAll(details: List<StockDocumentDetail>): List<StockDocumentDetail> {
        return stockDocumentDetailRepository.saveAll(details)
    }
}