package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.FileObjectType
import vn.vietlife.core.constant.StorageType
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.exception.PatientNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.PatientRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.FileClient
import vn.vietlife.utils.string.StringFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
@Transactional
class PatientService(
    private val patientRepository: PatientRepository,
    private val modelMapper: ModelMapper,
    private val i18n: I18n,
    private val seqGenerateTableService: SeqGenerateTableService,
    private val adminClient: AdminClient,
    private val fileClient: FileClient,
    private val requestUtils: RequestUtils,
) {
    fun createPatient(dto: RegisterRequest): PatientEntity {
        val patientEntity = PatientEntity(dto).apply {
            code = generateCode()
            assignDivisionByDivisionId(this)
        }
        patientRepository.save(patientEntity)
        //Upload avatar
        if (dto.primary.avatar != null) {
            fileClient.uploadAndSave(
                objectId = patientEntity.id!!,
                objectType = FileObjectType.AVATAR,
                file = dto.primary.avatar!!,
                channel = patientEntity.code!!,
                storageType = StorageType.LOCAL
            )
        }
        return patientEntity
    }

    fun updatePatient(id: Long, dto: RegisterRequest): PatientEntity {
        val oldPatient = findById(id)
        val patientEntity = PatientEntity(dto).apply {
            this.id = id
            this.code = oldPatient.code
            assignDivisionByDivisionId(this)
        }
        return patientRepository.save(patientEntity)
    }

    fun createPatient(entity: PatientEntity): PatientEntity {

        return patientRepository.save(entity.apply {
            if (entity.addressId != null) {
                val division = adminClient.getAdministrativeDivisionsById(entity.addressId!!).data
                val divisionArr = division!!.path!!.split("/")
                fullAddress = listOf(entity.address, division.fullName).joinToString(", ")
            }
            code = generateCode()
            id = null
            yearOfBirth = entity.dateOfBirth?.year
        })
    }

    fun findById(id: Long): PatientEntity {
        return patientRepository.findById(id)
            .orElseThrow {
                PatientNotFoundException(
                    "notFound",
                    i18n.getMessage("patient.notFound")
                )
            }
    }


    fun generateCode(): String {
        val year = LocalDate.now().format(DateTimeFormatter.ofPattern("yy"))
        val siteCode = "AA"
        val seq = seqGenerateTableService.getByTablePatient()
        val current = seq.currentSeq.toString().padStart(7, '0')
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        return "$year.$siteCode.$current"
    }

    fun search(search: PatientSearchRequestDTO, pageable: Pageable): Page<PatientEntity> {
        return patientRepository.search(search, pageable)
    }

    fun searchNameOrPid(keyword: String, pageable: Pageable) =
        patientRepository.search(StringFormat.addWildcards(keyword), pageable)

    fun assignDivisionByDivisionId(patientEntity: PatientEntity): PatientEntity {
        return patientEntity.apply {
            if (patientEntity.addressId != null) {
                val division = adminClient.getAdministrativeDivisionsById(patientEntity.addressId!!).data
                val divisionArr = division!!.path!!.split("/").map { it.toLong() }
                provinceId = divisionArr.getOrNull(0)
                districtId = divisionArr.getOrNull(1)
                wardId = divisionArr.getOrNull(2)
                fullAddress = listOf(patientEntity.address, division.fullName).joinToString(", ")
            }
        }
    }

}