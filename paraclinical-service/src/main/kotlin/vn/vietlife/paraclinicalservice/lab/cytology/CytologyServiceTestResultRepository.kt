package vn.vietlife.paraclinicalservice.lab.cytology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.entity.CytologyServiceTestResult
import java.util.*

@Repository
interface CytologyServiceTestResultRepository : JpaRepository<CytologyServiceTestResult, UUID> {
    fun findByResultHeaderIdAndServiceId(resultHeaderId: UUID, serviceId: UUID): Optional<CytologyServiceTestResult>
    fun findAllByResultHeaderId(id: UUID): List<CytologyServiceTestResult>
    @Modifying
    @Query(
        """
        UPDATE CytologyServiceTestResult SET isDeleted = TRUE
        WHERE resultHeaderId IN :resultHeaderIds
    """
    )
    fun softDeleteByResultHeaderIdIn(resultHeaderIds: List<UUID>)
}