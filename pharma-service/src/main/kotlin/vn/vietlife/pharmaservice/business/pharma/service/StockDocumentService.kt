package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocPurposeProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentException
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
open class StockDocumentService(
    protected val stockDocumentRepository: StockDocumentRepository,
    protected val modelMapper: ModelMapper,
    protected val outpatientClient: OutpatientClient,
    protected val requestUtils: RequestUtils,
    protected val jpaUtils: JpaUtils,
    protected val i18n: I18n,
    protected val stockDocumentDetailService: StockDocumentDetailService,
) {


    fun search(search: SearchStockDocumentRequest, pageable: Pageable): Page<StockDocumentProjection> {
        return stockDocumentRepository.search(search, pageable)
    }

    fun getById(id: UUID): StockDocument {
        return stockDocumentRepository.findFirstByIdAndIsDeletedFalse(id)
            ?: throw StockDocumentNotFoundException(
                "notFound",
                i18n.getMessage("Không tìm thấy chứng từ")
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

    fun save(stockDocumentEntity: StockDocument): StockDocument {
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

    fun getPurposeIdsByCodes(purposeCodes: List<StockDocPurpose>): List<UUID> {
        return getPurposeOptionsByCodes(purposeCodes).mapNotNull { it.getId() }
    }

    fun getPurposeIdsByCodes(vararg purposeCodes: StockDocPurpose): List<UUID> {
        return getPurposeOptionsByCodes(listOf(*purposeCodes)).mapNotNull { it.getId() }
    }

    fun getPurposeOptionsByCodes(purposes: List<StockDocPurpose>): List<StockDocPurposeProjection> {
        val codes = purposes.map { it.code }
        val purposeGroupCode = CategoryGroupCode.STOCK_DOC_PURPOSE.code
        return stockDocumentRepository.getPurposeOptionsByCodes(codes, purposeGroupCode)
    }

    fun generateCodeByPurpose(purposeCode: StockDocPurpose): String {
        val now = LocalDate.now()
        val siteCode = (requestUtils.getSiteCode()!!)
        val fixCode = purposeCode.generateFixCode ?: throw RuntimeException("Không tìm thấy mã fix")
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val current = jpaUtils.getCurrentSeqByTableName("stock_document_${purposeCode.name.lowercase()}").toString()
            .padStart(3, '0')
        return "$fixCode.$siteCode.$dateCode.$current".also {
            jpaUtils.increaseSeqByTableName("stock_document_${purposeCode.name.lowercase()}")
        }
    }

    fun existById(id: UUID) = stockDocumentRepository.existsByIdAndIsDeletedFalse(id)

    fun completed(id: UUID, handle: (StockDocument) -> Unit = {}): StockDocument {
        return getById(id).run {
            if (this.status == StockDocumentStatus.COMPLETED) {
                throw StockDocumentException("alreadyCompleted", "Chứng từ đã hoàn thành không thể xác nhận")
            }
            if (this.status == StockDocumentStatus.CANCELLED) {
                throw StockDocumentException("alreadyCancelled", "Chứng từ đã hủy không thể xác nhận")
            }

            handle(this)
            status = StockDocumentStatus.COMPLETED
            stockDocumentRepository.save(this)
        }
    }

    fun cancel(id: UUID, handle: (StockDocument) -> Unit = {}): StockDocument {
        return getById(id).run {
            if (this.status == StockDocumentStatus.CANCELLED) {
                throw StockDocumentException("alreadyCancelled", "Chứng từ đã hủy không thể hủy tiếp")
            }
            handle(this)
            status = StockDocumentStatus.CANCELLED
            stockDocumentRepository.save(this)
        }
    }

    fun getDetailByPsdId(id: UUID): List<StockDocumentDetail> {
        return stockDocumentDetailService.getAllDetailByPsdId(id)
    }
}