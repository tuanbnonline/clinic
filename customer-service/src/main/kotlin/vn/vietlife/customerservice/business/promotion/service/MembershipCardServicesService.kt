package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardServiceRequestDTO
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardServicesDTO
import vn.vietlife.customerservice.business.promotion.entity.MembershipCardServices
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardServicesRepository

@Service
class MembershipCardServicesService(
    private val repository: MembershipCardServicesRepository
) {
    fun saveCardService(entity: MembershipCardServices): MembershipCardServices {
        return repository.save(entity)
    }

    fun saveAllCardServices(entities: List<MembershipCardServices>): List<MembershipCardServices> {
        return repository.saveAll(entities)
    }

    fun saveAllCardServicesWithMemcardId(
        cardId: Long,
        entities: List<MembershipCardServiceRequestDTO>
    ): List<MembershipCardServices> {
        return entities.map {
            MembershipCardServices(
                memcardId = cardId,
                serviceId = it.serviceId,
            )
        }.run {
            saveAllCardServices(this)
        }
    }

    fun deleteAllCardServicesByCardId(cardId: Long) {
        return repository.deleteAllByMemcardId(cardId)
    }

    fun getAllDetailByCardId(cardId: Long): List<MembershipCardServicesDTO> {
        return repository.findAllByMemcardIdDetail(cardId)
    }
}