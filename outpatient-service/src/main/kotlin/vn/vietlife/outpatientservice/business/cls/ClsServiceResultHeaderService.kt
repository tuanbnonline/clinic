package vn.vietlife.outpatientservice.business.cls

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeader


@Service
class ClsServiceResultHeaderService(
    private val clsServiceResultHeaderRepository: ClsServiceResultHeaderRepository
) {
    fun saveAll(entities: List<ClsServiceResultHeader>): List<ClsServiceResultHeader> {
        return clsServiceResultHeaderRepository.saveAll(entities)
    }
}
