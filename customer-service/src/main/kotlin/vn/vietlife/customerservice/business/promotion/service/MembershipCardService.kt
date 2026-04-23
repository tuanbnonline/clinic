package vn.vietlife.customerservice.business.promotion.service

import jakarta.servlet.http.HttpServletResponse
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.customer.MembershipCardStatus
import vn.vietlife.customerservice.business.promotion.dto.request.*
import vn.vietlife.customerservice.business.promotion.dto.response.ExportMembershipCardsDTO
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardProjection
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardResponse
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardServicesResponse
import vn.vietlife.customerservice.business.promotion.entity.MembershipCard
import vn.vietlife.customerservice.business.promotion.exception.*
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardRepository
import vn.vietlife.service.JdbcExcelExportService
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.mapper.AnnotationExportMapper
import java.util.*

@Service
@Transactional
class MembershipCardService(
    private val repository: MembershipCardRepository,
    private val membershipCardServicesService: MembershipCardServicesService,
    private val membershipCardSerialService: MembershipCardSerialService,
    private val membershipCardPublishService: MembershipCardPublishService,
    private val modelMapper: ModelMapper,
    private val jdbcExcelExportService: JdbcExcelExportService,
    private val jdbcStreamingService: JdbcStreamingService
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
            status = MembershipCardStatus.NEW
        }

        repository.save(entity)
        saveMembershipCardServices(entity.id!!, request.services)
        return entity
    }


    fun getById(id: UUID): MembershipCard {
        return repository.findByIdAndIsActiveAndIsDeleted(id)
            .orElseThrow { throw MembershipCardNotFoundException("notFound", "Không tìm thấy thẻ thành viên") }
    }

    fun update(id: UUID, request: MembershipCardRequestDTO): MembershipCard {
        val card = getById(id)
        if (card.status != MembershipCardStatus.NEW) {
            throw MembershipNotValidException("notValid", "Thẻ thành viên không thể cập nhật")
        }
        card.apply {
            type = request.type
            name = request.name
            discountPercent = request.discountPercent
            type = request.type
            duration = request.duration
            minRevenue = request.minRevenue
            minVisit = request.minVisit
            note = request.note
        }
        saveMembershipCardServices(id, request.services)
        repository.save(card)
        return card
    }

    private fun saveMembershipCardServices(id: UUID, services: List<MembershipCardServiceRequestDTO>) {
        membershipCardServicesService.deleteAllCardServicesByCardId(id)
        membershipCardServicesService.saveAllCardServicesWithMemcardId(id, services)
    }


    fun search(search: SearchMembershipCardDTO, pageable: Pageable): Page<MembershipCardResponse> {
        return repository.search(search, pageable)
    }

    fun searchDetail(search: SearchMembershipCardDTO, pageable: Pageable): Page<MembershipCardProjection> {
        return repository.searchDetail(search, pageable)
    }

    fun deleteById(id: UUID): MembershipCard {
        return getById(id).apply {
            isDeleted = true
            repository.save(this)
        }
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


    fun getAllByCode(code: String): List<MembershipCard> {
        return repository.findAllByCodeAndIsActiveAndIsDeleted(code)
    }

    fun issueCard(request: MembershipCardPublishRequest): MembershipCard? {
        //Lay voucher co cung code va version 0
        val card = getById(request.membershipId)
        if (card.status == MembershipCardStatus.CANCELED) {
            throw MembershipCardCannotIssueException(
                "cannotIssue",
                "Card with code ${request.membershipId} cannot issued"
            )
        }
        card.status = MembershipCardStatus.USED
        repository.save(card)

        membershipCardPublishService.publish(request, card)


        return card
    }

    fun cancelCard(request: CancelMembershipCardRequest): MembershipCard {
        return getById(request.membershipId).apply {
            status = MembershipCardStatus.CANCELED
            repository.save(this)
        }.also {
            membershipCardSerialService.cancelSerialByMembershipId(request.membershipId)
        }
    }

    fun getByIdDetail(id: UUID): MembershipCardResponse {
        val rs = modelMapper.map(getById(id), MembershipCardResponse::class.java)
        rs.services = membershipCardServicesService.getAllDetailByMembershipCardId(id)
            .map { element ->
                MembershipCardServicesResponse(
                    id = element.getId(),
                    membershipId = element.getMembershipId(),
                    serviceId = element.getServiceId(),
                    serviceCode = element.getServiceCode(),
                    serviceName = element.getServiceName(),
                    serviceGroupName = element.getServiceGroupName(),
                )
            }
        return rs
    }

    fun getAllServiceComboByServiceCustomerComboIds(ids: List<UUID>): Int {
        return 0
    }

    fun exportJdbcStreaming(
        searchModel: SearchMembershipCardDTO,
        response: HttpServletResponse
    ) {

        val (sql, params) = repository.buildExportSql(
            search = searchModel,
        )

        jdbcStreamingService.checkHasData(sql, params)

        val mapper = AnnotationExportMapper(ExportMembershipCardsDTO::class.java)

        jdbcExcelExportService.export(
            response = response,
            templatePath = "/template/export/membership-cards-template.xlsx",
            sheetName = "Sheet1",
            fileName = "membership-cards-template.xlsx",
            sql = sql,
            params = params,
            mapper = mapper::map
        )
    }
}