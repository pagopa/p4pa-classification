import org.openapitools.generator.gradle.plugin.tasks.GenerateTask
import java.util.*
import com.github.jk1.license.render.*
import com.github.jk1.license.filter.*
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent

plugins {
  java
  id("org.springframework.boot") version "4.2.0"
  id("io.spring.dependency-management") version "1.1.7"
  jacoco
  id("org.sonarqube") version "7.6.0.18749"
  id("org.openapi.generator") version "7.28.0"
  id("org.ajoberstar.grgit") version "5.3.3"
  id("com.gorylenko.gradle-git-properties") version "4.0.2"
  id("com.intershop.gradle.jaxb") version "9.0.0"
  id("com.github.jk1.dependency-license-report") version "3.1.6"
}

group = "it.gov.pagopa.payhub"
version = "0.0.1"
description = "p4pa-classification"

java {
  toolchain {
    languageVersion = JavaLanguageVersion.of(21)
  }
}

tasks.withType<JavaCompile>().configureEach {
  options.encoding = "UTF-8"
  options.compilerArgs.addAll(listOf("-Xlint:unchecked", "-Xmaxwarns", "-1", "-Xlint:deprecation"))
}

configurations {
  compileOnly {
    extendsFrom(configurations.annotationProcessor.get())
  }
  compileClasspath {
    resolutionStrategy.activateDependencyLocking()
  }
  runtimeClasspath {
    resolutionStrategy.activateDependencyLocking()
  }
}

licenseReport {
  renderers =
    arrayOf(XmlReportRenderer("third-party-libs.xml", "Back-End Libraries"))
  outputDir = "$projectDir/dependency-licenses"
  filters = arrayOf(SpdxLicenseBundleNormalizer())
}
tasks.dependencies {
  finalizedBy(tasks.generateLicenseReport)
}

repositories {
  mavenCentral()
}

val springDocOpenApiVersion = "3.3.0"
val openApiToolsVersion = "0.2.13"
val bouncycastleVersion = "1.87"
val micrometerOtelBridgeVersion = "1.8.0"
val micrometerPrometheusVersion = "1.18.0"
val caffeineVersion = "3.3.1"
val httpClientVersion = "5.6.6"
val httpCoreVersion = "5.5.1"
val kafkaAppender = "0.2.0-RC2"
val kafkaClientVersion = "4.4.0"
val postgresJdbcVersion = "42.7.15"
val activationVersion = "2.1.4"
val jaxbVersion = "4.0.10"
val jaxbApiVersion = "4.0.6"
val jaxbPluginAnnotateVersion = "4.0.16"
val slf4jSimpleVersion = "2.0.20"
val xmlSchemaVersion = "2.3.3"
val podamVersion = "8.0.2.RELEASE"
val rhinoScriptVersion = "1.9.3"
val springWolfAsyncApiVersion = "3.0.0"
val springWolfUiAsyncApiVersion = "3.0.0"

// Downgrading in order to handle List of enums in SpringDataRest exposed queries (see https://github.com/spring-projects/spring-data-commons/issues/3502)
val hibernateCoreVersion = "7.1.18.Final"

val springCloudDepsVersion = "2026.0.0"

// CVE Security dependencies
val snappyJavaVersion = "1.1.10.9"
val lz4JavaVersion = "1.11.4"

dependencyManagement {
  imports {
    mavenBom("org.springframework.cloud:spring-cloud-dependencies:$springCloudDepsVersion")
  }
}

