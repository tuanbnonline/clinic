package vn.vietlife.adminservice.business.category.export.config

import vn.vietlife.utils.mapper.ExportConfig

object ExamReasonExportConfig : ExportConfig {
    override val templatePath = "/export-template/exam-reason-template.xlsx"
    override val sheetName = "Sheet1"
    override val fileName = "exam-reason-template.xlsx"
}