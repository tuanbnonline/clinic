package vn.vietlife.outpatientservice.business.examtemplate.dto.response

import java.time.LocalDate
import java.util.*

interface ExamTemplateProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getServiceId(): UUID?
    fun getServiceName(): String?
    fun getOwner(): UUID?
    fun getOwnerName(): String?
    fun getIsPublic(): Boolean?
    fun getNote(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getCreatedAt(): LocalDate?
    fun getCreatedBy(): UUID?
    fun getCreatedByName(): String?
}