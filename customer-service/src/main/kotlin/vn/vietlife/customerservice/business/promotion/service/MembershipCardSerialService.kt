package vn.vietlife.customerservice.business.promotion.service

import org.hibernate.exception.ConstraintViolationException
import org.modelmapper.ModelMapper
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.customer.MembershipSerialStatus
import vn.vietlife.customerservice.business.promotion.dto.projection.MembershipSerialProjection
import vn.vietlife.customerservice.business.promotion.dto.request.AssignCustomerSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchCardSerialRequest
import vn.vietlife.customerservice.business.promotion.entity.MembershipCard
import vn.vietlife.customerservice.business.promotion.entity.MembershipCardMember
import vn.vietlife.customerservice.business.promotion.entity.MembershipPublish
import vn.vietlife.customerservice.business.promotion.entity.MembershipSerial
import vn.vietlife.customerservice.business.promotion.exception.MembershipCardNotFoundException
import vn.vietlife.customerservice.business.promotion.exception.MembershipSerialException
import vn.vietlife.customerservice.business.promotion.exception.MembershipSerialNotFoundException
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardRepository
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardSerialRepository
import vn.vietlife.utils.string.SerialGenerator
import java.time.LocalDate
import java.util.*

@Service
@Transactional
class MembershipCardSerialService(
    private val repository: MembershipCardSerialRepository,
    private val membershipCardRepository: MembershipCardRepository,
    private val modelMapper: ModelMapper,
    private val membershipCardMemberService: MembershipCardMemberService,
) {

    fun save(entity: MembershipSerial): MembershipSerial {
        return repository.save(entity)
    }

    fun saveAndFlush(entity: MembershipSerial): MembershipSerial {
        return repository.saveAndFlush(entity)
    }

    fun saveWithCardId(entity: MembershipSerial, cardId: UUID): MembershipSerial {
        return repository.save(entity.apply { this.membershipPublishId = cardId })
    }

    fun createByCard(request: MembershipCardSerialRequest, card: MembershipCard): List<MembershipSerial> {
        val rs = mutableListOf<MembershipSerial>()
//        repeat(request.quantity) {
//            rs.add(
//                save(
//                    MembershipSerial(
//                        membershipPublishId = card.id,
//                        serial = generateSerial(card, it),
//                        version = card.version!!.toLong(),
//                        status = MembershipSerialStatus.NEW,
//                        issueDate = request.issuedDate?.toLocalDate()
//                    ),
//                )
//            )
//        }
        return rs
    }

    private fun generateSerial(card: MembershipCard): String {
        return SerialGenerator.generate(card.code)
    }

    fun search(search: SearchCardSerialRequest, pageable: Pageable): Page<MembershipSerialProjection> {
        return repository.search(search, pageable)
    }

    fun searchWithMember(search: SearchCardSerialRequest, pageable: Pageable): Page<MembershipSerialProjection> {
        return repository.searchWithMember(search, pageable)
    }

    fun searchCloseMemberCard(search: SearchCardSerialRequest, pageable: Pageable): Page<MembershipSerialProjection> {
        return repository.searchCloseMemberCard(search, pageable)
    }

    fun getById(serialId: UUID): MembershipSerial {
        return repository.findByIdAndIsDeleted(serialId) ?: throw MembershipSerialNotFoundException(
            "notFound",
            "MembershipSerial not found"
        )
    }

    fun assignCustomer(request: AssignCustomerSerialRequest): MembershipSerial {
        val serial = getById(request.serialId)
        val card =
            membershipCardRepository.findById(serial.membershipId!!)
                .orElseThrow { MembershipCardNotFoundException("notFound", "MembershipCard not found") }
        serial.apply {
            status = MembershipSerialStatus.ISSUED
            customerId = request.customerId
            expireDate = serial.issueDate?.plusMonths(card.duration?.toLong() ?: 0)
        }

        membershipCardMemberService.saveMembershipCardMemberMain(
            MembershipCardMember(
                membershipCardSerialId = serial.id,
                customerId = request.customerId,
                membershipCardSerial = serial.serial,
                membershipCardId = serial.membershipId,
                membershipCardPublishId = serial.membershipPublishId,
                isMainCustomer = true,
                relationId = null,
            )
        )
        return repository.save(serial)
    }

    private fun isDuplicateKey(ex: Throwable): Boolean {
        var cause: Throwable? = ex
        while (cause != null) {
            if (cause is ConstraintViolationException) {
                return cause.sqlState == "23505"
            }
            cause = cause.cause
        }
        return false
    }

    fun createByMembershipPublish(
        membershipPublish: MembershipPublish,
        membershipCard: MembershipCard,
    ): MutableList<MembershipSerial> {
        val rs = mutableListOf<MembershipSerial>()
        val validFrom = membershipPublish.issuedDate ?: LocalDate.now()
        val validTo = validFrom.plusMonths((membershipCard.duration ?: 0).toLong())


        val quantity = membershipPublish.quantity?.toInt() ?: 0
        val maxRetry = 5

        repeat(quantity) {
            var attempt = 0

            while (true) {
                try {
                    val serial = saveAndFlush(
                        MembershipSerial(
                            membershipPublishId = membershipPublish.id,
                            serial = generateSerial(membershipCard),
                            membershipId = membershipPublish.membershipId,
                            status = MembershipSerialStatus.NEW,
                            issueDate = validFrom,
                            expireDate = validTo,
                        ),
                    )

                    rs.add(serial)
                    break

                } catch (ex: DataIntegrityViolationException) {
                    if (isDuplicateKey(ex)) {
                        attempt++
                        if (attempt >= maxRetry) {
                            throw MembershipSerialException(
                                "DUPLICATE_SERIAL",
                                "Không thể sinh mã serial duy nhất sau $maxRetry lần thử"
                            )
                        }
                    } else {
                        throw MembershipSerialException(
                            "SYSTEM_ERROR",
                            "Lỗi hệ thống khi tạo thẻ serial",
                            ex
                        )
                    }
                }
            }
        }
        return rs
    }

    fun cancelSerialByMembershipId(membershipId: UUID) {
        repository.findAllByMembershipIdAndStatusNot(membershipId, MembershipSerialStatus.ISSUED).map {
            it.status = MembershipSerialStatus.CANCELED
            it
        }.run {
            repository.saveAll(this)
        }
    }

    fun checkNotExists(serial: String): UUID? {
        val membershipSerial = repository.findBySerialAndStatus(serial, MembershipSerialStatus.ISSUED)
        if (membershipSerial != null) {
            return membershipSerial.id
        } else return null
    }
}