package vn.vietlife.outpatientservice.business.lis

import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.OtherTestResultSearch
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultHeader
import vn.vietlife.utils.exception.NotFoundException


@Service
class LisServiceResultHeaderService(
    private val lisServiceResultHeaderRepository: LisServiceResultHeaderRepository
) {
    fun findByRegisterOrderNumber(registerOrderNumber: String): ServiceResultHeader {
        return lisServiceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
            NotFoundException(
                "serviceResultHeader.notFound",
                "serviceResultHeader by registerOrderNumber not found",
            )
        }
    }

    fun saveAll(entities: List<ServiceResultHeader>): List<ServiceResultHeader> {
        return lisServiceResultHeaderRepository.saveAll(entities)
    }

    fun searchOtherTestResult(searchModel: OtherTestResultSearch, pageable: Pageable) =
        lisServiceResultHeaderRepository.searchOtherTestResult(searchModel, pageable)
}
