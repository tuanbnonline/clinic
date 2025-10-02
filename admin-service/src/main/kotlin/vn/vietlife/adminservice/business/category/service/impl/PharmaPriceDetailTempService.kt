package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.PharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDetailTempFullDTO
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetailTemp
import vn.vietlife.adminservice.business.category.repository.PharmaPriceDetailRepository
import vn.vietlife.adminservice.business.category.repository.PharmaPriceDetailTempRepository
import vn.vietlife.adminservice.business.category.repository.PharmaPriceHistoryRepository
import java.util.*

@Service
@Transactional
class PharmaPriceDetailTempService(
    private val tempRepository: PharmaPriceDetailTempRepository,
    private val detailRepository: PharmaPriceDetailRepository,
    private val historyRepository: PharmaPriceHistoryRepository,
) {
    fun save(dto: PharmaPriceDetailRequestDTO): MutableList<PharmaPriceDetailTemp> {
        //Xoa het data ma co cspId = cai dang cap nhat
        tempRepository.deleteAllByCspId(dto.cspId!!)

        //Chi luu data vao bang tam
        val listDetail = dto.toPharmaPriceDetailTemp()
        return tempRepository.saveAll(listDetail)
    }

    fun transferToDetailAndHistory(cspId: UUID) {
        val getAllDetail = tempRepository.findByCspId(cspId)
        //Xao bang detail
        detailRepository.deleteAllInBatch()
        //Save tu bang temp vao detail
        getAllDetail.forEach {
            val detail = detailRepository.save(it.toPharmaPriceDetail().apply { this.id = null })
            val history = historyRepository.save(detail.toPharmaPriceHistory())
        }
        //Xoa bang data bang temp co cspId
        tempRepository.deleteAllByCspId(cspId)

    }

    fun searchFull(
        request: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable
    ): Page<PharmaPriceDetailTempFullDTO> {
        return tempRepository.searchFull(request, pageable)
    }
}
