package vn.vietlife.outpatientservice.business.register.service

import jakarta.servlet.http.HttpServletResponse
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.constant.BATCH_SIZE
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.outpatientservice.business.register.dto.request.CustomerRequest
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerProjection
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerResponse
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerResponseDTO
import vn.vietlife.outpatientservice.business.register.dto.response.ExportCustomerResponseDTO
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.exception.PatientNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.PatientRepository
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.DateFormatUtil
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.FileUtils
import vn.vietlife.utils.HttpResponseUtil
import vn.vietlife.utils.feign.common.FileClient
import java.sql.ResultSet
import java.util.*

@Service
@Transactional
class CustomerService(
    private val patientRepository: PatientRepository,
    private val modelMapper: ModelMapper,
    private val i18n: I18n,
    private val fileClient: FileClient,
    private val patientService: PatientService,
    private val patientRelativesService: PatientRelativesService,
    private val jdbcStreamingService: JdbcStreamingService
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    fun createCustomer(request: CustomerRequest): PatientEntity {
        val patient = if (request.administrativeInfo?.id == null) {
            patientService.createPatient(request.administrativeInfo, request.additionalInfo)
        } else {
            patientService.updatePatient(
                request.administrativeInfo.id!!,
                request.administrativeInfo,
                request.additionalInfo
            )
        }
        patientRepository.save(patient)
        patientRelativesService.savePatientRelatives(request.relativeInfo, patient.id!!)
        return patient
    }

    fun findByIdDetail(id: UUID): PatientEntity {
        return patientRepository.findCustomerByIdDetail(id) ?: throw PatientNotFoundException(
            "notFound",
            i18n.getMessage("patient.notFound")
        )
    }

    fun getByIdDetail(id: UUID): CustomerResponse {
        val rs = CustomerResponse()
//        val register = findById(id)
        val patient = patientService.findById(id)
        //Khong co nguoi than vi load theo loai
        val avatar = try {
            fileClient.getByObjectIdAndObjectType(patient.id!!, ObjectType.PATIENT).run {
                if (this.status == HttpStatus.OK.value()) {
                    this.data?.firstOrNull()
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            null
        }
        modelMapper.map(patient, rs.administrativeInfo)

        modelMapper.map(patient, rs.additionalInfo)
        rs.administrativeInfo.avatarAttachment = avatar
        return rs
    }

    fun search(search: PatientSearchRequestDTO, pageable: Pageable): Page<CustomerProjection> {
        return patientRepository.searchCustomer(search, pageable)
    }

    fun searchCustom(search: PatientSearchRequestDTO, pageable: Pageable): Page<CustomerResponseDTO> {
        return patientRepository.searchCustomerCustom(search, pageable)
    }

    fun updateCustomer(id: UUID, request: CustomerRequest): PatientEntity? {
        findByIdDetail(id)
        return createCustomer(request)
    }


    fun findByIdGeneral(id: UUID): CustomerProjection {
        return patientRepository.findByIdGeneral(id)
    }

    fun delete(id: UUID): UUID {
        val patient = getById(id)
        patient.isDeleted = true
        patientRepository.save(patient)
        logger.info("Delete patient successful, id={}", id)
        return id
    }

    fun getById(id: UUID): PatientEntity {
        return patientRepository.findCustomerByIdDetail(id)
            ?: throw PatientNotFoundException(
                "notFound",
                i18n.getMessage("patient.notFound")
            )
    }

    fun exportJdbcStreaming(
        searchModel: PatientSearchRequestDTO,
        response: HttpServletResponse
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            searchCustom(searchModel, PageRequest.of(page, size))
        }

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/customer-template.xlsx")

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "customer-template.xlsx"
        )

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportCustomerResponseDTO>()

            val sql = patientRepository.buildExportSql(
                searchModel,
                params
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = sql,
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps ->
                        params.forEachIndexed { index, value ->
                            ps.setObject(index + 1, value)
                        }
                    },
                    mapper = { index, rs -> mapToExportCustomerResponseDTO(index, rs) }
                ) { dto ->
                    buffer.add(dto)

                    if (buffer.size >= batchSize) {
                        ctx.fillRows(buffer)
                        buffer.clear()
                    }
                }
                if (buffer.isNotEmpty()) {
                    ctx.fillRows(buffer)
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportCustomerResponseDTO(
        index: Int,
        rs: ResultSet
    ): ExportCustomerResponseDTO {

        val dateOfBirth = rs.getTimestamp("dateOfBirth")
        val createdAt = rs.getTimestamp("createdAt")
        val registerDate = rs.getTimestamp("registerDate")

        return ExportCustomerResponseDTO(

            index = index,
            site = rs.getString("site"),
            id = rs.getObject("id", UUID::class.java),
            code = rs.getString("code"),
            fullName = rs.getString("fullName"),
            dateOfBirthString = DateFormatUtil.formatDateTimeString(dateOfBirth, "dd/MM/yyyy"),
            createdAtString = DateFormatUtil.formatDateTimeString(createdAt, "dd/MM/yyyy"),
            registerDateString = DateFormatUtil.formatDateTimeString(registerDate, "dd/MM/yyyy"),
            genderName = rs.getString("genderName"),
            phoneNumber = rs.getString("phoneNumber"),
            address = rs.getString("address"),
            fullAddress = rs.getString("fullAddress"),
        )
    }

}