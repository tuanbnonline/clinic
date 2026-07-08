plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}
rootProject.name = "smarthis"
include("eureka-server")            //8761 => 8999
include("gateway")                  //8888 => 8800
include("admin-service")            //8082 => 8810
include("outpatient-service")       // P2: library module của his-core
include("pharma-service")           //8010 => 8832
include("customer-service")         //8020 => 8843
include("payment-service")          // P2: library module của his-core
//include("schedule-service")       // P1: đã gộp vào admin-service
include("file-service")             // P1: library module của platform-service
include("lis-service")
include("log-service")              // P1: library module của platform-service
include("report-service")
include("auth-service")             // P1: library module của platform-service
//include("mobile-api-service")
include("paraclinical-service")      //8013
include("abac-service")             // P1: library module của platform-service
include("platform-service")         // P1: app hợp nhất auth + abac + file + log (:8900)
include("his-core")                 // P2: app hợp nhất outpatient + payment (:8000)
include("api-internal")             // P2: hợp đồng nội bộ giữa các module trong his-core

include("libraries:excel-util")
include("libraries:word-util")
include("libraries:audit-util")
include("libraries:utils")
include("libraries:minio")
include("libraries:core")
include("libraries:security")
include("libraries:saga")
include("libraries:mq-kafka")
include("libraries:cache-redis")

include("architecture-tests")   // hàng rào ranh giới module (P0 kế hoạch hợp nhất)

