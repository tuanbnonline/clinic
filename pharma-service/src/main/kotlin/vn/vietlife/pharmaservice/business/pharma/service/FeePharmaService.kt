package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharma
import vn.vietlife.pharmaservice.business.pharma.repository.FeePharmaRepository

@Service
class FeePharmaService(
    private val feePharmaRepository: FeePharmaRepository,
) {
    fun saveFeePharma(feePharma: FeePharma): FeePharma {
        return feePharmaRepository.save(feePharma)
    }
}