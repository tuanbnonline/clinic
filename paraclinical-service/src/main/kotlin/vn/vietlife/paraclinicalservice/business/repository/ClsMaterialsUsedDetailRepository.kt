package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsedDetail
import java.util.*

interface ClsMaterialsUsedDetailRepository : JpaRepository<ClsMaterialsUsedDetail, UUID> {
    fun deleteAllByClsMaterialId(clsMaterialId: UUID)
}