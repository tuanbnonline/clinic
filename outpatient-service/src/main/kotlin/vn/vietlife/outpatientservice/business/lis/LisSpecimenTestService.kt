package vn.vietlife.outpatientservice.business.lis

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTest


@Service
class LisSpecimenTestService(
    private val lisSpecimenTestRepository: LisSpecimenTestRepository
) {
    fun saveAll(entities: List<SpecimenTest>): List<SpecimenTest> {
        return lisSpecimenTestRepository.saveAll(entities)
    }
}
