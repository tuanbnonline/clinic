package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestV2
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailTempFullProjection
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetailTemp
import vn.vietlife.adminservice.business.category.exception.ServicePriceNotFoundException
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceRepository
import vn.vietlife.utils.RequestUtils
import java.math.BigDecimal
import java.util.*

@Service
@Transactional
class ServicePriceDetailService(
    private val repository: ServicePriceDetailRepository,
    private val servicePriceRepository: ServicePriceRepository,
    private val objectMapper: ObjectMapper,
    private val servicePriceHistoryService: ServicePriceHistoryService,
    private val servicePriceDetailTempService: ServicePriceDetailTempService,
    private val requestUtils: RequestUtils,
) {

    //Search o bang tam
    fun search(
        dto: SearchServicePriceDetailRequestDTO,
        pageable: Pageable = Pageable.unpaged(),
    ): Map<UUID?, Map<UUID?, List<BigDecimal?>>> {
        //Lay gia hien tai o bang detail, lay gia moi o bang detail temp
        val rs = servicePriceDetailTempService.searchFull(dto, pageable).content
        return rs.groupBy { it.serviceId }
            .mapValues { (_, list) ->
                list.associate { it.typePriceId to listOf(it.price ?: BigDecimal.ZERO, it.newPrice ?: BigDecimal.ZERO) }
            }
    }

    //Truong hop xem lai bang gia da phe duyet
    //Tra ve matrix[serviceId][priceTypeId] = price
    //Lay tu bang servicePriceHistory
    fun viewHistory(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Map<UUID?, Map<UUID?, List<Double>?>> {
        val rs = servicePriceHistoryService.searchFull(request, pageable).content
        return rs.groupBy { it.serviceId }
            .mapValues { (_, list) ->
                list.associate { it.typePriceId to listOf(it.price ?: 0.0) }
            }
    }

    //Chi luu vao bang tam
    fun save(dto: ServicePriceDetailRequestDTO): MutableList<ServicePriceDetailTemp> {
        return servicePriceDetailTempService.save(dto)
    }

    //Chi luu vao bang tam
    fun saveV2(dto: ServicePriceDetailRequestV2): List<ServicePriceDetailTemp>? {
        return servicePriceDetailTempService.saveV2(dto)
    }

    //Th chua ap dung
    fun searchV2(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<ServicePriceDetailTempFullProjection> {

        //Lọc dịch vụ theo groupServiceId
        //Tìm giá hiện tại, trong bảng detail
        //Tìm giá mới trong bang temp_detail
        return servicePriceDetailTempService.searchFullV2(request, pageable)
    }

    fun searchHistoryV2(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<*> {
        val csp = servicePriceRepository.findById(request.cspId)
            .orElseThrow { ServicePriceNotFoundException("notFound", "Service price not found") }
        return if (csp.isActive || csp.version != null) {
            //TH đã áp dụng và đang áp dụng
            servicePriceHistoryService.searchFullV2(request, pageable)
        } else {
            //TH chưa áp dụng
            searchV2(request, pageable)
        }
    }

    fun getPriceByServiceIdAndPriceTypeId(serviceId: UUID, priceTypeId: UUID): ServicePriceDetail? {
        return repository.findFirstByServiceIdAndTypePriceIdAndSiteId(
            serviceId,
            priceTypeId,
            requestUtils.getSiteId()!!
        )
    }

    fun getServicePriceDetail(registerServiceId: UUID, serviceId: UUID): ServicePriceDetail? {
        return repository.findByRegisterServiceIdAndServiceId(
            registerServiceId,
            serviceId,
            requestUtils.getSiteId()!!
        )
    }

    fun getByService(serviceId: UUID) = repository.findByServiceId(requestUtils.getSiteId()!!, serviceId)
}
