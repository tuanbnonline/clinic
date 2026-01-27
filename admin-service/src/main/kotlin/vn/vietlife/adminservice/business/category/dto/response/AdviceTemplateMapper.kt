package vn.vietlife.adminservice.business.category.dto.response

fun AdviceTemplateSearchProjection.toDto(): AdviceTemplateSearchResponseDto {
    return AdviceTemplateSearchResponseDto(
        adviceTemplateId = this.getAdviceTemplateId(),
        specialityName = this.getSpecialityName(),
        createdAt = this.getCreatedAt(),
        updatedAt = this.getUpdatedAt()
    )
}

fun List<AdviceTemplateSearchProjection>.toDtoList(): List<AdviceTemplateSearchResponseDto> {
    return this.map { it.toDto() }
}

fun AdviceTemplateDetailProjection.toDto(): AdviceTemplateDetailResponseDto {
    return AdviceTemplateDetailResponseDto(
        specialityName = this.getSpecialityName(),
        createdAt = this.getCreatedAt(),
        updatedAt = this.getUpdatedAt()
    )
}

fun SpecialityProjection.toDto(): SpecialityResponseDto {
    return SpecialityResponseDto(
        specialityId = this.getSpecialityId(),
        specialityName = this.getSpecialityName(),
    )
}

fun List<SpecialityProjection>.toSpecialityDtoList(): List<SpecialityResponseDto> {
    return this.map { it.toDto() }
}
