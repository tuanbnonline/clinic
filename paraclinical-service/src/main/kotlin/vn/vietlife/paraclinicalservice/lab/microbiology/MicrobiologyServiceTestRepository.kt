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
    fun findAllByResultHeaderId(resultHeaderId: UUID): List<T>
    fun findByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): Optional<T>
}

@Repository
interface AntibiogramServiceTestResultRepository :
    MicrobiologyServiceTestResultRepository<AntibiogramServiceTestResult>

@Repository
interface AntibiogramServiceTestResultDetailRepository : JpaRepository<AntibiogramServiceTestResultDetail, UUID> {
    fun findAllByAntibiogramId(
        antibiogramId: UUID
    ): List<AntibiogramServiceTestResultDetail>

    @Modifying
    @Query("UPDATE AntibiogramServiceTestResultDetail SET isDeleted = TRUE WHERE antibiogramId=:antibiogramId")
    fun softDeleteAllByAntibiogramId(antibiogramId: UUID)
}

@Repository
interface CultivationServiceTestResultRepository :
    MicrobiologyServiceTestResultRepository<CultivationServiceTestResult>

@Repository
interface CultivationServiceTestResultDetailRepository : JpaRepository<CultivationServiceTestResultDetail, UUID> {
    fun findAllByCultivationId(
        cultivationId: UUID
    ): List<CultivationServiceTestResultDetail>

    @Modifying
    @Query("UPDATE CultivationServiceTestResultDetail SET isDeleted = TRUE WHERE cultivationId=:cultivationId")
    fun softDeleteAllByCultivationId(cultivationId: UUID)
}


@Repository
interface MicroObservationServiceTestResultRepository :
    MicrobiologyServiceTestResultRepository<MicroObservationServiceTestResult>