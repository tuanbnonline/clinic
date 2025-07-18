package vn.vietlife.outpatientservice.business.register.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.entity.cls.ClsServiceResultHeader
import vn.vietlife.outpatientservice.business.register.repository.ClsServiceResultHeaderRepository


@Service
class ClsServiceResultHeaderService(
    private val clsServiceResultHeaderRepository: ClsServiceResultHeaderRepository
) {
    fun saveAll(entities: List<ClsServiceResultHeader>): List<ClsServiceResultHeader> {
        return clsServiceResultHeaderRepository.saveAll(entities)
    }
}
