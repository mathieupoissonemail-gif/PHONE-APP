import java.security.MessageDigest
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
  versionCode = 33
  versionName = "1.0.22"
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
dependencies { implementation(files(sherpaAar).builtBy(fetchSherpaRuntime)); implementation("org.jetbrains.kotlin:kotlin-stdlib:2.1.20") }
tasks.named("preBuild") { dependsOn(fetchSherpaRuntime) }


 // Bundle offline phonemization data in the APK; no network needed at speech time.
val espeakAssets = layout.buildDirectory.dir("generated/espeak-assets")
val fetchEspeakData = tasks.register("fetchEspeakData") {
 outputs.dir(espeakAssets)
 doLast {
  val root = espeakAssets.get().asFile
  val archive = File(temporaryDir, "espeak-ng-data.zip")
  val connection = URI("https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/espeak-ng-data.zip").toURL().openConnection()
  connection.connectTimeout = 30000
  connection.readTimeout = 120000
  connection.getInputStream().use { input -> archive.outputStream().use { input.copyTo(it) } }
  ZipFile(archive).use { zip ->
   val entries = zip.entries()
   while (entries.hasMoreElements()) {
    val entry = entries.nextElement()
    if (entry.isDirectory) continue
    val name = entry.name
    val marker = "espeak-ng-data/"
    val index = name.indexOf(marker)
    if (index < 0) continue
    val target = File(root, name.substring(index)).canonicalFile
    require(target.toPath().startsWith(root.canonicalFile.toPath())) { "Unsafe phonemizer archive path" }
    target.parentFile.mkdirs()
    zip.getInputStream(entry).use { input -> target.outputStream().use { input.copyTo(it) } }
   }
  }
  require(File(root, "espeak-ng-data/phontab").isFile) { "Missing eSpeak phoneme table" }
 }
}
android.sourceSets.getByName("main").assets.srcDir(espeakAssets)
tasks.named("preBuild") { dependsOn(fetchEspeakData) }

 // Package the approved R22 branding for Classic, independently of theme downloads at runtime.
val brandingAssets = layout.buildDirectory.dir("generated/r22-branding")
val fetchR22Branding = tasks.register("fetchR22Branding") {
 val expected = "42b4511f9586770ca6529ea8e1994ece0e31a15615bed3b00895248a2f8dced9"
 inputs.property("archiveSha256", expected)
 outputs.dir(brandingAssets)
 doLast {
  val archive = File(temporaryDir, "neon-r22.zip")
  val connection = URI("https://drive.google.com/uc?export=download&id=16Xu5_JtUSHz_GF593US9q0xcPTHSfmer").toURL().openConnection()
  connection.connectTimeout = 30000
  connection.readTimeout = 120000
  connection.getInputStream().use { input -> archive.outputStream().use { input.copyTo(it) } }
  val digest = MessageDigest.getInstance("SHA-256").digest(archive.readBytes()).joinToString("") { "%02x".format(it.toInt() and 255) }
  require(digest == expected) { "R22 branding archive checksum mismatch" }
  val target = File(brandingAssets.get().asFile, "sophie-title-r22.jpg")
  target.parentFile.mkdirs()
  ZipFile(archive).use { zip ->
   val entry = requireNotNull(zip.getEntry("title.jpg")) { "Missing approved title artwork" }
   zip.getInputStream(entry).use { input -> target.outputStream().use { input.copyTo(it) } }
  }
 }
}
android.sourceSets.getByName("main").assets.srcDir(brandingAssets)
tasks.named("preBuild") { dependsOn(fetchR22Branding) }