dependencies {
  implementation("org.springframework.boot:spring-boot-starter-webmvc")
  implementation("org.springframework.boot:spring-boot-starter-opentelemetry")
  implementation("org.springframework.boot:spring-boot-starter-validation")
  implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
  implementation("org.springframework.boot:spring-boot-starter-actuator")
  implementation("org.springframework.boot:spring-boot-starter-hateoas")
  implementation("org.springframework.boot:spring-boot-starter-data-rest")
  implementation("org.hibernate.orm:hibernate-core:$hibernateCoreVersion")
  implementation("org.springframework.boot:spring-boot-starter-cache")
  implementation("com.github.ben-manes.caffeine:caffeine:$caffeineVersion")
  implementation("org.springframework.boot:spring-boot-starter-data-jpa") {
    exclude(group = "org.glassfish.jaxb", module = "jaxb-core")
  }
  implementation("org.springframework.cloud:spring-cloud-starter-stream-kafka") {
    exclude(group = "org.apache.kafka", module = "kafka-clients")
  }
  implementation("io.github.springwolf:springwolf-kafka:$springWolfAsyncApiVersion") {
    exclude(group = "org.springframework.boot", module = "spring-boot-dependencies")
    exclude(group = "org.apache.kafka", module = "kafka-clients")
  }
  implementation("io.github.springwolf:springwolf-ui:$springWolfUiAsyncApiVersion")
  implementation("io.github.springwolf:springwolf-web:$springWolfUiAsyncApiVersion")
  implementation("io.github.springwolf:springwolf-cloud-stream:$springWolfAsyncApiVersion")
  implementation("com.github.danielwegener:logback-kafka-appender:$kafkaAppender") {
    exclude(group = "org.apache.kafka", module = "kafka-clients")
  }
  implementation("org.apache.kafka:kafka-clients:$kafkaClientVersion") {
    exclude(group = "org.xerial.snappy", module = "snappy-java")
      exclude(group = "at.yawk.lz4", module = "lz4-java")
  }
  implementation("io.micrometer:micrometer-tracing-bridge-otel:$micrometerOtelBridgeVersion")
  implementation("io.micrometer:micrometer-registry-prometheus:$micrometerPrometheusVersion")
  implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:$springDocOpenApiVersion")
  implementation("org.openapitools:jackson-databind-nullable:$openApiToolsVersion")
  implementation("org.bouncycastle:bcprov-jdk18on:$bouncycastleVersion")
  implementation("org.postgresql:postgresql:$postgresJdbcVersion")
  implementation("org.apache.httpcomponents.client5:httpclient5:$httpClientVersion")
  implementation("org.apache.httpcomponents.core5:httpcore5-h2:$httpCoreVersion")
  implementation("org.apache.httpcomponents.core5:httpcore5:$httpCoreVersion")
  implementation("org.apache.ws.xmlschema:xmlschema-core:$xmlSchemaVersion")

  implementation("org.mozilla:rhino-engine:$rhinoScriptVersion")

  // CVE Security dependencies
  implementation("org.xerial.snappy:snappy-java:$snappyJavaVersion")
  implementation("at.yawk.lz4:lz4-java:$lz4JavaVersion")

  //jaxb
  runtimeOnly("org.glassfish.jaxb:jaxb-runtime:$jaxbVersion")
  jaxb("org.glassfish.jaxb:jaxb-runtime:$jaxbVersion")
  jaxb("com.sun.xml.bind:jaxb-xjc:$jaxbVersion")
  jaxb("com.sun.xml.bind:jaxb-jxc:$jaxbVersion")
  jaxb("com.sun.xml.bind:jaxb-core:$jaxbVersion")
  jaxb("jakarta.xml.bind:jakarta.xml.bind-api:$jaxbApiVersion")
  jaxb("jakarta.activation:jakarta.activation-api:$activationVersion")
  jaxbext("org.jvnet.jaxb:jaxb-plugin-annotate:$jaxbPluginAnnotateVersion")
  jaxbext("org.slf4j:slf4j-simple:$slf4jSimpleVersion") // see https://github.com/IntershopCommunicationsAG/jaxb-gradle-plugin/issues/37

  compileOnly("org.projectlombok:lombok")
  annotationProcessor("org.projectlombok:lombok")
  testAnnotationProcessor("org.projectlombok:lombok")

  //	Testing
  testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
  testImplementation("org.springframework.boot:spring-boot-starter-security-test")
  testImplementation("org.mockito:mockito-core")
  testImplementation("org.projectlombok:lombok")
  testImplementation("com.h2database:h2")
  testImplementation("uk.co.jemos.podam:podam:$podamVersion")

}

