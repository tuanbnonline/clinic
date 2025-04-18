package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.transaction.Transactional
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetailTemp
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailRepository

@Service
@Transactional
class ServicePriceDetailService(
    private val repository: ServicePriceDetailRepository,
    private val objectMapper: ObjectMapper,
    private val servicePriceHistoryService: ServicePriceHistoryService,
    private val servicePriceDetailTempService: ServicePriceDetailTempService
) {

    //Search o bang tam
    fun search(
        dto: SearchServicePriceDetailRequestDTO,
        pageable: Pageable = Pageable.unpaged()
    ): Map<Long?, Map<Long?, List<Double?>>> {
        //Lay gia hien tai o bang detail, lay gia moi o bang detail temp
        val rs = servicePriceDetailTempService.searchFull(dto, pageable).content
        return rs.groupBy { it.serviceId }
            .mapValues { (_, list) ->
                list.associate { it.typePriceId to listOf(it.price ?: 0.0, it.newPrice ?: 0.0) }
            }
    }

    //Truong hop xem lai bang gia da phe duyet
    //Tra ve matrix[serviceId][priceTypeId] = price
    //Lay tu bang servicePriceHistory
    fun viewHistory(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable
    ): Map<Long?, Map<Long?, List<Double>?>> {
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


}
