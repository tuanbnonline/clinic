package vn.vietlife.outpatientservice.business.lis.specimen

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTest


@Service
class LisSpecimenTestService(
    private val labSpecimenTestRepository: LabSpecimenTestRepository
) {
    fun saveAll(entities: List<SpecimenTest>): List<SpecimenTest> {
        return labSpecimenTestRepository.saveAll(entities)
    }
}
