package vn.vietlife.outpatientservice.business.lis.microbiology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.NoRepositoryBean
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.ServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.AntibiogramServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.AntibiogramServiceTestResultDetail
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.CultivationServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.CultivationServiceTestResultDetail
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.MicroObservationServiceTestResult
import java.util.*

@NoRepositoryBean
interface MicrobiologyServiceTestResultRepository<T : ServiceTestResult> : JpaRepository<T, UUID> {
    fun findAllByResultHeaderId(resultHeaderId: UUID): List<T>
    fun findByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): Optional<T>
}

@Repository
interface AntibiogramServiceTestResultRepository :
    MicrobiologyServiceTestResultRepository<AntibiogramServiceTestResult> {
}

@Repository
interface AntibiogramServiceTestResultDetailRepository : JpaRepository<AntibiogramServiceTestResultDetail, UUID> {
    fun findAllByAntibiogramId(
        antibiogramId: UUID
    ): List<AntibiogramServiceTestResultDetail>

    @Modifying
    @Query("UPDATE AntibiogramServiceTestResultDetail SET isDeleted = TRUE WHERE antibiogramId= :antibiogramId")
    fun softDeleteAllByAntibiogramId(antibiogramId: UUID)
}

@Repository
interface CultivationServiceTestResultRepository :
    MicrobiologyServiceTestResultRepository<CultivationServiceTestResult> {
}

@Repository
interface CultivationServiceTestResultDetailRepository : JpaRepository<CultivationServiceTestResultDetail, UUID> {
    fun findAllByCultivationId(
        cultivationId: UUID
    ): List<CultivationServiceTestResultDetail>

    @Modifying
    @Query("UPDATE CultivationServiceTestResultDetail SET isDeleted = TRUE WHERE cultivationId= :cultivationId")
    fun softDeleteAllByCultivationId(cultivationId: UUID)
}


@Repository
interface MicroObservationServiceTestResultRepository :
    MicrobiologyServiceTestResultRepository<MicroObservationServiceTestResult> {
}