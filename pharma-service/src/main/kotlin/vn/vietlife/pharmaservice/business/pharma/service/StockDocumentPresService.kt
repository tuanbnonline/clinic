package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.dto.request.CreatePatientDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.PresPatientSearchRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentRetailRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PresPatientSearchProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import vn.vietlife.pharmaservice.business.pharma.exception.StockDocumentPresNotFoundException
import vn.vietlife.pharmaservice.business.pharma.feign.OutpatientClient
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentPresRepository

@Service
@Transactional
class StockDocumentPresService(
    private val stockDocumentPresRepository: StockDocumentPresRepository,
    private val outPatientClient: OutpatientClient,
    private val modelMapper: ModelMapper,
    private val stockDocumentService: StockDocumentService,
    private val stockDocumentDetailService: StockDocumentDetailService,
    private val stockDocumentPatientService: StockDocumentPatientService,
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

    fun searchPending(search: SearchStockDocumentPresDTO, pageable: Pageable): Page<StockDocumentPres> {
        return stockDocumentPresRepository.searchPending(search, pageable)
    }

    fun createRetail(model: StockDocumentRetailRequestDTO): Any {
        val patient = CreatePatientDTO(
            fullName = model.customerName,
            phoneNumber = model.customerPhone,
            gender = model.customerGender,
            yearOfBirth = model.customerDob,
            wardId = model.customerAddId,
            address = model.customerAddText,
            fullAddress = model.customerFulladd,
        )
        val patientRs = outPatientClient.createPatient(patient).data!!
        //Luu stock document
        val stockDocument = modelMapper.map(model, StockDocument::class.java).apply {
            this.customerId = patientRs.id
        }
        stockDocumentService.create(stockDocument)
        //Luu stock detail & patient
        model.documentPatients.forEach { pharma ->
            val documentDetail = modelMapper.map(pharma, StockDocumentDetail::class.java).apply {}
            val documentPatient = modelMapper.map(pharma, StockDocumentPatient::class.java).apply {}
            stockDocumentDetailService.create(documentDetail.apply {
                this.psdId = stockDocument.id
            })
            stockDocumentPatientService.create(documentPatient.apply {
                this.psdDetailId = documentDetail.id
                this.patientId = patientRs.id
            })
        }

        return "OK"


    }

    fun searchByPatient(search: PresPatientSearchRequestDTO, pageable: Pageable): Page<PresPatientSearchProjection> {
        return stockDocumentPresRepository.searchByPatient(search, pageable)

    }

}