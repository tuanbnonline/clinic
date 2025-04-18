package vn.vietlife.registerservice.business.register.service

import org.springframework.stereotype.Service
import vn.vietlife.registerservice.business.register.entity.SeqGenerateTableEntity
import vn.vietlife.registerservice.business.register.repository.SeqGenerateTableRepository

@Service
class SeqGenerateTableService(
    private val seqGenerateTableRepository: SeqGenerateTableRepository

) {
    fun getByTableName(tableName: String): SeqGenerateTableEntity {
        return seqGenerateTableRepository.findFirstByTableName(tableName)
            ?: throw Exception("table name notfound")
    }

    fun getByTableRegister(): SeqGenerateTableEntity {
        return getByTableName("register")
    }

    fun getByTablePatient(): SeqGenerateTableEntity {
        return getByTableName("patient")
    }

    fun saveSeqGenerateTable(seqGenerateTableEntity: SeqGenerateTableEntity): SeqGenerateTableEntity {
        return seqGenerateTableRepository.save(seqGenerateTableEntity)
    }
}