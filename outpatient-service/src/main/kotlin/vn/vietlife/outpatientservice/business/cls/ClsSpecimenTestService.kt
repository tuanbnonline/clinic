package vn.vietlife.outpatientservice.business.cls

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.cls.entity.SpecimenTest


@Service
class ClsSpecimenTestService(
    private val clsSpecimenTestRepository: ClsSpecimenTestRepository
) {
    fun saveAll(entities: List<SpecimenTest>): List<SpecimenTest> {
        return clsSpecimenTestRepository.saveAll(entities)
    }
}
