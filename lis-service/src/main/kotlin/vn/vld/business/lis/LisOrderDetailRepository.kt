package vn.vld.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.business.lis.entity.OrderDetail
import java.util.*

@Repository
interface LisOrderDetailRepository : JpaRepository<OrderDetail, UUID> {
}