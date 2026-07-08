package vn.vietlife.outpatientservice.business.register.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.outpatient.PatientResource
import vn.vietlife.outpatientservice.business.register.dto.request.*
import vn.vietlife.outpatientservice.business.register.dto.response.projection.PatientEntityProjection
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.exception.PatientNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.PatientRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.FileClient
import vn.vietlife.utils.feign.dto.request.pacs.Patient
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.string.StringFormat
import vn.vietlife.utils.string.toUuidOrNull
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
class PatientService(
    private val patientRepository: PatientRepository,
    private val modelMapper: ModelMapper,
    private val i18n: I18n,
    private val seqGenerateTableService: SeqGenerateTableService,
    private val adminClient: AdminClient,
    private val fileService: FileClient,
    private val jpaUtils: JpaUtils,
    private val requestUtils: RequestUtils,
) {
    fun createPatient(dto: RegisterRequest, patientResource: PatientResource): PatientEntity {
        val patientEntity = PatientEntity(dto).apply {
            code = generateCode()
            assignDivisionByDivisionId(this)
            resource = patientResource
            if (patientResource == PatientResource.CLINIC_SYSTEM) {
                dateOfFirst = LocalDateTime.now()
            }
        }
        patientRepository.save(patientEntity)
        //Upload avatar

        if (dto.administrativeInfo.avatar != null) {
            try {
                fileService.uploadLocalSingleFile(
                    objectId = patientEntity.id!!,
                    objectType = ObjectType.PATIENT,
                    file = dto.administrativeInfo.avatar!!,
                )
            } catch (_: Exception) {
            }
        }
        return patientEntity
    }

    fun createPatient(adminInfo: AdministrativeInformation?, additionalInfo: AdditionalInformation?): PatientEntity {
        val patientEntity = PatientEntity(adminInfo, additionalInfo).apply {
            code = generateCode()
            assignDivisionByDivisionId(this)
            resource = null
        }
        patientRepository.save(patientEntity)
        //Upload avatar
        if (adminInfo?.avatar != null) {
            fileService.uploadLocalSingleFile(
                objectId = patientEntity.id!!,
                objectType = ObjectType.PATIENT,
                file = adminInfo.avatar!!,
            )
        }
        return patientEntity
    }

    fun updatePatient(
        id: UUID,
        adminInfo: AdministrativeInformation?,
        additionalInfo: AdditionalInformation?,
    ): PatientEntity {
        val oldPatient = findById(id)
        val patientEntity = PatientEntity(adminInfo, additionalInfo).apply {
            this.id = id
            this.code = oldPatient.code
            assignDivisionByDivisionId(this)
        }
        if (adminInfo?.avatarAttachment == null) {
            try {
                fileService.deleteByObjectIdAndObjectType(patientEntity.id!!, ObjectType.PATIENT)
                if (adminInfo?.avatar != null) {
                    fileService.uploadLocalSingleFile(
                        objectId = patientEntity.id!!,
                        objectType = ObjectType.PATIENT,
                        file = adminInfo.avatar!!,
                    )
                }
            } catch (_: Exception) {
            }
        }
        return patientRepository.save(patientEntity)
    }

    fun updatePatient(id: UUID, dto: RegisterRequest, patientResource: PatientResource): PatientEntity {
        val oldPatient = findById(id)
        val patientEntity = PatientEntity(dto).apply {
            this.id = id
            this.code = oldPatient.code
            assignDivisionByDivisionId(this)
            if (oldPatient.dateOfFirst == null && patientResource == PatientResource.CLINIC_SYSTEM) {
                dateOfFirst = LocalDateTime.now()
            }
        }
        //TH dto.administrativeInfo.avatarAttachment != null thì không làm gì cả, vì đã có sẵn avatar rồi
        //TH dto.administrativeInfo.avatarAttachment == null thì nếu có avatar => xóa cũ đi tạo mơi, nếu không có avatar => xóa cũ đi
        if (dto.administrativeInfo.avatarAttachment == null) {
            try {
                fileService.deleteByObjectIdAndObjectType(patientEntity.id!!, ObjectType.PATIENT)
                if (dto.administrativeInfo.avatar != null) {
                    fileService.uploadLocalSingleFile(
                        objectId = patientEntity.id!!,
                        objectType = ObjectType.PATIENT,
                        file = dto.administrativeInfo.avatar!!,
                    )
                }
            } catch (_: Exception) {
            }
        }
        return patientRepository.save(patientEntity)
    }

    fun createPatient(entity: PatientEntity): PatientEntity {
        // Có id và bệnh nhân tồn tại -> cập nhật, giữ nguyên mã BN. Trước đây luôn gán
        // id = null nên gọi lại với id có sẵn tạo bản ghi TRÙNG (bug QC-CRUD #1).
        val existing = entity.id?.let { patientRepository.findById(it).orElse(null) }
        return patientRepository.save(entity.apply {
            if (entity.addressId != null) {
                val division = adminClient.getAdministrativeDivisionsById(entity.addressId!!).data
                val divisionArr = division!!.path!!.split("/")
                fullAddress = listOf(entity.address, division.fullName).joinToString(", ")
            }
            if (existing != null) {
                code = existing.code
            } else {
                code = generateCode()
                id = null
            }
            yearOfBirth = entity.dateOfBirth?.year
        })
    }

    fun findById(id: UUID): PatientEntity {
        return patientRepository.findById(id)
            .orElseThrow {
                PatientNotFoundException(
                    "notFound",
                    i18n.getMessage("patient.notFound")
                )
            }
    }

    fun findGeneralById(id: UUID): PatientEntityProjection {
        return patientRepository.findGeneralById(id) ?: throw PatientNotFoundException(
            "notFound", i18n.getMessage("patient.notFound")
        )

    }


    fun generateCode(): String {
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMM"))
//        val siteCode = requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it)?.code }
        val seq = seqGenerateTableService.getByTablePatient()
        val current = seq.currentSeq.toString().padStart(5, '0')
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        return "PT$date$current"
    }

    fun search(search: PatientSearchRequestDTO, pageable: Pageable): Page<PatientEntityProjection> {
        return patientRepository.search(search, pageable)
    }

    fun searchNameOrPid(keyword: String, pageable: Pageable) =
        patientRepository.search(StringFormat.addWildcards(keyword), pageable)

    fun assignDivisionByDivisionId(patientEntity: PatientEntity): PatientEntity {
        return patientEntity.apply {
            if (patientEntity.addressId != null) {
                val division = adminClient.getAdministrativeDivisionsById(patientEntity.addressId!!).data
                val divisionArr = division!!.path!!.split("/").map { it }
                provinceId = divisionArr.getOrNull(0)?.toUuidOrNull()
//                districtId = divisionArr.getOrNull(1)?.toUuidOrNull()
                wardId = divisionArr.getOrNull(1)?.toUuidOrNull()
                fullAddress = listOfNotNull(patientEntity.address, division.fullName).joinToString(", ")
            }
        }
    }

    fun isSamePatient(request: IsSamePatientRequest): Boolean {
        return patientRepository.isSamePatient(request)
    }

    fun findByIdentityCard(newId: String?, oldId: String?): PatientEntity? {
        return patientRepository.findByIdNumIn(listOfNotNull(newId, oldId)).firstOrNull()
    }

}