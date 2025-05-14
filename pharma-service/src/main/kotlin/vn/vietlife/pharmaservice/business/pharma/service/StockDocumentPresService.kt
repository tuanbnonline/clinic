package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.CategoryCode
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.pharmaservice.business.pharma.constant.PresType
import vn.vietlife.pharmaservice.business.pharma.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.request.*
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPresDetailDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PresPatientSearchProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentPresPendingProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentPresNotFoundException
import vn.vietlife.pharmaservice.business.pharma.feign.AdminClient
import vn.vietlife.pharmaservice.business.pharma.feign.OutpatientClient
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentPresRepository
import vn.vietlife.utils.string.generateRandomString
import java.math.BigDecimal

@Service
@Transactional
class StockDocumentPresService(
    private val stockDocumentPresRepository: StockDocumentPresRepository,
    private val outPatientClient: OutpatientClient,
    private val modelMapper: ModelMapper,
    private val stockDocumentService: StockDocumentService,
    private val stockDocumentDetailService: StockDocumentDetailService,
    private val stockDocumentPatientService: StockDocumentPatientService,
    private val storageStockBookingService: StorageStockBookingService,
    private val adminClient: AdminClient,
    private val storageStockBookingDetailService: StorageStockBookingDetailService,
) {
    fun search(search: SearchStockDocumentPresDTO, pageable: Pageable): Page<StockDocumentPres> {
        return stockDocumentPresRepository.search(search, pageable)
    }

    fun getById(id: Long): StockDocumentPresDTO {
        return StockDocumentPresDTO(
            stockDocumentPresRepository.findById(id)
                .orElseThrow { StockDocumentPresNotFoundException("notFound", "StockDocumentNotFound") }
        )
    }

    fun create(model: StockDocumentPres): StockDocumentPresDTO {
        return StockDocumentPresDTO(stockDocumentPresRepository.save(model))
    }

    fun update(id: Long, model: StockDocumentPres): StockDocumentPresDTO {
        getById(id)
        return StockDocumentPresDTO(
            stockDocumentPresRepository.save(model.apply { this.id = id })
        )
    }

    fun delete(id: Long): Long {
        throw RuntimeException("Can not do this")
    }

    fun searchPending(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable
    ): Page<StockDocumentPresPendingProjection> {
        return stockDocumentPresRepository.searchPending(search, pageable = pageable)
    }


    fun searchByPatient(search: PresPatientSearchRequestDTO, pageable: Pageable): Page<PresPatientSearchProjection> {
        return stockDocumentPresRepository.searchByPatient(search, pageable = pageable)

    }

    fun createTempStockDocument(model: StockDocumentRetailRequestDTO): StockDocument {
        val purpose = adminClient.search(
            CategorySearchModel(
                groupCode = CategoryGroupCode.STOCK_DOC_PURPOSE.code,
                code = CategoryCode.XBLNT.code
            ),
            pageable = PageRequest.of(0, 1)
        ).data.content.firstOrNull()
        if (purpose == null) {
            throw RuntimeException("purpose not found")
        }
        val patient = CreatePatientDTO(
            fullName = model.customerName,
            phoneNumber = model.customerPhone,
            gender = model.customerGender,
            dateOfBirth = model.customerDob,
            wardId = model.customerAddId,
            address = model.customerAddText,
            fullAddress = model.customerFulladd,
        )
        val patientRs = outPatientClient.createPatient(patient).data!!
        //Luu stock document
        return stockDocumentService.create(
            modelMapper.map(model, StockDocument::class.java).apply {
                this.customerId = patientRs.id
                code = "TEMP_" + generateRandomString(5)
                status = StockDocumentStatus.WAITING_EXPORT
                purposeId = purpose.id!!
                customerCode = patientRs.code
            }
        )
    }

    fun createPresDetail(detail: StockDocumentPatientRequestDTO): MutableList<StockDocumentPatientDTO> {

        //Them vao bang booking
        if (detail.pharmaId == null || detail.storageId == null || detail.quantity == null || detail.psdId == null) {
            throw RuntimeException("Đặt thuốc thất bại")
        }
        val psdDetailIds =
            stockDocumentDetailService.deleteByPharmaIdAndPsdId(pharmaId = detail.pharmaId!!, psdId = detail.psdId!!)
        stockDocumentPatientService.deleteByPsdDetailIds(psdDetailIds)

        val createBooking = storageStockBookingService.createBooking(
            detail.psdId!!,
            StorageStockBookingRequestDTO(
                pharmaId = detail.pharmaId!!,
                storageId = detail.storageId,
                bookingValue = detail.quantity!!.toDouble(),
            ).apply {
                modelMapper.map(detail, this)
            }
        )
        //Tao stockDocumentDetail,stockDocumentPatient
        //Xoa trong detail nhung pharmaId giong thuoc dang book roi tao lai, tuong tu voi patient
        createBooking.forEach { pharma ->
            val documentDetail = modelMapper.map(detail, StockDocumentDetail::class.java).apply {
                this.psdId = detail.psdId!!
                this.quantity = pharma.quantity
                this.priceSell = detail.priceSell
                this.purchasePrice = BigDecimal(0)
                this.vatRate = detail.vatRate
                this.vatValue = BigDecimal(pharma.quantity!!).times(BigDecimal(detail.vatRate ?: 0.0))
            }
            val documentPatient = modelMapper.map(detail, StockDocumentPatient::class.java)
            stockDocumentDetailService.create(documentDetail)
            stockDocumentPatientService.create(documentPatient.apply {
                this.psdDetailId = documentDetail.id
                this.quantity = pharma.quantity
                this.vatRate = detail.vatRate
                this.vatValue = BigDecimal(pharma.quantity!!).times(BigDecimal(detail.vatRate ?: 0.0))
            })
        }

        return createBooking
    }

    fun getByIdDetail(id: Long, type: PresType): StockDocumentPresDetailDTO {
        return when (type) {
            PresType.RETAIL -> {
                stockDocumentService.getStockDocumentPresDetailById(id)
            }
        }
    }


}