tasks.withType<Test> {
  useJUnitPlatform()
  finalizedBy(tasks.jacocoTestReport)
}

val mockitoAgent = configurations.create("mockitoAgent")
dependencies {
  mockitoAgent("org.mockito:mockito-core") { isTransitive = false }
}
tasks {
  jar {
    from("${rootProject.projectDir}") {
      include("LICENSE.md")
      into("META-INF")
    }
  }
  test {
    jvmArgs("-javaagent:${mockitoAgent.asPath}")
    testLogging.events = setOf(TestLogEvent.FAILED)
    testLogging.exceptionFormat = TestExceptionFormat.FULL
  }
}

tasks.jacocoTestReport {
  dependsOn(tasks.test)
  reports {
    xml.required = true
  }
}

val projectInfo = mapOf(
  "artifactId" to project.name,
  "version" to project.version
)

configure<SourceSetContainer> {
  named("main") {
    java.srcDir("$projectDir/build/generated/src/main/java")
  }
}

springBoot {
  buildInfo()
  mainClass.value("it.gov.pagopa.pu.classification.ClassificationApplication")
}

tasks.named<com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask>("dependencyUpdates") {
  revision = "release"
  outputFormatter = "json"
  checkForGradleUpdate = false
  checkEmbeddedKotlin = false
  rejectPreReleases = true
}

tasks {
  val processResources by getting(ProcessResources::class) {
    filesMatching("**/application.yml") {
      expand(projectInfo)
    }
  }
  processResources.dependsOn("dependenciesBuild")
}


jaxb {
  javaGen {
    register("Assessment") {
      extension = true
      args = listOf("-xmlschema")
      outputDir = file("$projectDir/build/generated/jaxb/java")
      schema = file("src/main/resources/xsd/PagInf_Dovuti_Pagati_6_2_0.xsd")
      bindings = layout.files("$rootDir/src/main/resources/xsd/bindings.xjb")
    }
    register("bilancioDefault") {
      extension = true
      args = listOf("-xmlschema")
      outputDir = file("$projectDir/build/generated/jaxb/java")
      schema = file("src/main/resources/xsd/bilancioDefault.xsd")
      bindings =
        layout.files("$rootDir/src/main/resources/xsd/bindings-bilancioDefault.xjb")
    }
  }
}

tasks.compileJava {
  dependsOn("dependenciesBuild")
}

tasks.register("dependenciesBuild") {
  group = "AutomaticallyGeneratedCode"
  description = "grouping all together automatically generate code tasks"

  dependsOn(
    "openApiGenerate",
    "openApiGenerateDEBTPOSITIONS",
    "openApiGeneratePROCESSEXECUTION",
    "openApiGenerateORGANIZATION",
    "openApiGenerateWORKFLOWHUB",
    "jaxbJavaGenAssessment"
  )
}

