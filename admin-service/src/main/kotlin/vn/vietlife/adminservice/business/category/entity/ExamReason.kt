package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(schema = "system", name = "sys_exam_reason")
class ExamReason : ACategory(), ICategoryCanDelete