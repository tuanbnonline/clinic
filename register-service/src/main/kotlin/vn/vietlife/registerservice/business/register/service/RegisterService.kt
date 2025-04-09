package vn.vietlife.registerservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.registerservice.business.register.dto.RegisterDTO
import vn.vietlife.registerservice.business.register.dto.RegisterSearchModel
import vn.vietlife.registerservice.business.register.entity.Register
import vn.vietlife.registerservice.business.register.exception.RegisterNotFoundException
import vn.vietlife.registerservice.business.register.repository.RegisterRepository
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


@Service
@Transactional
class RegisterService(
    private val registerRepository: RegisterRepository,
    private val patientService: PatientService,
    private val patientRelativesService: PatientRelativesService,
    private val modelMapper: ModelMapper,
) {

    fun register(dto: RegisterDTO, avatar: MultipartFile?): String {
        //save patient info


        //save patient relatives info

        //save register info

        //save register services info
        return "OK"
    }

    fun findById(id: Long): Register {
        return registerRepository.findById(id)
            .orElseThrow { RegisterNotFoundException("notFound", "RegisterNotFoundException") }
    }


    fun create(dto: RegisterDTO): Register {
        val register = modelMapper.map(dto, Register::class.java)
        register.apply {
            code = generateCode()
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

    fun searchAll(searchModel: RegisterSearchModel, pageable: Pageable): Page<Register> {
        return registerRepository.search(searchModel, pageable)
    }


    //TODO: Find site code
    private fun generateCode(): String {
        val now = LocalDateTime.now()
        val siteCode = "AA"
        val fixCode = "TN"
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val numberCode = ""
        return "$siteCode.$fixCode.$dateCode.$numberCode"
    }
}