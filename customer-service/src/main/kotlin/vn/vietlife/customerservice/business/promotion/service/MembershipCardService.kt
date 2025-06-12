package vn.vietlife.customerservice.business.promotion.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.*
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardProjection
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardResponse
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardServicesResponse
import vn.vietlife.customerservice.business.promotion.entity.MembershipCard
import vn.vietlife.customerservice.business.promotion.entity.MembershipCardStatus
import vn.vietlife.customerservice.business.promotion.exception.*
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardRepository

@Service
@Transactional
class MembershipCardService(
    private val repository: MembershipCardRepository,
    private val membershipCardServicesService: MembershipCardServicesService,
    private val membershipCardSerialService: MembershipCardSerialService,

    private val modelMapper: ModelMapper,
) {

    fun create(request: MembershipCardRequestDTO): MembershipCard {
        repository.findFirstByCodeAndIsActiveAndIsDeletedOrderByCreatedAtDesc(request.code).let {
            if (it != null) {
                throw VoucherDuplicatedException(
                    "existed",
                    "Membership card with code ${request.code} is already registered",
                )
            }
        }
        val entity = modelMapper.map(request, MembershipCard::class.java).apply {
            version = 0
            status = MembershipCardStatus.NEW
        }

        repository.save(entity)
        saveMembershipCardServices(entity.code!!, request.services)
        return entity
    }


    fun getById(id: Long): MembershipCard {
        return repository.findByIdAndIsActiveAndIsDeleted(id)
            .orElseThrow { throw MembershipCardNotFoundException("notFound", "Membership card not found") }
    }

    fun update(code: String, request: MembershipCardRequestDTO): List<MembershipCard> {
        if (isMembershipCardIssued(code)) {
            throw MembershipCardException("alreadyIssued", "Cannot update card already issued")
        }

        val cards = getAllByCode(code)
        val entities = cards.map { modelMapper.map(it, MembershipCard::class.java) }

        repository.saveAll(entities)
        saveMembershipCardServices(code, request.services)
        return entities
    }

    private fun saveMembershipCardServices(code: String, services: List<MembershipCardServiceRequestDTO>) {
        membershipCardServicesService.deleteAllCardServicesByCardCode(code)
        membershipCardServicesService.saveAllCardServicesWithMemcardCode(code, services)
    }


    fun search(search: SearchMembershipCardDTO, pageable: Pageable): Page<MembershipCardResponse> {
        return repository.search(search, pageable)
    }

    fun searchDetail(search: SearchMembershipCardDTO, pageable: Pageable): Page<MembershipCardProjection> {
        return repository.searchDetail(search, pageable)
    }

    fun deleteByCode(code: String): Boolean {
        getAllByCode(code).map {
            it.isDeleted = true
            repository.save(it)
            it
        }
        return true
    }

    fun getByCode(code: String): MembershipCard {
        return repository.findFirstByCodeAndIsActiveAndIsDeletedOrderByCreatedAtDesc(code).let {
            if (it == null) {
                throw VoucherNotFoundException(
                    "not found",
                    "Membership card with code $code not found",
                )
            }
            it
        }
    }


    fun getByCodeDetail(code: String): MembershipCardResponse {
        val rs = modelMapper.map(getByCode(code), MembershipCardResponse::class.java)
        rs.services = membershipCardServicesService.getAllDetailByMembershipCardCode(code)
            .map { element ->
                MembershipCardServicesResponse(
                    id = element.getId(),
                    memcardCode = element.getMemcardCode(),
                    serviceId = element.getServiceId(),
                    serviceCode = element.getServiceCode(),
                    serviceName = element.getServiceName(),
                    serviceGroupName = element.getServiceGroupName(),
                )
            }
        return rs
    }

    fun getAllByCode(code: String): List<MembershipCard> {
        return repository.findAllByCodeAndIsActiveAndIsDeleted(code)
    }

    fun issueCard(request: MembershipCardSerialRequest): MembershipCard? {
        //Lay voucher co cung code va version 0
        val card = repository.findFirstByCodeAndIsActiveAndIsDeletedOrderByCreatedAtDesc(request.memcardCode)
            ?: throw VoucherNotFoundException("notFound", "Voucher with code ${request.memcardCode} not found")
        if (card.status == MembershipCardStatus.CANCELED) {
            throw VoucherCannotIssueException("cannotIssue", "Voucher with code ${request.memcardCode} cannot issued")
        }
        card.status = MembershipCardStatus.USED
        repository.save(card)

        val newVersionCard = card.clone().apply {
            version = version!! + 1
            id = null
            issuedDate = request.issuedDate
            docNum = request.docNum
            card.status = MembershipCardStatus.USED
            repository.save(this)
        }
        newVersionCard.memcardSerial = membershipCardSerialService.createByCard(request, newVersionCard)

        return newVersionCard
    }

    fun cancelCard(request: CancelMembershipCardRequest): Boolean {
        getAllByCode(request.memcardCode).map {
            it.status = MembershipCardStatus.CANCELED
            repository.save(it)
        }
        return true
    }

    fun isMembershipCardIssued(code: String): Boolean {
        return membershipCardSerialService.existsByMembershipCardCode(code)
    }
}