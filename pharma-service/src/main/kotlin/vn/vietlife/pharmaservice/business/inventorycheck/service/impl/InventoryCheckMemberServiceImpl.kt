package vn.vietlife.pharmaservice.business.inventorycheck.service.impl

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.InventoryCheckMemberRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckMemberProjection
import vn.vietlife.pharmaservice.business.inventorycheck.entity.InventoryCheckMember
import vn.vietlife.pharmaservice.business.inventorycheck.exception.InventoryCheckMemberException
import vn.vietlife.pharmaservice.business.inventorycheck.repository.InventoryCheckMemberRepository
import vn.vietlife.pharmaservice.business.inventorycheck.service.InventoryCheckMemberService
import java.util.*

@Service
@Transactional
class InventoryCheckMemberServiceImpl(
    private val inventoryCheckMemberRepository: InventoryCheckMemberRepository,
    private val modelMapper: ModelMapper,
) : InventoryCheckMemberService {


    override fun createMember(
        inventoryCheckId: UUID,
        request: InventoryCheckMemberRequest,
    ): Any? {
        val entity = modelMapper.map(request, InventoryCheckMember::class.java)
        entity.inventoryCheckId = inventoryCheckId

        return inventoryCheckMemberRepository.save(entity)
    }

    override fun updateMember(
        inventoryCheckId: UUID,
        id: UUID,
        request: InventoryCheckMemberRequest,
    ): Any? {
        val existing = inventoryCheckMemberRepository.findById(id)
            .orElseThrow { InventoryCheckMemberException("notFound", "Không tìm thấy thành viên") }

        if (existing.inventoryCheckId != inventoryCheckId) {
            throw InventoryCheckMemberException("memberNotBelongTo", "Thành viên không thuộc hội đồng kiểm kê")
        }
        existing.employeeId = request.employeeId
        existing.position = request.position
        existing.representativeId = request.representativeId

        return inventoryCheckMemberRepository.save(existing)
    }

    override fun createMembers(
        inventoryCheckId: UUID,
        requests: MutableList<InventoryCheckMemberRequest>,
    ): Any? {
        if (requests.isEmpty()) return mutableListOf<InventoryCheckMemberRequest>()

        val newEntities = requests.map { req ->
            InventoryCheckMember(
                inventoryCheckId = inventoryCheckId,
                employeeId = req.employeeId,
                position = req.position,
                representativeId = req.representativeId,
            )
        }

        return inventoryCheckMemberRepository.saveAll(newEntities)
    }

    override fun updateMembers(
        inventoryCheckId: UUID,
        requests: MutableList<InventoryCheckMemberRequest>,
    ): Any? {
        deleteByInventoryCheckId(inventoryCheckId)
        return createMembers(inventoryCheckId, requests)
    }

    override fun deleteMissingMembers(
        inventoryCheckId: UUID,
        sentIds: MutableList<UUID>,
    ): Any? {
        val existing = inventoryCheckMemberRepository.findAllByInventoryCheckId(inventoryCheckId)

        val toDelete = existing.filter { it.id !in sentIds }

        return if (toDelete.isNotEmpty()) {
            inventoryCheckMemberRepository.deleteAll(toDelete)
        } else mutableListOf<InventoryCheckMember>()

    }

    override fun deleteByInventoryCheckId(inventoryCheckId: UUID): Any? {
        return inventoryCheckMemberRepository.findAllByInventoryCheckId(inventoryCheckId).map {
            it.isDeleted = true
            it
        }.run {
            inventoryCheckMemberRepository.saveAll(this)
        }
    }

    override fun getDetailByInventoryCheckId(inventoryCheckId: UUID): MutableList<InventoryCheckMemberProjection> {
        return inventoryCheckMemberRepository.findDetailByInventoryCheckId(inventoryCheckId)
    }

}
