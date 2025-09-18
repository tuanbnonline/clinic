package vn.vietlife.paraclinicalservice.business.service

import org.springframework.stereotype.Service
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultFunctionTestRepository

@Service
class ServiceResultFunctionTestService(
    val serviceResultFunctionTestRepository: ServiceResultFunctionTestRepository
) {
}