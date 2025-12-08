package vn.vietlife.pharmaservice.business.inventorycheck.service

import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.InventoryCheckDetailRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckDetailProjection
import vn.vietlife.pharmaservice.business.inventorycheck.entity.InventoryCheckDetail
import java.util.*

interface InventoryCheckDetailService {
    fun createDetail(inventoryCheckId: UUID, request: InventoryCheckDetailRequest): Any?
    fun updateDetail(inventoryCheckId: UUID, id: UUID, request: InventoryCheckDetailRequest): Any?
    fun createDetails(inventoryCheckId: UUID, requests: MutableList<InventoryCheckDetailRequest>): Any?
    fun updateDetails(inventoryCheckId: UUID, requests: MutableList<InventoryCheckDetailRequest>): Any?
    fun deleteMissingMembers(inventoryCheckId: UUID, sentIds: MutableList<UUID>): Any?
    fun deleteByInventoryCheckId(inventoryCheckId: UUID): Any?
    fun getDetailByInventoryCheckId(inventoryCheckId: UUID): MutableList<InventoryCheckDetailProjection>
    fun getPositiveDetailByInventoryCheckId(inventoryCheckId: UUID): MutableList<InventoryCheckDetail>
    fun getNegativeDetailByInventoryCheckId(inventoryCheckId: UUID): MutableList<InventoryCheckDetail>

}