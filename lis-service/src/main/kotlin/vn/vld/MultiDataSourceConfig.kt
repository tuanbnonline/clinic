//package vn.vld
//
//import org.springframework.beans.factory.annotation.Qualifier
//import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties
//import org.springframework.boot.context.properties.ConfigurationProperties
//import org.springframework.context.annotation.Bean
//import org.springframework.context.annotation.Configuration
//import org.springframework.context.annotation.Primary
//import org.springframework.jdbc.core.JdbcTemplate
//import javax.sql.DataSource
//
//
//@Configuration
//class MultiDataSourceConfig {
//    @Bean
//    @ConfigurationProperties("spring.datasource")
//    fun lisDataSourceProperties(): DataSourceProperties {
//        return DataSourceProperties()
//    }
//
//
//    @Primary
//    @Bean(name = ["lisDataSource"])
//    fun lisDataSource(): DataSource {
//        return lisDataSourceProperties().initializeDataSourceBuilder().build()
//    }
//
//    @Bean
//    fun lisJdbcTemplate(@Qualifier("lisDataSource") ds: DataSource): JdbcTemplate {
//        return JdbcTemplate(ds)
//    }
//
//    @Bean
//    @ConfigurationProperties("spring.datasource.system")
//    fun systemDataSourceProperties(): DataSourceProperties {
//        return DataSourceProperties()
//    }
//
//    @Bean(name = ["systemDataSource"])
//    fun systemDataSource(): DataSource {
//        return systemDataSourceProperties().initializeDataSourceBuilder().build()
//    }
//
//    @Bean
//    @ConfigurationProperties("spring.datasource.hms")
//    fun hmsDataSourceProperties(): DataSourceProperties {
//        return DataSourceProperties()
//    }
//
//    @Bean(name = ["hmsDataSource"])
//    fun hmsDataSource(): DataSource {
//        return hmsDataSourceProperties().initializeDataSourceBuilder().build()
//    }
//
////    @Bean
////    fun jdbcTemplateLis(@Qualifier("lisDataSource") ds: DataSource): JdbcTemplate {
////        return JdbcTemplate(ds)
////    }
////
////    @Bean
////    fun jdbcTemplateHms(@Qualifier("hmsDataSource") ds: DataSource): JdbcTemplate {
////        return JdbcTemplate(ds)
////    }
////
////    @Bean
////    fun jdbcTemplateSystem(@Qualifier("systemDataSource") ds: DataSource): JdbcTemplate {
////        return JdbcTemplate(ds)
////    }
//}
