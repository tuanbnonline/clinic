package vn.vietlife.registerservice.business.register.service

import org.springframework.stereotype.Service
import vn.vietlife.registerservice.business.register.entity.SeqGenerateTable
import vn.vietlife.registerservice.business.register.repository.SeqGenerateTableRepository

@Service
class SeqGenerateTableService(
    private val seqGenerateTableRepository: SeqGenerateTableRepository

) {
    fun getByTableName(tableName: String): SeqGenerateTable {
        return seqGenerateTableRepository.findFirstByTableName(tableName)
            ?: throw Exception("table name notfound")
    }

    fun getByTableRegister(): SeqGenerateTable {
        return getByTableName("register")
    }

    fun getByTablePatient(): SeqGenerateTable {
        return getByTableName("patient")
    }

    fun saveSeqGenerateTable(seqGenerateTable: SeqGenerateTable): SeqGenerateTable {
        return seqGenerateTableRepository.save(seqGenerateTable)
    }
}