plugins {
    `java-gradle-plugin`
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(21)
}

gradlePlugin {
    plugins {
        create("domesticJdkResolver") {
            id = "com.littleclicker.domestic-jdk-resolver"
            implementationClass = "com.example.littleclicker.gradle.DomesticJdkResolverPlugin"
        }
    }
}
