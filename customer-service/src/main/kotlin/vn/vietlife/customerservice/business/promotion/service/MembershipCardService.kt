package vn.vietlife.customerservice.business.promotion.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardRequestDTO
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardServiceRequestDTO
import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardDTO
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardDTO
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardServicesDTO
import vn.vietlife.customerservice.business.promotion.entity.MembershipCard
import vn.vietlife.customerservice.business.promotion.exception.MembershipCardNotFoundException
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardRepository
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardServicesRepository

@Service
@Transactional
class MembershipCardService(
    private val repository: MembershipCardRepository,
    private val membershipCardServicesService: MembershipCardServicesService,
    private val modelMapper: ModelMapper,
    private val membershipCardServicesRepository: MembershipCardServicesRepository
) {

    fun create(request: MembershipCardRequestDTO): MembershipCard {
        val entity = modelMapper.map(request, MembershipCard::class.java)
        repository.save(entity)
        saveMembershipCardServices(entity.id!!, request.services)
        return entity
    }

    fun getByIdDetail(id: Long): MembershipCardDTO {
        val rs = modelMapper.map(getById(id), MembershipCardDTO::class.java)
        rs.services = getServicesByCardId(id)
        return rs
    }


    fun getById(id: Long): MembershipCard {
        return repository.findByIdAndIsActiveAndIsDeleted(id)
            .orElseThrow { throw MembershipCardNotFoundException("notFound", "Membership card not found") }
    }

    fun update(id: Long, request: MembershipCardRequestDTO): MembershipCard {
        getById(id)
        val entity = modelMapper.map(request, MembershipCard::class.java).apply { this.id = id }
        repository.save(entity)
        saveMembershipCardServices(entity.id!!, request.services)
        return entity
    }

    private fun saveMembershipCardServices(cardId: Long, services: List<MembershipCardServiceRequestDTO>) {
        membershipCardServicesService.deleteAllCardServicesByCardId(cardId)
        membershipCardServicesService.saveAllCardServicesWithMemcardId(cardId, services)
    }

    private fun getServicesByCardId(cardId: Long): List<MembershipCardServicesDTO> {
        return membershipCardServicesService.getAllDetailByCardId(cardId)
    }

    fun search(search: SearchMembershipCardDTO, pageable: Pageable): Page<MembershipCardDTO> {
        return repository.search(search, pageable)
    }

}