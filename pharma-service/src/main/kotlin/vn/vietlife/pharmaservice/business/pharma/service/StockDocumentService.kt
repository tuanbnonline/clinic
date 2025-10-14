package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocPurposeProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
class StockDocumentService(
    protected val stockDocumentRepository: StockDocumentRepository,
    protected val modelMapper: ModelMapper,
    protected val i18n: I18n,
    protected val outpatientClient: OutpatientClient,
    protected val requestUtils: RequestUtils,
    protected val jpaUtils: JpaUtils,
    protected val stockDocumentDetailService: StockDocumentDetailService,
) {


    fun search(search: SearchStockDocumentRequest, pageable: Pageable): Page<StockDocumentProjection> {
        return stockDocumentRepository.search(search, pageable)
    }

    fun getById(id: UUID): StockDocument {
        return stockDocumentRepository.findFirstByIdAndIsDeletedFalse(id)
            ?: throw StockDocumentNotFoundException(
                "notFound",
                i18n.getMessage("stockDocument.notFound")
            )
    }

    fun getByIdDetail(id: UUID): Any {
        return stockDocumentRepository.findByIdDetail(id)
    }

    fun findByIdDetail(id: UUID): StockDocumentProjection {
        return stockDocumentRepository.findByIdDetail(id)
    }


    fun create(stockDocument: StockDocumentRequestDTO): StockDocument {
        val entity = StockDocument().apply {
            modelMapper.map(stockDocument, this)
            if (stockDocument.purposeId == null && stockDocument.purposeCode != null) {
                purposeId = getPurposeIdByCode(stockDocument.purposeCode!!)
            }
            if (stockDocument.code == null && stockDocument.purposeCode != null) {
                code = generateCodeByPurpose(stockDocument.purposeCode!!)
            }
        }
        return stockDocumentRepository.save(entity)
    }

    fun create(stockDocumentEntity: StockDocument): StockDocument {
        return stockDocumentRepository.save(stockDocumentEntity)
    }

    fun update(id: UUID, stockDocument: StockDocumentRequestDTO): StockDocument {
        getById(id)
        val entity = StockDocument().apply {
            modelMapper.map(stockDocument, this)
            this.id = id
        }
        return stockDocumentRepository.save(entity)
    }

    fun updateCustomerInfo(id: UUID, stockDocument: StockDocumentRequestDTO): StockDocument {
        getById(id).apply {
            this.customerId = stockDocument.customerId
            this.customerPhone = stockDocument.customerPhone
            this.customerName = stockDocument.customerName
            this.customerFulladd = stockDocument.customerFulladd
            this.customerAddId = stockDocument.customerAddId
            this.customerAddText = stockDocument.customerAddText
            this.customerDob = stockDocument.customerDob
            this.customerGender = stockDocument.customerGender

        }
        val entity = StockDocument().apply {
            modelMapper.map(stockDocument, this)
            this.id = id
        }
        return stockDocumentRepository.save(entity)
    }

    fun delete(id: UUID): UUID {
        getById(id).run {
            this.isDeleted = true
            stockDocumentDetailService.deleteAllByPsdId(id)
            stockDocumentRepository.save(this)
        }
        return id
    }


    fun getPurposeIdByCode(purposeCode: StockDocPurpose): UUID? {
        return stockDocumentRepository.getPurposeIdByCode(purposeCode.code)
    }

    fun getPurposeOptionsByCodes(purposes: List<StockDocPurpose>): List<StockDocPurposeProjection> {
        val codes = purposes.map { it.code }
        val purposeGroupCode = CategoryGroupCode.STOCK_DOC_PURPOSE.code
        return stockDocumentRepository.getPurposeOptionsByCodes(codes, purposeGroupCode)
    }

    fun generateCodeByPurpose(purposeCode: StockDocPurpose): String {
        val now = LocalDate.now()
        val siteCode = (requestUtils.getSiteCode()!!)
        val fixCode = purposeCode.generateFixCode ?: throw RuntimeException("fix code not found")
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val current = jpaUtils.getCurrentSeqByTableName("stock_document_${purposeCode.name.lowercase()}").toString()
            .padStart(3, '0')
        return "$fixCode.$siteCode.$dateCode.$current".also {
            jpaUtils.increaseSeqByTableName("stock_document_${purposeCode.name.lowercase()}")
        }
    }

    fun existById(id: UUID) = stockDocumentRepository.existsByIdAndIsDeletedFalse(id)
}