openApiGenerate {
  generatorName.set("spring")
  inputSpec.set("$rootDir/openapi/p4pa-classification.openapi.yaml")
  outputDir.set("$projectDir/build/generated")
  apiPackage.set("it.gov.pagopa.pu.classification.controller.generated")
  modelPackage.set("it.gov.pagopa.pu.classification.dto.generated")
  typeMappings.set(
    mapOf(
      "Treasury" to "it.gov.pagopa.pu.classification.model.Treasury",
      "PaymentsReporting" to "it.gov.pagopa.pu.classification.model.PaymentsReporting",
      "Classification" to "it.gov.pagopa.pu.classification.model.Classification",
      "ClassificationView" to "it.gov.pagopa.pu.classification.dto.ClassificationViewDTO",
      "Assessments" to "it.gov.pagopa.pu.classification.model.Assessments",
      "PaymentNotificationDTO" to "it.gov.pagopa.pu.classification.dto.PaymentNotificationDTO",
      "PersonDTO" to "it.gov.pagopa.pu.debtpositions.dto.generated.PersonDTO",
      "FullClassificationView" to "it.gov.pagopa.pu.classification.dto.FullClassificationViewDTO",
      "ClassificationsEnum" to "it.gov.pagopa.pu.classification.enums.ClassificationsEnum",
      "TreasuredClassificationDTO" to "it.gov.pagopa.pu.classification.model.view.TreasuredClassificationView",
      "ClassificationDetailViewDTO" to "it.gov.pagopa.pu.classification.dto.ClassificationDetailViewDTO",
      "AssessmentsStatusEnum" to "it.gov.pagopa.pu.classification.enums.AssessmentStatus",
      "DebtPositionDTO" to "it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionDTO",
      "AssessmentsRegistry" to "it.gov.pagopa.pu.classification.model.AssessmentsRegistry",
      "AssessmentsDetail" to "it.gov.pagopa.pu.classification.model.AssessmentsDetail",
      "ClassificationPaidInstallmentsView" to "it.gov.pagopa.pu.classification.model.view.classification.ClassificationPaidInstallmentsView"
    )
  )
  configOptions.set(
    mapOf(
      "generateJsonIncludeAnnotations" to "true",
      "generateJsonSetterNullsAnnotations" to "false",
      "dateLibrary" to "java8",
      "requestMappingMode" to "api_interface",
      "useSpringBoot4" to "true",
      "useJspecify" to "true",
      "useJackson3" to "true",
      "interfaceOnly" to "true",
      "useTags" to "true",
      "useBeanValidation" to "true",
      "generateConstructorWithAllArgs" to "true",
      "generatedConstructorWithRequiredArgs" to "true",
      "enumPropertyNaming" to "original",
      "additionalModelTypeAnnotations" to "@lombok.SuperBuilder(toBuilder = true)"
    )
  )
}

var targetEnv = when (Objects.requireNonNullElse(
  System.getProperty("targetBranch"),
  grgit.branch.current().name
)) {
  "uat" -> "uat"
  "main" -> "main"
  else -> "develop"
}

tasks.register<GenerateTask>("openApiGenerateDEBTPOSITIONS") {
  group = "AutomaticallyGeneratedCode"
  description = "openapi"

  generatorName.set("java")
  remoteInputSpec.set("https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/openapi/$targetEnv/internal/p4pa-debt-positions.generated.openapi.json")
  outputDir.set("$projectDir/build/generated")
  invokerPackage.set("it.gov.pagopa.pu.debtpositions.generated")
  apiPackage.set("it.gov.pagopa.pu.debtpositions.client.generated")
  modelPackage.set("it.gov.pagopa.pu.debtpositions.dto.generated")
  typeMappings.set(mapOf("LocalDateTime" to "java.time.LocalDateTime"))
  configOptions.set(
    mapOf(
      "swaggerAnnotations" to "false",
      "openApiNullable" to "false",
      "dateLibrary" to "java8",
      "serializableModel" to "true",
      "useSpringBoot4" to "true",
      "useJspecify" to "true",
      "useJackson3" to "true",
      "useJakartaEe" to "true",
      "useOneOfInterfaces" to "true",
      "useBeanValidation" to "true",
      "serializationLibrary" to "jackson",
      "generateSupportingFiles" to "true",
      "generateConstructorWithAllArgs" to "true",
      "generatedConstructorWithRequiredArgs" to "true",
      "enumPropertyNaming" to "original",
      "additionalModelTypeAnnotations" to "@lombok.SuperBuilder(toBuilder = true)"
    )
  )
  library.set("resttemplate")

  workerIsolation.set("process")
}


