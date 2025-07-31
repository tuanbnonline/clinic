package vn.vietlife.outpatientservice.business.lis.microbiology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.AntibiogramServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.AntibiogramServiceTestResultDetail
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.CultivationServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.CultivationServiceTestResultDetail
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.MicroObservationServiceTestResult
import java.util.*

@Repository
interface AntibiogramServiceTestResultRepository : JpaRepository<AntibiogramServiceTestResult, Long> {
    fun findByServiceHeaderIdAndServiceId(
        serviceHeaderId: Long,
        serviceId: Long
    ): Optional<AntibiogramServiceTestResult>

    fun findAllByServiceHeaderId(serviceHeaderId: Long): List<AntibiogramServiceTestResult>
}

@Repository
interface AntibiogramServiceTestResultDetailRepository : JpaRepository<AntibiogramServiceTestResultDetail, Long> {
    fun findAllByAntibiogramId(
        antibiogramId: Long
    ): List<AntibiogramServiceTestResultDetail>

    @Modifying
    @Query("UPDATE AntibiogramServiceTestResultDetail SET isDeleted = TRUE WHERE antibiogramId=:antibiogramId")
    fun softDeleteAllByAntibiogramId(antibiogramId: Long)


}

@Repository
interface CultivationServiceTestResultRepository : JpaRepository<CultivationServiceTestResult, Long> {
    fun findByServiceHeaderIdAndServiceId(
        serviceHeaderId: Long,
        serviceId: Long
    ): Optional<CultivationServiceTestResult>

    fun findAllByServiceHeaderId(serviceHeaderId: Long): List<CultivationServiceTestResult>
}

@Repository
interface CultivationServiceTestResultDetailRepository : JpaRepository<CultivationServiceTestResultDetail, Long> {
    fun findAllByCultivationId(
        cultivationId: Long
    ): List<CultivationServiceTestResultDetail>

    @Modifying
    @Query("UPDATE CultivationServiceTestResultDetail SET isDeleted = TRUE WHERE cultivationId=:cultivationId")
    fun softDeleteAllByCultivationId(cultivationId: Long)


}


@Repository
interface MicroObservationServiceTestResultRepository : JpaRepository<MicroObservationServiceTestResult, Long> {
    fun findByServiceHeaderIdAndServiceId(
        serviceHeaderId: Long,
        serviceId: Long
    ): Optional<MicroObservationServiceTestResult>

    fun findAllByServiceHeaderId(serviceHeaderId: Long): List<MicroObservationServiceTestResult>
}