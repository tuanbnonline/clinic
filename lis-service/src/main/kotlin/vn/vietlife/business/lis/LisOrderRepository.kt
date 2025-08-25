package vn.vietlife.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.business.lis.entity.Order
import java.util.*

@Repository
interface LisOrderRepository : JpaRepository<Order, UUID> {
}