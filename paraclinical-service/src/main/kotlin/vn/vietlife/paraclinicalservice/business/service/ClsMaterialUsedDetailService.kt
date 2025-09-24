package vn.vietlife.paraclinicalservice.business.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsedDetail
import vn.vietlife.paraclinicalservice.business.repository.ClsMaterialsUsedDetailRepository

@Service
@Transactional
class ClsMaterialUsedDetailService(
    private val clsMaterialsUsedDetailRepository: ClsMaterialsUsedDetailRepository,
) {

    fun saveAllClsMaterialUsedDetail(items: List<ClsMaterialsUsedDetail>): MutableList<ClsMaterialsUsedDetail> {
        return clsMaterialsUsedDetailRepository.saveAll(items)
    }
}