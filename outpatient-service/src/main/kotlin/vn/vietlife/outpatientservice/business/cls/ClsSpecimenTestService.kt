package vn.vietlife.outpatientservice.business.cls

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.cls.entity.ClsSpecimenTest


@Service
class ClsSpecimenTestService(
    private val clsSpecimenTestRepository: ClsSpecimenTestRepository
) {
    fun saveAll(entities: List<ClsSpecimenTest>): List<ClsSpecimenTest> {
        return clsSpecimenTestRepository.saveAll(entities)
    }
}
