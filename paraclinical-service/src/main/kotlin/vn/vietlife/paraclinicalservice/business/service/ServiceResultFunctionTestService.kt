package vn.vietlife.paraclinicalservice.business.service

import org.apache.commons.lang3.StringUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.paraclinicalservice.business.dto.request.ServiceResultFunctionalTestRequest
import vn.vietlife.paraclinicalservice.business.dto.response.ServiceResultFunctionalTestResponse
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultFunctionTestRepository

@Service
class ServiceResultFunctionTestService(
    val serviceResultFunctionTestRepository: ServiceResultFunctionTestRepository
) {

    fun getAllCompleted(
        request: ServiceResultFunctionalTestRequest, pageable: Pageable
    ): Page<ServiceResultFunctionalTestResponse> {
        if (StringUtils.isBlank(request.registerCode)) {
            request.registerCode = null
        }
        if (StringUtils.isBlank(request.registerOrderNumber)) {
            request.registerOrderNumber = null
        }
        if (StringUtils.isBlank(request.patientName)) {
            request.patientName = null
        }
        return serviceResultFunctionTestRepository.findAllCompleted( request, pageable)
    }
}