tasks.register<GenerateTask>("openApiGeneratePROCESSEXECUTION") {
  group = "openapi"
  description = "description"

  generatorName.set("java")
  remoteInputSpec.set("https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/openapi/$targetEnv/internal/p4pa-process-executions.generated.openapi.json")
  outputDir.set("$projectDir/build/generated")
  invokerPackage.set("it.gov.pagopa.pu.processexecutions.generated")
  apiPackage.set("it.gov.pagopa.pu.processexecutions.client.generated")
  modelPackage.set("it.gov.pagopa.pu.processexecutions.dto.generated")
  typeMappings.set(
    mapOf(
      "LocalDateTime" to "java.time.LocalDateTime"
    )
  )
  configOptions.set(
    mapOf(
      "swaggerAnnotations" to "false",
      "openApiNullable" to "false",
      "dateLibrary" to "java8",
      "serializableModel" to "true",
      "useSpringBoot4" to "true",
      "useJspecify" to "true",
      "useJackson3" to "true",
      "useJakartaEe" to "true",
      "useOneOfInterfaces" to "true",
      "useBeanValidation" to "true",
      "serializationLibrary" to "jackson",
      "generateSupportingFiles" to "true",
      "generateConstructorWithAllArgs" to "true",
      "generatedConstructorWithRequiredArgs" to "true",
      "enumPropertyNaming" to "original",
      "additionalModelTypeAnnotations" to "@lombok.SuperBuilder(toBuilder = true)"
    )
  )
  library.set("resttemplate")

  workerIsolation.set("process")
}

tasks.register<GenerateTask>("openApiGenerateORGANIZATION") {
  group = "AutomaticallyGeneratedCode"
  description = "openapi"

  generatorName.set("java")
  remoteInputSpec.set("https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/openapi/$targetEnv/internal/p4pa-organization.generated.openapi.json")
  outputDir.set("$projectDir/build/generated")
  invokerPackage.set("it.gov.pagopa.pu.organization.generated")
  apiPackage.set("it.gov.pagopa.pu.organization.client.generated")
  modelPackage.set("it.gov.pagopa.pu.organization.dto.generated")
  configOptions.set(
    mapOf(
      "swaggerAnnotations" to "false",
      "openApiNullable" to "false",
      "dateLibrary" to "java8",
      "serializableModel" to "true",
      "useSpringBoot4" to "true",
      "useJspecify" to "true",
      "useJackson3" to "true",
      "useJakartaEe" to "true",
      "useOneOfInterfaces" to "true",
      "useBeanValidation" to "true",
      "serializationLibrary" to "jackson",
      "generateSupportingFiles" to "true",
      "generateConstructorWithAllArgs" to "true",
      "generatedConstructorWithRequiredArgs" to "true",
      "enumPropertyNaming" to "original",
      "additionalModelTypeAnnotations" to "@lombok.SuperBuilder(toBuilder = true)"
    )
  )
  library.set("resttemplate")

  workerIsolation.set("process")
}

tasks.register<GenerateTask>("openApiGenerateWORKFLOWHUB") {
  group = "AutomaticallyGeneratedCode"
  description = "openapi"

  generatorName.set("java")
  remoteInputSpec.set("https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/openapi/$targetEnv/internal/p4pa-workflow-hub.generated.openapi.json")
  outputDir.set("$projectDir/build/generated")
  invokerPackage.set("it.gov.pagopa.pu.workflowhub.generated")
  apiPackage.set("it.gov.pagopa.pu.workflowhub.client.generated")
  modelPackage.set("it.gov.pagopa.pu.workflowhub.dto.generated")
  configOptions.set(
    mapOf(
      "swaggerAnnotations" to "false",
      "openApiNullable" to "false",
      "dateLibrary" to "java8",
      "serializableModel" to "true",
      "useSpringBoot4" to "true",
      "useJspecify" to "true",
      "useJackson3" to "true",
      "useJakartaEe" to "true",
      "useOneOfInterfaces" to "true",
      "useBeanValidation" to "true",
      "serializationLibrary" to "jackson",
      "generateSupportingFiles" to "true",
      "generateConstructorWithAllArgs" to "true",
      "generatedConstructorWithRequiredArgs" to "true",
      "enumPropertyNaming" to "original",
      "additionalModelTypeAnnotations" to "@lombok.SuperBuilder(toBuilder = true)"
    )
  )
  library.set("resttemplate")

  workerIsolation.set("process")
}
