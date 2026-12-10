plugins { id("com.android.application") }
android {
 namespace = "nz.phoneapp"
 compileSdk = 35
 ndkVersion = "27.2.12479018"
 defaultConfig {
  applicationId = "nz.phoneapp"
  minSdk = 26
  targetSdk = 34
  versionCode = 6
  versionName = "0.6"
  ndk { abiFilters += "arm64-v8a" }
 }
 externalNativeBuild { cmake { path = file("src/main/cpp/CMakeLists.txt"); version = "3.22.1" } }
}
