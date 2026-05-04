package vn.vietlife.adminservice.business.category.export.config

import vn.vietlife.utils.mapper.ExportConfig

object SurveyTypeExportConfig : ExportConfig {
    override val templatePath = "/export-template/survey-type-template.xlsx"
    override val sheetName = "Sheet1"
    override val fileName = "survey-type-template.xlsx"
}