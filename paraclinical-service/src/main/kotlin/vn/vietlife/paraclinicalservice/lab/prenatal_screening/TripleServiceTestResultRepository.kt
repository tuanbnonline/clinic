package vn.vietlife.paraclinicalservice.lab.prenatal_screening

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.entity.prenatal_screening.TripleServiceTestResult
import java.util.*

@Repository
interface TripleServiceTestResultRepository : JpaRepository<TripleServiceTestResult, UUID> {
    fun findByResultHeaderIdAndServiceId(resultHeaderId: UUID, serviceId: UUID): Optional<TripleServiceTestResult>
    fun findAllByResultHeaderId(id: UUID): List<TripleServiceTestResult>

    @Modifying
    @Query(
        """
        UPDATE TripleServiceTestResult SET isDeleted = TRUE
        WHERE resultHeaderId IN :resultHeaderIds
    """
    )
    fun softDeleteByResultHeaderIdIn(resultHeaderIds: List<UUID>)
}