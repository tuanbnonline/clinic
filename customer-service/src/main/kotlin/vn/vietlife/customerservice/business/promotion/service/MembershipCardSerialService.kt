package vn.vietlife.customerservice.business.promotion.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.projection.MembershipSerialProjection
import vn.vietlife.customerservice.business.promotion.dto.request.AssignCustomerSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchCardSerialRequest
import vn.vietlife.customerservice.business.promotion.entity.MembershipCard
import vn.vietlife.customerservice.business.promotion.entity.MembershipSerial
import vn.vietlife.customerservice.business.promotion.entity.MembershipStatus
import vn.vietlife.customerservice.business.promotion.exception.MembershipCardNotFoundException
import vn.vietlife.customerservice.business.promotion.exception.MembershipSerialNotFoundException
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardRepository
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardSerialRepository
import java.util.*

@Service
@Transactional
class MembershipCardSerialService(
    private val repository: MembershipCardSerialRepository,
    private val membershipCardRepository: MembershipCardRepository,
    private val modelMapper: ModelMapper,
) {

    fun save(entity: MembershipSerial): MembershipSerial {
        return repository.save(entity)
    }

    fun saveWithCardId(entity: MembershipSerial, cardId: Long): MembershipSerial {
        return repository.save(entity.apply { this.cardTypeId = cardId })
    }

    fun createByCard(request: MembershipCardSerialRequest, card: MembershipCard): List<MembershipSerial> {
        val rs = mutableListOf<MembershipSerial>()
        repeat(request.quantity) {
            rs.add(
                save(
                    MembershipSerial(
                        cardTypeId = card.id,
                        serial = generateSerial(card, it),
                        version = card.version!!.toLong(),
                        status = MembershipStatus.NEW,
                        issueDate = request.issuedDate?.toLocalDate()
                    ),
                )
            )
        }
        return rs
    }

    private fun generateSerial(card: MembershipCard, order: Int): String {
        val uuid = UUID.randomUUID().toString()
        return "${card.code}_${uuid}"
    }

    fun search(search: SearchCardSerialRequest, pageable: Pageable): Page<MembershipSerialProjection> {
        return repository.search(search, pageable)
    }

    fun getById(serialId: Long): MembershipSerial {
        return repository.findByIdAndIsDeleted(serialId) ?: throw MembershipSerialNotFoundException(
            "notFound",
            "MembershipSerial not found"
        )
    }

    fun assignCustomer(request: AssignCustomerSerialRequest): MembershipSerial {
        val serial = getById(request.serialId)
        val card =
            membershipCardRepository.findById(serial.cardTypeId!!)
                .orElseThrow { MembershipCardNotFoundException("notFound", "MembershipCard not found") }
        serial.apply {
            status = MembershipStatus.ISSUED
            customerId = request.customerId
            expireDate = serial.issueDate?.plusMonths(card.duration?.toLong() ?: 0)
        }
        return repository.save(serial)
    }

    fun existsByMembershipCardCode(code: String): Boolean {
        val cardIds = membershipCardRepository.findAllByCodeAndIsActiveAndIsDeleted(code).mapNotNull { it.id }
        return repository.existsByCardTypeIdInAndIsDeleted(cardIds)
    }
}