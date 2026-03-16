package vn.vietlife.outpatientservice.business.examtemplate.repository

import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.SearchExamTemplate

@Repository
interface ExamTemplateRepositoryCustom {

    fun buildExportSql(
        search: SearchExamTemplate,
        params: MutableList<Any>,
    ): String
}