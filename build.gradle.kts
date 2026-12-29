plugins {
    java
    eclipse // VS Code (Java 拡張) がプロジェクトを読み込むときに使う
    id("org.springframework.boot") version "4.2.1"
    id("org.openapi.generator") version "7.28.0"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    runtimeOnly("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("com.tngtech.archunit:archunit-junit6:1.5.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// openapi/openapi.yaml (api-spec から同期される) から API インターフェースと DTO を生成する
val openApiOutput = layout.buildDirectory.dir("generated/openapi")

openApiGenerate {
    generatorName = "spring"
    inputSpec = layout.projectDirectory.file("openapi/openapi.yaml")
    outputDir = openApiOutput
    apiPackage = "com.example.taskmanagement.api"
    modelPackage = "com.example.taskmanagement.api.model"
    // API とモデルだけを生成する (ApiUtil は生成された API が使う補助クラス)
    globalProperties = mapOf(
        "apis" to "",
        "models" to "",
        "supportingFiles" to "ApiUtil.java",
        "apiDocs" to "false",
        "modelDocs" to "false",
    )
    configOptions = mapOf(
        "useSpringBoot4" to "true",
        "useJackson3" to "true",
        "interfaceOnly" to "true", // Controller は自分で実装する
        "useTags" to "true", // tag 単位 (UsersApi / TasksApi) で生成
        "skipDefaultInterface" to "false", // 未実装のエンドポイントは 501 を返す
        "openApiNullable" to "false",
        "documentationProvider" to "none",
        "annotationLibrary" to "none",
        "hideGenerationTimestamp" to "true",
        // null の扱いは application.yaml の spring.jackson で決める
        "generateJsonIncludeAnnotations" to "false",
        "generateJsonSetterNullsAnnotations" to "false",
    )
    // DTO のクラス名の末尾に Dto を付ける (User → UserDto)
    modelNameSuffix = "Dto"
}

tasks.openApiGenerate {
    // openapi.yaml から消えた API やモデルの古いファイルを残さない
    cleanupOutput = true
}

sourceSets.main {
    java.srcDir(files(openApiOutput.map { it.dir("src/main/java") }).builtBy(tasks.openApiGenerate))
}

eclipse {
    // IDE の読み込み時にもコードを生成する
    synchronizationTasks(tasks.openApiGenerate)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
}
