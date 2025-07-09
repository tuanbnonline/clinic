package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.pharmaservice.business.constant.PresType
import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.request.ExportPresRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPresDetailDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocPurposeProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.feign.dto.response.PatientFeignResponse

@Service
@Transactional
class StockDocumentService(
    protected val stockDocumentRepository: StockDocumentRepository,
    protected val stockDocumentPatientService: StockDocumentPatientService,
    protected val bookingDetailService: StorageStockBookingDetailService,
    protected val modelMapper: ModelMapper,
    protected val i18n: I18n,
    protected val outpatientClient: OutpatientClient
) {
    fun search(search: SearchStockDocumentRequest, pageable: Pageable): Page<StockDocumentProjection> {
        return stockDocumentRepository.search(search, pageable)
    }

    fun getById(id: Long): StockDocument {
        return stockDocumentRepository.findFirstByIdAndIsDeletedFalse(id)
            ?: throw StockDocumentNotFoundException(
                "notFound",
                i18n.getMessage("stockDocument.notFound")
            )
    }

    fun getByIdDetail(id: Long): Any {
        return stockDocumentRepository.findByIdDetail(id)
    }


    fun save(stockDocument: StockDocumentRequestDTO): StockDocument {
        val entity = StockDocument().apply {
            modelMapper.map(stockDocument, this)
        }
        return stockDocumentRepository.save(entity)
    }

    fun save(stockDocumentEntity: StockDocument): StockDocument {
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

    fun updateCustomerInfo(id: Long, stockDocument: StockDocumentRequestDTO): StockDocument {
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

    fun delete(id: Long): Long {
        getById(id).run {
            this.isDeleted = true
            stockDocumentRepository.save(this)
        }
        return id
    }

    fun getStockDocumentPresDetailById(psdId: Long): StockDocumentPresDetailDTO {
        val rs = StockDocumentPresDetailDTO(
            psdId = psdId,
        )
        getById(psdId).run {
            val patientInfo = getPatientInfo(this.customerId!!)
            rs.presCode = this.code
            rs.approverId = this.approverId
            rs.approverName = this.approverName
            rs.patientId = this.customerId
            rs.patientName = this.customerName
            rs.patientDob = this.customerDob
            rs.patientAdmAddressId = this.customerAddId
            rs.patientAddress = this.customerAddText
            rs.patientFullAddress = this.customerFulladd
            rs.genderId = this.customerGender
            rs.patientPhoneNumber = this.customerPhone
            rs.pid = patientInfo?.code
        }
        rs.stockDocumentPatients = stockDocumentPatientService.getStockDocumentPatientsByPsdId(psdId)
        return rs
    }

    private fun getPatientInfo(patientId: Long): PatientFeignResponse? {
        return outpatientClient.getById(patientId).data
    }

    fun export(body: ExportPresRequestDTO): StockDocument {
        // Đổi trạng thái stock document
        //Tru di trong bang stock quantity
        return when (body.type) {
            PresType.RETAIL -> getById(body.psdId).run {
                status = StockDocumentStatus.EXPORTED
                stockDocumentRepository.save(this)
            }
        }
    }

    fun declined(body: ExportPresRequestDTO): StockDocument {
        return when (body.type) {
            PresType.RETAIL -> getById(body.psdId).run {
                isReceived = false
                bookingDetailService.restoreBookingByPatientDeclined(body.psdId)
                stockDocumentRepository.save(this)
            }
        }
    }

    fun unDeclined(body: ExportPresRequestDTO): StockDocument {
        return when (body.type) {
            PresType.RETAIL -> getById(body.psdId).run {
                isReceived = true
                stockDocumentRepository.save(this)
            }
        }
    }

    fun getPurposeIdByCode(purposeCode: StockDocPurpose): Long? {
        return stockDocumentRepository.getPurposeIdByCode(purposeCode.code)
    }

    fun getPurposeOptionsByCodes(purposes: List<StockDocPurpose>): List<StockDocPurposeProjection> {
        val codes = purposes.map { it.code }
        val purposeGroupCode = CategoryGroupCode.STOCK_DOC_PURPOSE.code
        return stockDocumentRepository.getPurposeOptionsByCodes(codes, purposeGroupCode)
    }
}