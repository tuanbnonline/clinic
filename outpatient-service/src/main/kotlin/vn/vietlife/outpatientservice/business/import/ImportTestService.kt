package vn.vietlife.outpatientservice.business.import

import org.springframework.stereotype.Service
import vn.vietlife.easyimporter.ExcelImportSuccessHandler

@Service
class ImportTestService() : ExcelImportSuccessHandler<ImportTestDTO> {
    override fun handle(data: List<ImportTestDTO>) {
        println("data")
        println(data.toString())
    }
}