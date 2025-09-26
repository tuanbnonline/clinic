package vn.vietlife.outpatientservice.business.lis

import org.modelmapper.ModelMapper
import vn.vietlife.outpatientservice.business.cls.ServiceResultHeaderService
import vn.vietlife.outpatientservice.business.lis.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.FileClient

open class AbstractServiceTestResultService(
    protected val serviceResultHeaderService: ServiceResultHeaderService,
    protected val specimenService: SpecimenService,
    protected val modelMapper: ModelMapper,
    protected val adminClient: AdminClient,
    protected val fileClient: FileClient,
    protected val requestUtils: RequestUtils
) {

}