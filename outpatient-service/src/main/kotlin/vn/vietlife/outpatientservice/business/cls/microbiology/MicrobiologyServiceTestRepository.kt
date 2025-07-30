package vn.vietlife.outpatientservice.business.cls.microbiology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.microbiology.AntibiogramServiceTestResult
import vn.vietlife.outpatientservice.business.cls.entity.microbiology.AntibiogramServiceTestResultDetail
import vn.vietlife.outpatientservice.business.cls.entity.microbiology.CultivationServiceTestResult
import vn.vietlife.outpatientservice.business.cls.entity.microbiology.MicroObservationServiceTestResult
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
interface MicroObservationServiceTestResultRepository : JpaRepository<MicroObservationServiceTestResult, Long> {
    fun findByServiceHeaderIdAndServiceId(
        serviceHeaderId: Long,
        serviceId: Long
    ): Optional<MicroObservationServiceTestResult>

    fun findAllByServiceHeaderId(serviceHeaderId: Long): List<MicroObservationServiceTestResult>
}