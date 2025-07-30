package vn.vietlife.outpatientservice.business.cls

import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.cls.lis_test_result.OtherTestResultSearch
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import vn.vietlife.utils.exception.NotFoundException


@Service
class ServiceResultHeaderService(
    private val serviceResultHeaderRepository: ServiceResultHeaderRepository
) {
    fun findByRegisterOrderNumber(registerOrderNumber: String): ServiceResultHeader {
        return serviceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
            NotFoundException(
                "serviceResultHeader.notFound",
                "serviceResultHeader by registerOrderNumber not found",
            )
        }
    }

    fun saveAll(entities: List<ServiceResultHeader>): List<ServiceResultHeader> {
        return serviceResultHeaderRepository.saveAll(entities)
    }

    fun searchOtherTestResult(searchModel: OtherTestResultSearch, pageable: Pageable) =
        serviceResultHeaderRepository.searchOtherTestResult(searchModel, pageable)
}
