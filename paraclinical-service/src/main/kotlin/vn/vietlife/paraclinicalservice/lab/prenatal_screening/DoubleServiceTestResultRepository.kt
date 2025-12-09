package vn.vietlife.paraclinicalservice.lab.prenatal_screening

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.entity.prenatal_screening.DoubleServiceTestResult
import java.util.*

@Repository
interface DoubleServiceTestResultRepository : JpaRepository<DoubleServiceTestResult, UUID> {
    fun findByResultHeaderIdAndServiceId(resultHeaderId: UUID, serviceId: UUID): Optional<DoubleServiceTestResult>
    fun findAllByResultHeaderId(id: UUID): List<DoubleServiceTestResult>

    @Modifying
    @Query(
        """
        UPDATE DoubleServiceTestResult SET isDeleted = TRUE
        WHERE resultHeaderId IN :resultHeaderIds
    """
    )
    fun softDeleteByResultHeaderIdIn(resultHeaderIds: List<UUID>)
}

