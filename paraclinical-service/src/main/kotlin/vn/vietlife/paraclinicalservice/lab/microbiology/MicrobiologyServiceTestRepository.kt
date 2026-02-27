package vn.vietlife.paraclinicalservice.lab.microbiology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.NoRepositoryBean
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.microbiology.*
import java.util.*

@NoRepositoryBean
interface MicrobiologyServiceTestResultRepository<T : AbstractServiceTestResult> : JpaRepository<T, UUID> {
    fun findAllByResultHeaderIdOrderByCreatedAtAsc(resultHeaderId: UUID): List<T>
    fun findAllByResultHeaderIdIn(resultHeaderIds: List<UUID>): List<T>
    fun findByResultHeaderId(
        resultHeaderId: UUID,
    ): Optional<T>

    fun findByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): Optional<T>
}

@Repository
interface MicroscopyStainServiceTestResultRepository :
    MicrobiologyServiceTestResultRepository<MicroscopyStainServiceTestResult> {
    @Modifying
    @Query(
        """
        UPDATE MicroscopyStainServiceTestResult SET isDeleted = TRUE
        WHERE resultHeaderId IN :resultHeaderIds
    """
    )
    fun softDeleteAllByResultHeaderIdIn(resultHeaderIds: List<UUID>)
}

@Repository
interface MicrobiologyTestMethodRepository : JpaRepository<MicrobiologyTestMethod, UUID> {
    fun findAllByMicroStainIdOrderByCreatedAtAsc(
        microStainId: UUID
    ): List<MicrobiologyTestMethod>

    @Modifying
    @Query("UPDATE MicrobiologyTestMethod SET isDeleted = TRUE WHERE microStainId=:microStainId")
    fun softDeleteAllByMicroStainId(microStainId: UUID)

    @Modifying
    @Query("UPDATE MicrobiologyTestMethod SET isDeleted = TRUE WHERE microStainId IN :microStainIds")
    fun softDeleteAllByMicroscopyStainIdIn(microStainIds: List<UUID>)
}

@Repository
interface MicroBiochemicalServiceTestResultRepository :
    MicrobiologyServiceTestResultRepository<MicroBiochemicalServiceTestResult> {
    @Modifying
    @Query(
        """
        UPDATE MicroBiochemicalServiceTestResult SET isDeleted = TRUE
        WHERE resultHeaderId IN :resultHeaderIds
    """
    )
    fun softDeleteAllByResultHeaderIdIn(resultHeaderIds: List<UUID>)
}

@Repository
interface MicroBiochemicalServiceTestResultDetailRepository :
    JpaRepository<MicroBiochemicalServiceTestResultDetail, UUID> {
    fun findAllByMicroBiochemicalIdOrderByCreatedAtAsc(
        microBiochemicalId: UUID
    ): List<MicroBiochemicalServiceTestResultDetail>


    @Modifying
    @Query("UPDATE MicroBiochemicalServiceTestResultDetail SET isDeleted = TRUE WHERE microBiochemicalId IN :microBiochemicalIds")
    fun softDeleteAllByMicroBiochemicalIdIn(microBiochemicalIds: List<UUID>)
}

// Vi SInh Vat quan sat
@Repository
interface MicroObservationServiceTestResultRepository :
    MicrobiologyServiceTestResultRepository<MicroObservationServiceTestResult> {
    @Modifying
    @Query(
        """
        UPDATE MicroObservationServiceTestResult SET isDeleted = TRUE
        WHERE resultHeaderId IN :resultHeaderIds
    """
    )
    fun softDeleteAllByResultHeaderIdIn(resultHeaderIds: List<UUID>)
}

//Khang Sinh Do
@Repository
interface AntibiogramServiceTestResultRepository :
    MicrobiologyServiceTestResultRepository<AntibiogramServiceTestResult> {
    @Modifying
    @Query(
        """
        UPDATE AntibiogramServiceTestResult SET isDeleted = TRUE
        WHERE resultHeaderId IN :resultHeaderIds
    """
    )
    fun softDeleteAllByResultHeaderIdIn(resultHeaderIds: List<UUID>)
}

//@Repository
//interface AntibiogramServiceTestResultDetailRepository :
//    JpaRepository<AntibiogramServiceTestResultDetail, UUID> {
//    fun findAllByAntibiogramId(
//        antibiogramId: UUID
//    ): List<AntibiogramServiceTestResultDetail>
//
//    @Modifying
//    @Query("UPDATE AntibiogramServiceTestResultDetail SET isDeleted = TRUE WHERE antibiogramId IN :antibiogramIds")
//    fun softDeleteAllByAntibiogramIdIn(antibiogramIds: List<UUID>)
//}

