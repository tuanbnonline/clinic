package vn.vietlife.outpatientservice.business.register.service

import jakarta.annotation.PostConstruct
import jakarta.persistence.Table
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.entity.SeqGenerateTableEntity
import vn.vietlife.outpatientservice.business.register.repository.SeqGenerateTableRepository


@Service
class SeqGenerateTableService(
    private val seqGenerateTableRepository: SeqGenerateTableRepository
) {


    fun getByTableName(tableName: String): SeqGenerateTableEntity {
        return seqGenerateTableRepository.findFirstByTableName(tableName)
            ?: throw Exception("Không tìm thấy tên bảng")
    }

    fun getByTableClass(clazz: Class<*>): SeqGenerateTableEntity {
        val tableName = clazz.getAnnotation(Table::class.java)?.name
        return getByTableName(tableName!!)
    }


    fun getByTableRegister(): SeqGenerateTableEntity {
        return getByTableName("register")
    }

    fun getByTablePatient(): SeqGenerateTableEntity {
        return getByTableName("patient")
    }

    fun getByTableRegisterService(): SeqGenerateTableEntity {
        return getByTableName("register_service")
    }

    fun getByTableExamPrescription(): SeqGenerateTableEntity {
        return getByTableName("exam_prescription")
    }

    fun getByTableRegisterOrder(): SeqGenerateTableEntity {
        return getByTableName("register_order")
    }


    fun saveSeqGenerateTable(seqGenerateTableEntity: SeqGenerateTableEntity): SeqGenerateTableEntity {
        return seqGenerateTableRepository.save(seqGenerateTableEntity)
    }

    @PostConstruct
    fun init() {
        //Khởi tạo ở đây
        //Find -> save
    }
}