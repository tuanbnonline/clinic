package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsed
import java.util.*

interface ClsMaterialsUsedRepository : JpaRepository<ClsMaterialsUsed, UUID> {

    fun findByRegisterServiceId(registerServiceId: UUID): ClsMaterialsUsed?

    @Query(
        """
        select cls 
        from ClsMaterialsUsed cls
        where cls.resultHeaderId in :resultHeaderIds
    """
    )
    fun filterNotRegisterMaterialUsed(resultHeaderIds: List<UUID>): List<ClsMaterialsUsed>
}