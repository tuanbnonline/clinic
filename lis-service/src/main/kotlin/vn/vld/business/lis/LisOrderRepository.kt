package vn.vld.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.entity.lis.Order
import java.util.*

@Repository
interface LisOrderRepository : JpaRepository<Order, UUID> {
}