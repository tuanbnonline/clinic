package vn.vietlife.outpatientservice.business.radiology

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.radiology.entity.RadiologyServiceResult

@Repository
interface RadiologyServiceResultRepository : JpaRepository<RadiologyServiceResult, Long> {
    @Query("""
        select * from radiology_service_result
    """, nativeQuery = true)
    fun searchWaiting(
        searchModel: RadiologyWaitingSearch,
        pageable: Pageable
    ): Page<RadiologyWaitingSearchResponse>
}