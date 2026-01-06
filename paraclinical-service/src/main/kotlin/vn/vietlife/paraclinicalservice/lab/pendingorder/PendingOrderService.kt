package vn.vietlife.paraclinicalservice.lab.pendingorder

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.OutpatientClient
import java.util.*

@Service
class PendingOrderService(
    val labServiceResultHeaderService: LabServiceResultHeaderService,
    val pendingOrderRepository: PendingOrderRepository,
    val outpatientClient: OutpatientClient,
    val requestUtils: RequestUtils,
    private val modelMapper: ModelMapper
) {
    fun search(
        searchModel: PendingOrderSearch,
        pageable: Pageable
    ): Page<PendingRegisterResponse> {
        val registerPage = pendingOrderRepository.searchPendingOrdersGroupedByRegister(
            searchModel,
            requestUtils.getUserId()!!,
            requestUtils.getSiteId()!!,
            pageable
        )

        val registerIds = registerPage.content.map { it.registerId!! }

        val orders = pendingOrderRepository.searchPendingOrder(
            searchModel, requestUtils.getUserId()!!,
            requestUtils.getSiteId()!!,
            registerIds
        )
        val ordersGroupBy = orders.groupBy { it.registerId!! }
        val registers =
            registerPage.content.map {
                modelMapper.map(it, PendingRegisterResponse::class.java).apply {
                    this@apply.orders = ordersGroupBy[it.registerId]
                }
            }

        return PageImpl(registers, registerPage.pageable, registerPage.totalElements)
    }

    @Transactional
    fun moveRegisterOrderSendOut(registerOrderId: UUID) {
        labServiceResultHeaderService.findAllByRegisterOrderId(registerOrderId).forEach {
            it.status = ClsServiceResultHeaderStatus.RECEIVED
        }
        outpatientClient.updateRegisterOrderSendOut(registerOrderId)
    }
}
