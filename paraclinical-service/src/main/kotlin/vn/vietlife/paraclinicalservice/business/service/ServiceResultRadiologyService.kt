package vn.vietlife.paraclinicalservice.business.service

import org.apache.commons.lang3.StringUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.paraclinicalservice.business.dto.request.ServiceResultRadiologyRequest
import vn.vietlife.paraclinicalservice.business.dto.response.ServiceResultRadiologyResponse
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultRadiologyRepository

@Service
class ServiceResultRadiologyService(
    private val serviceResultRadiologyRepo: ServiceResultRadiologyRepository
) {

    fun getAllCompleted(
        request: ServiceResultRadiologyRequest, pageable: Pageable
    ): Page<ServiceResultRadiologyResponse> {
        if (StringUtils.isBlank(request.registerCode)) {
            request.registerCode = null
        }
        if (StringUtils.isBlank(request.registerOrderNumber)) {
            request.registerOrderNumber = null
        }
        if (StringUtils.isBlank(request.patientName)) {
            request.patientName = null
        }
        return serviceResultRadiologyRepo.findAllCompleted( request, pageable)
    }
}