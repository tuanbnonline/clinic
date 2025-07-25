package vn.vietlife.outpatientservice.business.cls

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeader
import vn.vietlife.outpatientservice.business.register.exception.ServiceResultHeaderNotFoundException


@Service
class ClsServiceResultHeaderService(
    private val clsServiceResultHeaderRepository: ClsServiceResultHeaderRepository
) {
    fun findByRegisterOrderNumber(registerOrderNumber: String): ClsServiceResultHeader {
        return clsServiceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
            ServiceResultHeaderNotFoundException(
                "serviceResultHeader.notFound",
                "serviceResultHeader by registerOrderNumber not found",
            )
        }
    }
    fun saveAll(entities: List<ClsServiceResultHeader>): List<ClsServiceResultHeader> {
        return clsServiceResultHeaderRepository.saveAll(entities)
    }
}
