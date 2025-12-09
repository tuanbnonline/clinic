package vn.vietlife.pharmaservice.business.inventorycheck.service

import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.InventoryCheckMemberRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckMemberProjection
import java.util.*

interface InventoryCheckMemberService {

    fun createMember(inventoryCheckId: UUID, request: InventoryCheckMemberRequest): Any?
    fun updateMember(inventoryCheckId: UUID, id: UUID, request: InventoryCheckMemberRequest): Any?
    fun createMembers(inventoryCheckId: UUID, requests: MutableList<InventoryCheckMemberRequest>): Any?
    fun updateMembers(inventoryCheckId: UUID, requests: MutableList<InventoryCheckMemberRequest>): Any?
    fun deleteMissingMembers(inventoryCheckId: UUID, sentIds: MutableList<UUID>): Any?
    fun deleteByInventoryCheckId(inventoryCheckId: UUID): Any?
    fun getDetailByInventoryCheckId(inventoryCheckId: UUID): MutableList<InventoryCheckMemberProjection>
}