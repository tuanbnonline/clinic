package vn.vietlife.adminservice.business.category.service

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.Insurance
import vn.vietlife.adminservice.business.category.repository.InsuranceRepository

@Service
class InsuranceService(
    private val insuranceRepository: InsuranceRepository
) {

    fun getAll(): List<Insurance> {
        return insuranceRepository.findAll()
    }
}