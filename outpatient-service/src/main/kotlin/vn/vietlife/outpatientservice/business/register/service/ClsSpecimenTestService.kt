package vn.vietlife.outpatientservice.business.register.service

import org.springframework.format.datetime.DateFormatter
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.entity.cls.ClsSpecimen
import vn.vietlife.outpatientservice.business.register.entity.cls.ClsSpecimenTest
import vn.vietlife.outpatientservice.business.register.repository.ClsSpecimenRepository
import vn.vietlife.outpatientservice.business.register.repository.ClsSpecimenTestRepository
import java.text.DateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter


@Service
class ClsSpecimenTestService(
    private val clsSpecimenTestRepository: ClsSpecimenTestRepository
) {
    fun saveAll(entities: List<ClsSpecimenTest>): List<ClsSpecimenTest> {
        return clsSpecimenTestRepository.saveAll(entities)
    }
}
