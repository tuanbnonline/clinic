package vn.vietlife.registerservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.registerservice.business.register.dto.RegisterDTO
import vn.vietlife.registerservice.business.register.dto.RegisterResponse
import vn.vietlife.registerservice.business.register.dto.RegisterSearchModel
import vn.vietlife.registerservice.business.register.entity.Register
import vn.vietlife.registerservice.business.register.exception.RegisterNotFoundException
import vn.vietlife.registerservice.business.register.repository.RegisterRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter


@Service
@Transactional
class RegisterService(
    private val registerRepository: RegisterRepository,
    private val patientService: PatientService,
    private val patientRelativesService: PatientRelativesService,
    private val modelMapper: ModelMapper,
    private val seqGenerateTableService: SeqGenerateTableService
) {

    fun register(dto: RegisterDTO): Register {
        //save patient info

        val patient = patientService.createPatient(dto)
        //save patient relatives info
        patientRelativesService.createPatientRelatives(dto, patient.id!!)
        //save register info
        val register = modelMapper.map(dto.moreInfo, Register::class.java)
        registerRepository.save(register.apply {
            this.patientId = patient.id
            this.code = generateCode()
        })
        //save register services info
        return registerRepository.save(register)
    }

    fun findById(id: Long): Register {
        return registerRepository.findById(id)
            .orElseThrow { RegisterNotFoundException("notFound", "RegisterNotFoundException") }
    }


    fun create(dto: RegisterDTO): Register {
        val register = modelMapper.map(dto, Register::class.java)
        register.apply {
            code = generateCode()
            registerDate = LocalDate.now()
        }
        return registerRepository.save(register)
    }

    fun update(id: Long, dto: RegisterDTO): Register {
        findById(id)
        val register = modelMapper.map(dto, Register::class.java)
        register.apply {
            this.id = id
        }
        return registerRepository.save(register)
    }

    fun searchAll(searchModel: RegisterSearchModel, pageable: Pageable): Page<RegisterResponse> {
        return registerRepository.search(searchModel, pageable)
    }


    private fun generateCode(): String {
        val now = LocalDate.now()
        val siteCode = "AA"
        val fixCode = "TN"
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq = seqGenerateTableService.getByTableRegister()
        val current = seq.currentSeq.toString().padStart(4, '0')
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        return "$fixCode.$siteCode.$dateCode.$current"
    }
}