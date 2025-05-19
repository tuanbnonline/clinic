package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterDTO
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.exception.PatientNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.PatientRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
@Transactional
class PatientService(
    private val patientRepository: PatientRepository,
    private val modelMapper: ModelMapper,
    private val i18n: I18n,
    private val seqGenerateTableService: SeqGenerateTableService,
) {
    fun createPatient(dto: RegisterDTO): PatientEntity {
        val patientEntity = PatientEntity().apply {
            modelMapper.map(dto.primary, this)
            code = generateCode()
            id = null
            yearOfBirth = dto.primary?.dateOfBirth?.year
            fullAddress = dto.primary?.addressHC + dto.primary?.address
        }
        return patientRepository.save(patientEntity)
    }

    fun createPatient(entity: PatientEntity): PatientEntity {
        return patientRepository.save(entity.apply {
            code = generateCode()
            id = null
            yearOfBirth = entity.dateOfBirth?.year
            fullAddress = entity.address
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

    private fun generateCode(): String {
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

}