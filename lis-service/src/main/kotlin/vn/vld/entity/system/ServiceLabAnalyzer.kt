package vn.vld.entity.system

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_lis_service_lab_analyzer", schema = "system")
class ServiceLabAnalyzer(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceId: Long? = null,

    var servicesCode: String? = null,

    var parameterId: Long? = null,

    var parameterCode: String? = null,

    var labAnalyzerId: Long? = null,

    var labAnalyzerCode: String? = null,

    var labTestCode: String? = null,

    var isActive: Boolean = true,

    var isDeleted: Boolean = false
): BaseEntity()
