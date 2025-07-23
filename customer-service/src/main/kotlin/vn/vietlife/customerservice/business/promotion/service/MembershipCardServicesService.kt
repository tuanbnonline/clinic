package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.projection.MembershipCardServicesProjection
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardServiceRequestDTO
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
        id: Long,
        entities: List<MembershipCardServiceRequestDTO>,
    ): List<MembershipCardServices> {
        return entities.map {
            MembershipCardServices(
                membershipId = id,
                serviceId = it.serviceId,
            )
        }.run {
            saveAllCardServices(this)
        }
    }

    fun deleteAllCardServicesByCardId(id: Long) {
        return repository.deleteAllByMembershipId(id)
    }


    fun getAllDetailByMembershipCardId(id: Long): List<MembershipCardServicesProjection> {
        return repository.findAllByMembershipCardIdDetail(id)
    }
}