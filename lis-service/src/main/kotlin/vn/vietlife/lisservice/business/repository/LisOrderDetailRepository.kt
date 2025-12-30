package vn.vietlife.lisservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.lisservice.business.entity.OrderDetail
import java.util.*

@Repository
interface LisOrderDetailRepository : JpaRepository<OrderDetail, UUID>