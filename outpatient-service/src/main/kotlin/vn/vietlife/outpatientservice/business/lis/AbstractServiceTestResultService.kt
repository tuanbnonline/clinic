package vn.vietlife.outpatientservice.business.lis

import org.modelmapper.ModelMapper
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.FileClient

open class AbstractServiceTestResultService(
    protected val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    protected val labSpecimenService: LabSpecimenService,
    protected val modelMapper: ModelMapper,
    protected val adminClient: AdminClient,
    protected val fileClient: FileClient,
    protected val requestUtils: RequestUtils
) {

}