package vn.vietlife.outpatientservice.business.cls.gyn

import org.modelmapper.ModelMapper
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.outpatientservice.business.cls.dto.TestResultDetailResponse
import vn.vietlife.outpatientservice.business.cls.dto.TestResultRequest
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceTestGyn
import vn.vietlife.outpatientservice.business.register.exception.ServiceResultHeaderNotFoundException

@Service
class ClsServiceTestGynService(
    val clsServiceTestGynRepository: ClsServiceTestGynRepository,
    val modelMapper: ModelMapper
) {
    @Transactional
    fun saveTestResult(
        testType: String,
        registerOrderNumber: String,
        param: TestResultRequest
    ): TestResultDetailResponse? {
//        val serviceResultHeader =
//            clsServiceTestGynRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
//                ServiceResultHeaderNotFoundException(
//                    "serviceResultHeader.notFound",
//                    "serviceResultHeader by registerOrderNumber not found",
//                )
//            }
//        modelMapper.map(param, serviceResultHeader)
//        serviceResultHeader.status = ClsServiceResultHeaderStatus.DRAFT
//        return findTestResultDetailByRegisterOrderNumber(testType, registerOrderNumber)
        return null
    }
}