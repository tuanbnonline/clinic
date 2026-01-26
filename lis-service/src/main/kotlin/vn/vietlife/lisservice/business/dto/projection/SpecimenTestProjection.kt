package vn.vietlife.lisservice.business.dto.projection

import java.util.UUID

interface SpecimenTestProjection {
    val serviceId: UUID?
    val parameterId: UUID?
}