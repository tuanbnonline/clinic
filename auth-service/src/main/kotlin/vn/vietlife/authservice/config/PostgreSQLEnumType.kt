package vn.vietlife.authservice.config

import org.hibernate.engine.spi.SharedSessionContractImplementor
import org.hibernate.usertype.UserType
import java.io.Serializable
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Types
import kotlin.reflect.KClass

abstract class PostgreSQLEnumType<T : Enum<T>>(
    val enumClass: KClass<T>
) : UserType<T> {

    override fun getSqlType(): Int = Types.OTHER

    override fun returnedClass(): Class<T> = enumClass.java

    override fun equals(x: T?, y: T?): Boolean = x == y

    override fun hashCode(x: T?): Int = x?.hashCode() ?: 0

    override fun nullSafeGet(
        rs: ResultSet,
        position: Int,
        session: SharedSessionContractImplementor,
        owner: Any?
    ): T? {
        val name = rs.getString(position)
        return if (rs.wasNull() || name == null) null else java.lang.Enum.valueOf(enumClass.java, name)
    }

    override fun nullSafeSet(
        st: PreparedStatement,
        value: T?,
        index: Int,
        session: SharedSessionContractImplementor
    ) {
        if (value == null) {
            st.setNull(index, Types.OTHER)
        } else {
            st.setObject(index, value.name, Types.OTHER)
        }
    }

    override fun deepCopy(value: T?): T? = value

    override fun isMutable(): Boolean = false

    override fun disassemble(value: T?): Serializable? = value as? Serializable

    override fun assemble(cached: Serializable?, owner: Any?): T? = cached as? T

    override fun replace(original: T?, target: T?, owner: Any?): T? = original
}
