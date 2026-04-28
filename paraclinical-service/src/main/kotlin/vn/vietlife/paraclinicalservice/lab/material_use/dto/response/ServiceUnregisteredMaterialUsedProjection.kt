package vn.vietlife.paraclinicalservice.lab.material_use.dto.response

import java.util.*

interface ServiceUnregisteredMaterialUsedProjection {
    fun getServiceId(): UUID
    fun getServiceName(): String
    fun getServiceCode(): String
    fun getCount(): Int

}

