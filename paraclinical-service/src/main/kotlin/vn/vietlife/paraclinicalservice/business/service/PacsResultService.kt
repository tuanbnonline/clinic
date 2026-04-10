package vn.vietlife.paraclinicalservice.business.service

import org.springframework.stereotype.Service
import vn.vietlife.paraclinicalservice.business.entity.PacsResultEntity
import vn.vietlife.paraclinicalservice.business.repository.PacsResultRepository

@Service
class PacsResultService(
    val pacsResultRepository: PacsResultRepository,
) {

    fun findByPacsCode(pacsCode: String): PacsResultEntity? {
        return pacsResultRepository.findByPacsCode(pacsCode)
    }
}