package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardMemberRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardMemberRequest
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardMemberProjection
import vn.vietlife.customerservice.business.promotion.entity.MembershipCardMember
import vn.vietlife.customerservice.business.promotion.exception.MembershipCardMemberNotFoundException
import vn.vietlife.customerservice.business.promotion.exception.MembershipMemberNotValidException
import vn.vietlife.customerservice.business.promotion.exception.MembershipSerialNotFoundException
import vn.vietlife.customerservice.business.promotion.exception.MembershipSerialNotValidException
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardMemberRepository
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardSerialRepository
import java.util.*

@Service
class MembershipCardMemberService(
    private val membershipCardMemberRepository: MembershipCardMemberRepository,
    private val membershipCardSerialRepository: MembershipCardSerialRepository,
) {

    fun getMainMembershipCardMember(membershipCardSerialId: UUID): MembershipCardMember? {
        return membershipCardMemberRepository.findByMembershipCardSerialIdAndIsDeletedFalseAndRelationIdNull(
            membershipCardSerialId
        )

    }

    fun getMembershipCardMember(
        search: SearchMembershipCardMemberRequest,
    ): List<MembershipCardMemberProjection> {
        return membershipCardMemberRepository.searchMembershipCardMember(search)
    }

    fun saveMembershipCardMemberMain(membershipCardMember: MembershipCardMember): MembershipCardMember {
        //Neu da co nguoi thu huong thi khong dc update
        if (getMembershipCardMember(SearchMembershipCardMemberRequest(membershipCardMember.membershipCardSerialId)).isNotEmpty())
            throw MembershipSerialNotValidException(
                "notValid",
                "Đã có người thụ hưởng không thể lưu người thụ hưởng chính."
            )
        val main = getMainMembershipCardMember(membershipCardMember.membershipCardSerialId!!)?.apply {
            membershipCardSerialId = membershipCardMember.membershipCardSerialId
            customerId = membershipCardMember.customerId
            membershipCardSerial = membershipCardMember.membershipCardSerial
            membershipCardId = membershipCardMember.membershipCardId
            membershipCardPublishId = membershipCardMember.membershipCardPublishId
            isMainCustomer = membershipCardMember.isMainCustomer
            relationId = membershipCardMember.relationId
        } ?: membershipCardMember

        main.isMainCustomer = true
        return membershipCardMemberRepository.save(main)
    }

    fun createMembershipCardMember(request: MembershipCardMemberRequest): MembershipCardMember {
        //Ktra xem thẻ đã có chủ sở hữu chưa
        val serial = membershipCardSerialRepository.findByIdAndIsDeleted(request.membershipCardSerialId!!)
            ?: throw MembershipSerialNotFoundException("notFound", "Không tìm thấy thẻ thành viên")
        if (serial.customerId == null)
            throw MembershipMemberNotValidException("noOneOwnThisCard", "Thẻ này chưa có người sở hữu")
        if (serial.customerId == request.customerId)
            throw MembershipMemberNotValidException("assignYourSelf", "Không thể gán người thụ hưởng là người sở hữu")

        //Ktra xem co nhân thân chưa
        if (membershipCardMemberRepository.existsByMembershipCardSerialIdAndRelationIdAndIsDeleted(
                request.membershipCardSerialId!!,
                request.relationId!!
            )
        )
            throw MembershipMemberNotValidException(
                "alreadyHasThisRelation",
                "Đã tồn tại người thụ hưởng có quan hệ này."
            )

        return request.toMemberShipCardMember().apply {
            membershipCardSerial = serial.serial
            membershipCardId = serial.membershipId
            membershipCardPublishId = serial.membershipPublishId

            membershipCardMemberRepository.save(this)
        }
    }

    fun deleteMembershipCardMember(id: UUID): MembershipCardMember? {
        return membershipCardMemberRepository.findById(id)
            .orElseThrow {
                throw MembershipCardMemberNotFoundException(
                    "notFound",
                    "Không tìm thấy người thụ hưởng để xóa"
                )
            }
            .apply {
                isDeleted = true
                membershipCardMemberRepository.save(this)
            }

    }
}