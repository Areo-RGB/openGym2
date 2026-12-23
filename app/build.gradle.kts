plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val web = rootProject.file("web")
val npm = if (System.getProperty("os.name").startsWith("Windows")) "npm.cmd" else "npm"
val installWeb by tasks.registering(Exec::class) {
    workingDir(web)
    val lock = web.resolve("package-lock.json")
    inputs.files(web.resolve("package.json"), lock)
    outputs.dir(web.resolve("node_modules"))
    val flags = listOf("--include=dev", "--no-audit", "--no-fund")
    if (lock.isFile && lock.length() > 0) {
        commandLine(listOf(npm, "--prefix", web.absolutePath, "ci") + flags)
    } else {
        // Some project imports omit npm lockfiles. Keep generated files out of the source tree.
        doFirst { logger.warn("Missing web/package-lock.json. Installing from package.json.") }
        commandLine(listOf(npm, "--prefix", web.absolutePath, "install", "--package-lock=false") + flags)
    }
}
val buildWeb by tasks.registering(Exec::class) {
    dependsOn(installWeb)
    workingDir(web)
    inputs.files(fileTree(web) { exclude("node_modules/**", "dist/**") })
    outputs.dir(web.resolve("dist"))
    commandLine(npm, "--prefix", web.absolutePath, "run", "build")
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
