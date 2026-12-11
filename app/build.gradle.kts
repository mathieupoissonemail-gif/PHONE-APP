import java.io.File
import java.net.URI
import java.util.zip.ZipFile
import java.nio.file.Files
import java.nio.file.StandardCopyOption
plugins { id("com.android.application") }
android {
 namespace = "nz.phoneapp"
 compileSdk = 35
 ndkVersion = "27.2.12479018"
 defaultConfig {
  applicationId = "nz.phoneapp"
  minSdk = 26
  targetSdk = 34
  versionCode = 28
  versionName = "1.0.17"
  ndk { abiFilters += "arm64-v8a" }
 }
 externalNativeBuild { cmake { path = file("src/main/cpp/CMakeLists.txt"); version = "3.22.1" } }
}

dependencies { implementation("com.alphacephei:vosk-android:0.3.47"); implementation("net.java.dev.jna:jna:5.13.0@aar") }

// Pinned upstream Android runtime; fetched by the build, not committed as a binary.
val sherpaAar = layout.buildDirectory.file("voice-runtime/sherpa-onnx-1.12.20.aar")
val fetchSherpaRuntime = tasks.register("fetchSherpaRuntime") {
 outputs.file(sherpaAar)
 doLast {
  val target = sherpaAar.get().asFile
  target.parentFile.mkdirs()
  val temp = File(target.parentFile, target.name + ".tmp")
  val connection = URI("https://github.com/k2-fsa/sherpa-onnx/releases/download/v1.12.20/sherpa-onnx-1.12.20.aar").toURL().openConnection()
  connection.connectTimeout = 30000
  connection.readTimeout = 120000
  connection.getInputStream().use { input -> temp.outputStream().use { input.copyTo(it) } }
  ZipFile(temp).use { zip -> require(zip.getEntry("jni/arm64-v8a/libsherpa-onnx-jni.so") != null) { "Missing ARM64 speech runtime" } }
  Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
 }
}
dependencies { implementation(files(sherpaAar).builtBy(fetchSherpaRuntime)) }
tasks.named("preBuild") { dependsOn(fetchSherpaRuntime) }
