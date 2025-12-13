package vn.vietlife.paraclinicalservice.business.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paraclinicalservice.business.dto.response.ClsMaterialsUsedItemsProjection
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsedDetail
import vn.vietlife.paraclinicalservice.business.repository.ClsMaterialsUsedDetailRepository
import java.util.*

@Service
@Transactional
class ClsMaterialUsedDetailService(
    private val clsMaterialsUsedDetailRepository: ClsMaterialsUsedDetailRepository,
) {

    fun saveAllClsMaterialUsedDetail(items: List<ClsMaterialsUsedDetail>): MutableList<ClsMaterialsUsedDetail> {
        return clsMaterialsUsedDetailRepository.saveAll(items)
    }

    fun deleteAllClsMaterialUsedDetail(materialUsedId: UUID) {
        return clsMaterialsUsedDetailRepository.deleteAllByClsMaterialId(materialUsedId)
    }

    fun getAllClsMaterialsUsedDetailByClsMaterialUsedId(clsMaterialUsedId: UUID): List<ClsMaterialsUsedItemsProjection> {
        return clsMaterialsUsedDetailRepository.getAllClsMaterialsUsedDetailByClsMaterialUsedId(clsMaterialUsedId)
    }
}