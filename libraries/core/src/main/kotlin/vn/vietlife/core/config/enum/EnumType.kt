package vn.vietlife.core.config.enum

import org.hibernate.engine.spi.SharedSessionContractImplementor
import vn.vietlife.core.constant.DepartmentStorageType
import vn.vietlife.core.constant.ExamNursingStatus
import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.core.constant.ExamPrescriptionType
import vn.vietlife.core.constant.ForecastType
import vn.vietlife.core.constant.WarehouseType
import vn.vietlife.core.constant.pharma.PharmaTransactionLogType
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockForecastingTotalStatus
import vn.vietlife.core.constant.pharma.StockForecastingTotalType
import vn.vietlife.core.constant.user.Platform
import vn.vietlife.core.constant.user.UserLocale
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.core.constant.user.UserType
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
        owner: Any?,
    ): UserLocale? {
        val dbValue = rs.getString(position)
        return if (rs.wasNull() || dbValue == null) null else UserLocale.fromValue(dbValue)
    }

    override fun nullSafeSet(
        st: PreparedStatement,
        value: UserLocale?,
        index: Int,
        session: SharedSessionContractImplementor,
    ) {
        if (value == null) {
            st.setNull(index, Types.OTHER)
        } else {
            st.setObject(index, value.value, Types.OTHER)
        }
    }
}

class PlatformEnumType : PostgreSQLEnumType<Platform>(Platform::class)

class DepartmentStorageEnumType : PostgreSQLEnumType<DepartmentStorageType>(DepartmentStorageType::class)

class WarehousePharmaEnumType : PostgreSQLEnumType<WarehouseType>(WarehouseType::class)
class ExamPrescriptionStatusEnumType : PostgreSQLEnumType<ExamPrescriptionStatus>(ExamPrescriptionStatus::class)
class ExamPrescriptionTypeEnumType : PostgreSQLEnumType<ExamPrescriptionType>(ExamPrescriptionType::class)
class ExamNursingStatusEnumType : PostgreSQLEnumType<ExamNursingStatus>(ExamNursingStatus::class)

class ForecastTypeEnumType : PostgreSQLEnumType<ForecastType>(ForecastType::class)
class StockForecastingTotalTypeEnumType :
    PostgreSQLEnumType<StockForecastingTotalType>(StockForecastingTotalType::class)

class StockForecastingTotalStatusEnumType :
    PostgreSQLEnumType<StockForecastingTotalStatus>(StockForecastingTotalStatus::class)

class PharmaTransactionLogTypeEnumType :
    PostgreSQLEnumType<PharmaTransactionLogType>(PharmaTransactionLogType::class)

class StockDocumentStatusEnumType :
    PostgreSQLEnumType<StockDocumentStatus>(StockDocumentStatus::class)