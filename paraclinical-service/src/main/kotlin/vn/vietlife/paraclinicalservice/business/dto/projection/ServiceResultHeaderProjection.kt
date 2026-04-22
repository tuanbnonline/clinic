package vn.vietlife.paraclinicalservice.business.dto.projection

import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.core.constant.paraclinical.ResultSource
import java.time.LocalDateTime
import java.util.*

interface ServiceResultHeaderProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getServiceGroupId(): UUID?
    fun getRegisterServiceId(): UUID?
    fun getRegisterOrderId(): UUID?
    fun getRegisterOrderNumber(): String?
    fun getConclusion(): String?
    fun getPracticeMethod(): UUID?
    fun getDescription(): String?
    fun getStatus(): ClsServiceResultHeaderStatus?
    fun getNote(): String?
    fun getDeptService(): UUID?
    fun getInstructions(): String?
    fun getReportedBy(): UUID?
    fun getReportedAt(): LocalDateTime?
    fun getSignedBy(): UUID?
    fun getSignedAt(): LocalDateTime?
    fun getSentBy(): UUID?
    fun getSentOutFrom(): UUID?
    fun getSentOutTo(): UUID?
    fun getSentOutAt(): LocalDateTime?
    fun getReceivedIn(): UUID?
    fun getNoteSentOut(): String?
    fun getIsSentOut(): Boolean?
    fun getResultSource(): ResultSource?

    fun getRegisterId(): UUID?
    fun getPatientId(): UUID?
}