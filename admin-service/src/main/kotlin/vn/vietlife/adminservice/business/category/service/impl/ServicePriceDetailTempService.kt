package vn.vietlife.adminservice.business.category.service.impl

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestV2
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailTempFullDTO
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetailTemp
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailTempRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceHistoryRepository

@Service
@Transactional
class ServicePriceDetailTempService(
    private val tempRepository: ServicePriceDetailTempRepository,
    private val detailRepository: ServicePriceDetailRepository,
    private val historyRepository: ServicePriceHistoryRepository,
) {
    fun save(dto: ServicePriceDetailRequestDTO): MutableList<ServicePriceDetailTemp> {
        //Xoa het data ma co cspId = cai dang cap nhat
        tempRepository.deleteAllByCspId(dto.cspId!!)

        //Chi luu data vao bang tam
        val listDetail = dto.toServicePriceDetailTemp()
        return tempRepository.saveAll(listDetail)
    }

    fun saveV2(dto: ServicePriceDetailRequestV2): MutableList<ServicePriceDetailTemp> {
        //Xoa het data ma co cspId = cai dang cap nhat
        tempRepository.deleteAllByCspId(dto.cspId!!)

        //Chi luu data vao bang tam
        val listDetail = dto.mapServiceIdPrice?.map {
            ServicePriceDetailTemp(
                serviceId = it.key,
                price = it.value,
                typePriceId = it.key,
                cspId = dto.cspId!!,
                siteId = dto.siteId!!,
                version = (dto.version ?: 0) + 1
            )
        } ?: emptyList()
        return tempRepository.saveAll(listDetail)
    }

    fun transferToDetailAndHistory(cspId: Long) {
        val getAllDetail = tempRepository.findByCspId(cspId)
        //Xao bang detail
        detailRepository.deleteAllInBatch()
        //Save tu bang temp vao detail
        //Dong thoi save luon vao bang history
        getAllDetail.forEach {
            val detail = detailRepository.save(it.toServicePriceDetail().apply { this.id = null })
            val history = historyRepository.save(detail.toServicePriceHistory())
        }
        //Xoa bang data bang temp co cspId
        tempRepository.deleteAllByCspId(cspId)

    }

    fun searchFull(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable
    ): Page<ServicePriceDetailTempFullDTO> {
        return tempRepository.searchFull(request, pageable)
    }

    fun searchFullV2(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable
    ): Page<ServicePriceDetailTempFullDTO> {
        return tempRepository.searchFullV2(request, pageable)
    }
}
