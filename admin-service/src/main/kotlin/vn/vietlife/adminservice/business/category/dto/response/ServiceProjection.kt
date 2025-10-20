package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Scope
import java.util.*

interface ServiceProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getDescription(): String?
    fun getIsActive(): Boolean?
    fun getOrderNum(): Int?
    fun getCodeAccounting(): String?
    fun getCodeMoh(): String?
    fun getCodeVnIns(): String?
    fun getCodeVnInsPrice(): String?
    fun getShortName(): String?
    fun getVnInsName(): String?
    fun getServiceGroupId(): UUID?
    fun getServiceGroupName(): String?
    fun getServiceGroupCode(): String?
    fun getUnit(): UUID?
    fun getUnitName(): String?
    fun getIsLis(): Boolean?
    fun getIsOutService(): Boolean?
    fun getOnTheSpot(): Boolean?
    fun getTestParameter(): Boolean?
    fun getTypeProcedureSurgery(): UUID?
    fun getTypeProcedureSurgeryName(): String?
    fun getTimeProcess(): Int?
    fun getScope(): Scope?
    fun getServiceTypeId(): UUID?
    fun getServiceTypeName(): String?
    fun getServiceTypeCode(): String?
    fun getSpecialityName(): String?
}