package vn.vietlife.paraclinicalservice.lab.result

import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.ServiceGroupCode

@Service
class ServiceTestResultService(
    private val serviceTestResultRepository: ServiceTestResultRepository
) {
    fun findServiceTestResults(
        searchModel: ServiceTestResultSearch,
        pageable: Pageable
    ) = serviceTestResultRepository.findServiceTestResults(
        searchModel,
        listOf(
            ServiceGroupCode.XNHH.code,
            ServiceGroupCode.XNSH.code,
            ServiceGroupCode.XNNT.code,
            ServiceGroupCode.XNMD.code,
            ServiceGroupCode.XNDN.code,
        ),
        listOf(
            ServiceGroupCode.XNDT.code,
            ServiceGroupCode.XNTT.code,
            ServiceGroupCode.XNVS.code,
            ServiceGroupCode.XNTBH.code,
            ServiceGroupCode.XNGPB.code,
            ServiceGroupCode.XNK.code
        ),
        pageable
    )
}