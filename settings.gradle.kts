plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}
rootProject.name = "smarthis"
include("file-service")
include("admin-service")
include("outpatient-service")
include("lis-service")
include("pharma-service")
include("gateway")
include("eureka-server")
include("customer-service")
include("payment-service")
include("schedule-service")
include("auth-service")
include("mobile-api-service")

include("libraries:excel-util")
include("libraries:utils")
include("libraries:minio")
include("libraries:core")
