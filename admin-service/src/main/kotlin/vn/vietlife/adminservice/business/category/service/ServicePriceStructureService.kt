package vn.vietlife.adminservice.business.category.service

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceStructureRequest
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceStructureResponse
import vn.vietlife.adminservice.business.category.entity.ServicePriceStructure
import vn.vietlife.adminservice.business.category.repository.ServicePriceStructureRepository
import java.util.*

@Service
class ServicePriceStructureService(
    private val servicePriceStructureRepository: ServicePriceStructureRepository,
) {

    fun saveServicePriceStructure(servicePriceStructures: List<ServicePriceStructure>): List<ServicePriceStructure> {
        return servicePriceStructureRepository.saveAll(servicePriceStructures)
    }

    fun saveServicePriceStructures(servicePriceStructureRequest: ServicePriceStructureRequest): List<ServicePriceStructure> {
        servicePriceStructureRequest.items.map {
            ServicePriceStructure(
                id = it.id,
                servicePriceDetail = it.servicePriceDetail,
                price = it.price,
                basePrice = it.basePrice,
                suppliesPrice = it.suppliesPrice,
                businessPrice = it.businessPrice,
                adminPrice = it.adminPrice,
                otherPrice = it.otherPrice,
            )
        }.run {
            return saveServicePriceStructure(this)
        }
    }

    fun getServicePriceStructure(cspId: UUID): List<ServicePriceStructureResponse> {
        //Nếu chưa có thì lấy ở temp
        //Nếu đã có rồi thì lấy ở history
        return servicePriceStructureRepository.getServicePriceStructureByCspHistory(cspId)
    }

}