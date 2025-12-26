plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}
rootProject.name = "smarthis"
include("eureka-server")            //8761 => 8999
include("gateway")                  //8888 => 8800
include("admin-service")            //8082 => 8810
include("outpatient-service")       //8000 => 8821
include("pharma-service")           //8010 => 8832
include("customer-service")         //8020 => 8843
include("payment-service")          //8012 => 8854
include("schedule-service")         //8087 => 8865
include("file-service")             //8085 => 8876
include("lis-service")
include("log-service")
include("report-service")
include("gateway")
include("auth-service")
//include("mobile-api-service")
include("paraclinical-service")      //8013
include("abac-service")      //8015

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

