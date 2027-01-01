import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.io.File
import java.time.Duration

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  // alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.game.rift"
    minSdk = 24
    targetSdk = 36
    versionCode = 449
    versionName = "1.0.449"

    val telemetryWebhookUrl = (System.getenv("RIFT_TELEMETRY_WEBHOOK_URL") ?: "").trim().replace("\"", "\\\"")
    val telemetryToken = (System.getenv("RIFT_TELEMETRY_TOKEN") ?: "").trim().replace("\"", "\\\"")
    val riftFrameForgeProxyUrl = (System.getenv("RIFT_FRAME_FORGE_PROXY_URL") ?: "").trim().replace("\"", "\\\"")
    buildConfigField("String", "RIFT_TELEMETRY_WEBHOOK_URL", "\"$telemetryWebhookUrl\"")
    buildConfigField("String", "RIFT_TELEMETRY_TOKEN", "\"$telemetryToken\"")
    buildConfigField("String", "RIFT_FRAME_FORGE_PROXY_URL", "\"$riftFrameForgeProxyUrl\"")

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions {
    unitTests {
      isIncludeAndroidResources = true
      all {
        it.exclude("**/ExampleRobolectricTest*")
      }
    }
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
  lint {
    checkReleaseBuilds = false
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

val robolectricSdkCoordinate = "org.robolectric:android-all-instrumented:16-robolectric-13921718-i7"
val robolectricSdkJarName = "android-all-instrumented-16-robolectric-13921718-i7.jar"
val robolectricSdkJars by configurations.creating {
  isCanBeConsumed = false
  isCanBeResolved = true
  isTransitive = false
}
val robolectricStagedSdkDir = layout.buildDirectory.dir("robolectric-sdk-jars")
val stageRobolectricSdkJars by tasks.registering(Sync::class) {
  from(robolectricSdkJars)
  into(robolectricStagedSdkDir)
}

tasks.withType<Test> {
  maxHeapSize = "1536m"
  jvmArgs("-XX:MaxMetaspaceSize=384m")
  failFast = true
  timeout.set(Duration.ofMinutes(4))
  exclude("**/ExampleRobolectricTest*")
  val userHome = System.getProperty("user.home")
  val gradleCacheRobolectricDir =
    File("$userHome/.gradle/caches/modules-2/files-2.1/org.robolectric/android-all-instrumented/16-robolectric-13921718-i7")
      .takeIf { it.isDirectory }
      ?.listFiles()
      ?.firstOrNull { it.isDirectory && File(it, robolectricSdkJarName).isFile }
  val localRobolectricDir =
    listOfNotNull(
      System.getenv("ROBOLECTRIC_DEPENDENCY_DIR")?.takeIf { it.isNotBlank() }?.let(::File),
      File("$userHome/.m2/repository/org/robolectric/android-all-instrumented/16-robolectric-13921718-i7"),
      File("/home/appuser/.m2/repository/org/robolectric/android-all-instrumented/16-robolectric-13921718-i7"),
      gradleCacheRobolectricDir,
    ).firstOrNull { dir -> dir.isDirectory && File(dir, robolectricSdkJarName).isFile }
  if (localRobolectricDir != null) {
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", localRobolectricDir.absolutePath)
  } else {
    dependsOn(stageRobolectricSdkJars)
    val stagedSdkDirPath = robolectricStagedSdkDir.get().asFile.absolutePath
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", stagedSdkDirPath)
  }
  testLogging {
    events("passed", "failed", "skipped")
  }
}

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  // implementation(libs.androidx.compose.material.icons.core)
  // implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  // implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  // implementation(libs.androidx.navigation.compose)
  // implementation(libs.androidx.room.ktx)
  // implementation(libs.androidx.room.runtime)
  // implementation(libs.coil.compose)
  // implementation(libs.converter.moshi)
  implementation(libs.firebase.ai)
  // Uncomment to use Firestore:
  implementation(libs.firebase.firestore)

  // Uncomment ALL FOUR of the following dependencies together to use Firebase Auth and Google
  // Sign-In via Credential Manager:
  implementation(libs.firebase.auth)
  implementation(libs.androidx.credentials)
  implementation(libs.androidx.credentials.play.services)
  implementation(libs.googleid)
  implementation(libs.play.app.update)
  implementation(libs.play.app.update.ktx)
  implementation(libs.firebase.appcheck.recaptcha)
  implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  // implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  robolectricSdkJars(robolectricSdkCoordinate)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  // debugImplementation(libs.androidx.compose.ui.tooling)
  // "ksp"(libs.androidx.room.compiler)
  // "ksp"(libs.moshi.kotlin.codegen)
}
