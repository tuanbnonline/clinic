package vn.vietlife.outpatientservice.business.lis.specimen

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTest
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTestStatus


@Service
class LabSpecimenTestService(
    private val labSpecimenTestRepository: LabSpecimenTestRepository
) {
    fun saveAll(entities: List<SpecimenTest>): List<SpecimenTest> {
        return labSpecimenTestRepository.saveAll(entities)
    }

    fun findAllBySid(sid: String): List<SpecimenTest> {
        return labSpecimenTestRepository.findAllBySid(sid)
    }

    fun findSpecimenTestStatus(): Map<String, String> {
        return SpecimenTestStatus.entries.associate { it.name to it.value }
    }
}
