package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.MapTypePaymentCancelReturn
import java.util.*

@Repository
interface MapTypeFeeCancelReturnRepository : JpaRepository<MapTypePaymentCancelReturn, UUID> {
}