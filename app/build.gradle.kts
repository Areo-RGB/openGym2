plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val web = rootProject.file("web")
val npm = if (System.getProperty("os.name").startsWith("Windows")) "npm.cmd" else "npm"
val installWeb by tasks.registering(Exec::class) {
    workingDir(web)
    inputs.files(web.resolve("package.json"), web.resolve("package-lock.json"))
    outputs.dir(web.resolve("node_modules"))
    commandLine(npm, "ci", "--no-audit", "--no-fund")
}
val buildWeb by tasks.registering(Exec::class) {
    dependsOn(installWeb)
    workingDir(web)
    inputs.files(fileTree(web) { exclude("node_modules/**", "dist/**") })
    outputs.dir(web.resolve("dist"))
    commandLine(npm, "run", "build")
}
val bundledAssets = layout.buildDirectory.dir("generated/webAssets")
val bundleWeb by tasks.registering(Sync::class) {
    dependsOn(buildWeb)
    from(web.resolve("dist"))
    into(bundledAssets)
}

android {
    namespace = "io.github.areorgb.opengym"
    compileSdk = 35
    defaultConfig {
        applicationId = "io.github.areorgb.opengym"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    sourceSets["main"].assets.srcDir(bundledAssets)
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
tasks.named("preBuild") { dependsOn(bundleWeb) }

dependencies {
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("androidx.webkit:webkit:1.13.0")
}
