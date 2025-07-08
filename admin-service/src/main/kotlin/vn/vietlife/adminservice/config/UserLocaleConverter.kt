package vn.vietlife.adminservice.config

import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter
import vn.vietlife.core.constant.user.UserLocale

@Converter(autoApply = true)
class UserLocaleConverter : AttributeConverter<UserLocale, String> {
    override fun convertToDatabaseColumn(attribute: UserLocale?): String? {
        return attribute?.value
    }

    override fun convertToEntityAttribute(dbData: String?): UserLocale? {
        return dbData?.let { UserLocale.fromValue(it) }
    }
}