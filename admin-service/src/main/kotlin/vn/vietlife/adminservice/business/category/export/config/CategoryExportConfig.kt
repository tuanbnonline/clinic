package vn.vietlife.adminservice.business.category.export.config

import vn.vietlife.utils.mapper.ExportConfig

object CategoryExportConfig : ExportConfig {
    override val templatePath = "/export-template/category-template.xlsx"
    override val sheetName = "Sheet1"
    override val fileName = "category-template.xlsx"
}