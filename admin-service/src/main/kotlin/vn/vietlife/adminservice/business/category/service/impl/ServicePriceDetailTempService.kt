package vn.vietlife.adminservice.business.category.service.impl

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestV2
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailTempFullDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailTempFullProjection
import vn.vietlife.adminservice.business.category.entity.ServicePrice
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetailTemp
import vn.vietlife.adminservice.business.category.exception.ServicePriceNotFoundException
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailTempRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceHistoryRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceRepository
import vn.vietlife.utils.RequestUtils

@Service
@Transactional
class ServicePriceDetailTempService(
    private val tempRepository: ServicePriceDetailTempRepository,
    private val detailRepository: ServicePriceDetailRepository,
    private val historyRepository: ServicePriceHistoryRepository,
    private val servicePriceRepository: ServicePriceRepository,
    private val requestUtils: RequestUtils,
) {
    fun save(dto: ServicePriceDetailRequestDTO): MutableList<ServicePriceDetailTemp> {
        //Xoa het data ma co cspId = cai dang cap nhat
        tempRepository.deleteAllByCspId(dto.cspId!!)

        //Chi luu data vao bang tam
        val listDetail = dto.toServicePriceDetailTemp()
        return tempRepository.saveAll(listDetail)
    }

    fun saveV2(dto: ServicePriceDetailRequestV2): List<ServicePriceDetailTemp>? {
        val csp = servicePriceRepository.findById(dto.cspId)
            .orElseThrow { ServicePriceNotFoundException("notFound", "Service price not found") }
//        //Xoa het data ma co cspId = cai dang cap nhat
//        tempRepository.deleteAllByCspId(dto.cspId)


        //Copy bang gia hien tai vao temp neu nhu chua ton tai cspId, de lay nhung gia tu cac bang gia truoc da dc phe duyet
        if (tempRepository.existsByCspId(csp.id!!)) {
            val priceDetails = detailRepository.findAllBySiteIdAndTypePriceId(
                siteId = csp.siteId!!,
                typePriceId = csp.priceType!!
            )
            tempRepository.saveAll(priceDetails.map {
                ServicePriceDetailTemp(
                    serviceId = it.serviceId,
                    price = it.price,
                    typePriceId = csp.priceType,
                    cspId = dto.cspId,
                    siteId = csp.siteId,
                    version = csp.version
                )
            })
        }


        //Chi luu data vao bang tam
        return dto.mapServiceIdPrice?.map {
            val detail = tempRepository.findByCspIdAndServiceId(
                dto.cspId, it.key
            )?.apply {
                price = it.value
                version = csp.version
            } ?: ServicePriceDetailTemp(
                serviceId = it.key,
                price = it.value,
                typePriceId = csp.priceType,
                cspId = dto.cspId,
                siteId = csp.siteId,
                version = csp.version
            )
            tempRepository.save(detail)
        }
    }

    fun transferToDetailAndHistory(csp: ServicePrice) {
        //B1: Chuyen data tu temp co cspId sang detail
        //B2: Save tu detail vao history
        val getAllDetail = tempRepository.findByCspId(csp.id!!)
        //Xóa trong bảng detail với priceType và siteId
        detailRepository.deleteAllBySiteIdAndTypePriceId(csp.siteId!!, csp.priceType!!)

        //Save tu bang temp vao detail
        //Dong thoi save luon vao bang history
        getAllDetail.forEach {
            val detail = detailRepository.save(it.toServicePriceDetail().apply {
                this.id = null
                version = csp.version
            })
            val history = historyRepository.save(detail.toServicePriceHistory())
        }
        //Xoa bang data bang temp co cspId
        tempRepository.deleteAllByCspId(csp.id!!)
    }

    fun searchFull(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<ServicePriceDetailTempFullDTO> {
        return tempRepository.searchFull(request, pageable)
    }

    fun searchFullV2(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<ServicePriceDetailTempFullProjection> {
        return tempRepository.searchFullV2(request, pageable)
    }
}
