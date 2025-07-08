package vn.vietlife.authservice.config

import org.hibernate.engine.spi.SharedSessionContractImplementor
import vn.vietlife.authservice.constants.Platform
import vn.vietlife.authservice.constants.UserLocale
import vn.vietlife.authservice.constants.UserStatus
import vn.vietlife.authservice.constants.UserType
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Types

class UserStatusEnumType : PostgreSQLEnumType<UserStatus>(UserStatus::class)

class UserTypeEnumType : PostgreSQLEnumType<UserType>(UserType::class)

class UserLocaleEnumType : PostgreSQLEnumType<UserLocale>(UserLocale::class) {
    override fun nullSafeGet(
        rs: ResultSet,
        position: Int,
        session: SharedSessionContractImplementor,
        owner: Any?
    ): UserLocale? {
        val dbValue = rs.getString(position)
        return if (rs.wasNull() || dbValue == null) null else UserLocale.fromValue(dbValue)
    }

    override fun nullSafeSet(
        st: PreparedStatement,
        value: UserLocale?,
        index: Int,
        session: SharedSessionContractImplementor
    ) {
        if (value == null) {
            st.setNull(index, Types.OTHER)
        } else {
            st.setObject(index, value.value, Types.OTHER)
        }
    }
}

class PlatformEnumType : PostgreSQLEnumType<Platform>(Platform::class)