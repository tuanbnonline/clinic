package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.transaction.Transactional
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceMatrixPriceDTO
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceHistoryRepository

@Service
@Transactional
class ServicePriceDetailService(
    private val repository: ServicePriceDetailRepository,
    private val objectMapper: ObjectMapper,
    private val servicePriceHistoryRepository: ServicePriceHistoryRepository
) {
    fun search(
        dto: SearchServicePriceDetailRequestDTO,
        pageable: Pageable
    ): ServicePriceMatrixPriceDTO {
        val version = getCurrentVersion(dto.cspId)
        val page = Pageable.unpaged()
        val rs = repository.searchFull(dto, page).content
        return ServicePriceMatrixPriceDTO(
            version = version,
            priceMatrix = rs.groupBy { it.serviceId }
                .mapValues { (_, list) ->
                    list.associate { it.typePriceId to it.price }
                }
        )
    }
//    fun searchDetail(dto: SearchServicePriceDetailRequestDTO,pageable: Pageable): Page<ServicePriceDetailFullDTO> {
//        return repository.searchDetail(dto, pageable)
//    }

    fun save(dto: ServicePriceDetailRequestDTO): MutableList<ServicePriceDetail> {
        if (getCurrentVersion(dto.cspId!!) != dto.version) {
            throw RuntimeException("Khoong cung version")
        }
        //Luu lich su
        saveToHistory()
        //Xoa toan bo bang detail hien tai
        //TODO: gui xuong cai gi update cai y, roi update toan bo version cua bang
        repository.deleteAll()

        val listDetail = dto.toServicePriceDetail()

        return repository.saveAll(listDetail)
    }

    private fun saveToHistory() {
        return repository.saveHistoryServicePriceDetail()
    }

    private fun getCurrentVersion(cspId: Long): Long {
        return repository.findFirstByCspId(cspId)?.version ?: 0
    }
}
