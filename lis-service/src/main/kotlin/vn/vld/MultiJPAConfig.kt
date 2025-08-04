//package vn.vld
//
//import jakarta.persistence.EntityManagerFactory
//import org.springframework.beans.factory.annotation.Qualifier
//import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder
//import org.springframework.context.annotation.Bean
//import org.springframework.context.annotation.Configuration
//import org.springframework.data.jpa.repository.config.EnableJpaRepositories
//import org.springframework.orm.jpa.JpaTransactionManager
//import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean
//import org.springframework.transaction.PlatformTransactionManager
//import javax.sql.DataSource
//
//
//@Configuration
//@EnableJpaRepositories(
//    basePackages = ["vn.vld.business.lis"],
//    entityManagerFactoryRef = "lisEntityManagerFactory",
//    transactionManagerRef = "lisTransactionManager"
//)
//class LisJPAConfig {
//    @Bean
//    fun lisEntityManagerFactory(
//        builder: EntityManagerFactoryBuilder,
//        @Qualifier("lisDataSource") ds: DataSource?
//    ): LocalContainerEntityManagerFactoryBean {
//        return builder
//            .dataSource(ds)
//            .packages("vn.vld.entity.lis")
//            .persistenceUnit("lis")
//            .build()
//    }
//
//    @Bean
//    fun lisTransactionManager(
//        @Qualifier("lisEntityManagerFactory") emf: EntityManagerFactory
//    ): PlatformTransactionManager {
//        return JpaTransactionManager(emf)
//    }
//}
//
//@Configuration
//@EnableJpaRepositories(
//    basePackages = ["vn.vld.business.hms"],
//    entityManagerFactoryRef = "lisEntityManagerFactory",
//    transactionManagerRef = "lisTransactionManager"
//)
//class HmsJPAConfig {
//    @Bean
//    fun hmsEntityManagerFactory(
//        builder: EntityManagerFactoryBuilder,
//        @Qualifier("hmsDataSource") ds: DataSource?
//    ): LocalContainerEntityManagerFactoryBean {
//        return builder
//            .dataSource(ds)
//            .packages("vn.vld.entity.hms")
//            .persistenceUnit("hms")
//            .build()
//    }
//
//    @Bean
//    fun hmsTransactionManager(
//        @Qualifier("systemEntityManagerFactory") emf: EntityManagerFactory
//    ): PlatformTransactionManager {
//        return JpaTransactionManager(emf)
//    }
//
//}
//
//
//@Configuration
//@EnableJpaRepositories(
//    basePackages = ["vn.vld.business.system"],
//    entityManagerFactoryRef = "lisEntityManagerFactory",
//    transactionManagerRef = "lisTransactionManager"
//)
//class SystemJPAConfig {
//    @Bean
//    fun systemEntityManagerFactory(
//        builder: EntityManagerFactoryBuilder,
//        @Qualifier("systemDataSource") ds: DataSource?
//    ): LocalContainerEntityManagerFactoryBean {
//        return builder
//            .dataSource(ds)
//            .packages("vn.vld.entity.system")
//            .persistenceUnit("system")
//            .build()
//    }
//
//    @Bean
//    fun systemTransactionManager(
//        @Qualifier("systemEntityManagerFactory") emf: EntityManagerFactory
//    ): PlatformTransactionManager {
//        return JpaTransactionManager(emf)
//    }
//
//}