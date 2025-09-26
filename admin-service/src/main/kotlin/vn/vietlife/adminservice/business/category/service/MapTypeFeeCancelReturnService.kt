package vn.vietlife.adminservice.business.category.service

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.MapTypePaymentCancelReturn
import vn.vietlife.adminservice.business.category.repository.MapTypeFeeCancelReturnRepository

@Service
class MapTypeFeeCancelReturnService(
    private val mapTypeFeeCancelReturnRepository: MapTypeFeeCancelReturnRepository
) {

    fun getAll(): List<MapTypePaymentCancelReturn> {
        return mapTypeFeeCancelReturnRepository.findAll()
    }
}
