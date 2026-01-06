package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef

@ResourceDef(code = "EXAM_REASON", name = "Lý do khám")
@Entity
@Table(schema = "system", name = "sys_exam_reason")
class ExamReason : ACategory(), ICategoryCanDelete