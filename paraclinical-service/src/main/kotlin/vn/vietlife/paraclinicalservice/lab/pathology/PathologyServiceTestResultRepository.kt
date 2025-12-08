package vn.vietlife.paraclinicalservice.lab.pathology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.entity.PathologyServiceTestResult
import java.util.*

@Repository
interface PathologyServiceTestResultRepository : JpaRepository<PathologyServiceTestResult, UUID> {
    fun findByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): Optional<PathologyServiceTestResult>

    fun findAllByResultHeaderId(resultHeaderId: UUID): List<PathologyServiceTestResult>

    fun findAllByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): Optional<PathologyServiceTestResult>

    @Modifying
    @Query(
        """
        UPDATE PathologyServiceTestResult SET isDeleted = TRUE
        WHERE resultHeaderId IN :resultHeaderIds
    """
    )
    fun softDeleteByResultHeaderIdIn(resultHeaderIds: List<UUID>)
}