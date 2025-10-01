package vn.vietlife.outpatientservice.business.lis.specimen

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTest
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTestStatus
import java.util.UUID


@Service
class SpecimenTestService(
    private val specimenTestRepository: SpecimenTestRepository
) {
    fun saveAll(entities: List<SpecimenTest>): List<SpecimenTest> {
        return specimenTestRepository.saveAll(entities)
    }

    fun findAllBySid(sid: String): List<SpecimenTest> {
        return specimenTestRepository.findAllBySid(sid)
    }

    fun findAllBySidAndServiceId(sid: String, serviceId: UUID): List<SpecimenTest> {
        return specimenTestRepository.findAllBySidAndServiceId(sid, serviceId)
    }

    fun findSpecimenTestStatus(): Map<String, String> {
        return SpecimenTestStatus.entries.associate { it.name to it.value }
    }
}
