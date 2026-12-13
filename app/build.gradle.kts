import java.awt.image.BufferedImage
import java.awt.RenderingHints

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
  versionCode = 40
  versionName = "1.0.28"
  ndk { abiFilters += "arm64-v8a" }
 }
 externalNativeBuild { cmake { path = file("src/main/cpp/CMakeLists.txt"); version = "3.22.1" } }
}

dependencies { implementation("com.alphacephei:vosk-android:0.3.47"); implementation("net.java.dev.jna:jna:5.13.0@aar") }

// Pinned upstream Android runtime; fetched by the build, not committed as a binary.
val sherpaAar = layout.buildDirectory.file("voice-runtime/sherpa-onnx-1.12.20.aar")
val fetchSherpaRuntime = tasks.register("fetchSherpaRuntime") {
 inputs.property("archiveSha256", "e3905b1258b577d8d374db798618602ceaaff5805cbf9b356ab25267cd98144d")
 outputs.file(sherpaAar)
 doLast {
  val target = sherpaAar.get().asFile
  target.parentFile.mkdirs()
  val temp = File(target.parentFile, target.name + ".tmp")
  val connection = URI("https://github.com/k2-fsa/sherpa-onnx/releases/download/v1.12.20/sherpa-onnx-1.12.20.aar").toURL().openConnection()
  connection.connectTimeout = 30000
  connection.readTimeout = 120000
  connection.getInputStream().use { input -> temp.outputStream().use { out -> val buf = ByteArray(65536); var total = 0L; while (true) { val n = input.read(buf); if (n < 0) break; total += n; require(total <= 250L * 1024 * 1024) { "Sherpa archive too large" }; out.write(buf, 0, n) } } }
  require(sha256File(temp) == "e3905b1258b577d8d374db798618602ceaaff5805cbf9b356ab25267cd98144d") { "Sherpa checksum mismatch" }
  ZipFile(temp).use { zip -> require(zip.getEntry("jni/arm64-v8a/libsherpa-onnx-jni.so") != null) { "Missing ARM64 speech runtime" } }
  Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
 }
}
dependencies { implementation(files(sherpaAar).builtBy(fetchSherpaRuntime)); implementation("org.jetbrains.kotlin:kotlin-stdlib:2.1.20") }
tasks.named("preBuild") { dependsOn(fetchSherpaRuntime) }


 // Bundle offline phonemization data in the APK; no network needed at speech time.
val espeakAssets = layout.buildDirectory.dir("generated/espeak-assets")
val fetchEspeakData = tasks.register("fetchEspeakData") {
 inputs.property("archiveSha256", "bc4525eafe31b4e3f5e43aea495f3169e97dd2544f1bbfe95514ce8a61baee39")
 outputs.dir(espeakAssets)
 doLast {
  val root = espeakAssets.get().asFile
  val archive = File(temporaryDir, "espeak-ng-data.zip")
  val connection = URI("https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/espeak-ng-data.zip").toURL().openConnection()
  connection.connectTimeout = 30000
  connection.readTimeout = 120000
  connection.getInputStream().use { input -> archive.outputStream().use { out -> val buf = ByteArray(65536); var total = 0L; while (true) { val n = input.read(buf); if (n < 0) break; total += n; require(total <= 50L * 1024 * 1024) { "eSpeak archive too large" }; out.write(buf, 0, n) } } }
  require(sha256File(archive) == "bc4525eafe31b4e3f5e43aea495f3169e97dd2544f1bbfe95514ce8a61baee39") { "eSpeak checksum mismatch" }
  var expanded = 0L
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
    zip.getInputStream(entry).use { input -> target.outputStream().use { out -> val buf = ByteArray(65536); while (true) { val n = input.read(buf); if (n < 0) break; expanded += n; require(expanded <= 150L * 1024 * 1024) { "eSpeak expanded size exceeded" }; out.write(buf, 0, n) } } }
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
 val expected = "8305317337f5728df1523b63b5306cd355d1311dfa180ca9bc4d1bcf6e18681e"
 inputs.property("archiveSha256", expected)
 outputs.dir(brandingAssets)
 doLast {
  val archive = File(temporaryDir, "neon-r22.zip")
  val connection = URI("https://raw.githubusercontent.com/mathieupoissonemail-gif/PHONE-APP/cbb47a928ac3a0a1dd3e44cc8511e4deb06860b9/themes/Neon-Theme.zip").toURL().openConnection()
  connection.connectTimeout = 30000
  connection.readTimeout = 120000
  connection.getInputStream().use { input -> archive.outputStream().use { input.copyTo(it) } }
  val digest = MessageDigest.getInstance("SHA-256").digest(archive.readBytes()).joinToString("") { "%02x".format(it.toInt() and 255) }
  require(digest == expected) { "R22 branding archive checksum mismatch" }
  val target = File(brandingAssets.get().asFile, "sophie-title-r22.jpg")
  target.parentFile.mkdirs()
  ZipFile(archive).use { zip ->
   val entry = requireNotNull(zip.getEntry("branding/title-picture.jpg")) { "Missing approved title artwork" }
   zip.getInputStream(entry).use { input -> target.outputStream().use { input.copyTo(it) } }

  }
 }
}
android.sourceSets.getByName("main").assets.srcDir(brandingAssets)
tasks.named("preBuild") { dependsOn(fetchR22Branding) }

 // R26: generate launcher resource from checksum-pinned approved artwork.
val launcherRes = layout.buildDirectory.dir("generated/r26-launcher")
val generateLauncher = tasks.register("generateR26Launcher") {
 val source = rootProject.file("artwork/launcher/Sophie-V26-Launcher-Approved.png")
 inputs.file(source)
 outputs.dir(launcherRes)
 doLast {
  require(MessageDigest.getInstance("SHA-256").digest(source.readBytes()).joinToString("") { "%02x".format(it.toInt() and 255) } == "296bbe6ca6450a7b11be378cde3fc878c62377a86c9a5c5a1d27f6674465fee7")
  val image = javax.imageio.ImageIO.read(source)
  val side = minOf(image.width, image.height)
  val crop = image.getSubimage((image.width-side)/2, 0, side, side)
  val output = BufferedImage(192,192,BufferedImage.TYPE_INT_ARGB)
  val graphics = output.createGraphics()
  graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC)
  graphics.drawImage(crop,0,0,192,192,null)
  graphics.dispose()
  val target = File(launcherRes.get().asFile,"drawable-nodpi/sophie_launcher.png")
  target.parentFile.mkdirs()
  javax.imageio.ImageIO.write(output,"png",target)
 }
}
android.sourceSets.getByName("main").res.srcDir(launcherRes)
tasks.named("preBuild") { dependsOn(generateLauncher) }

 // Permanent R26 settings artwork, independent of themes.
val settingsArt = layout.buildDirectory.dir("generated/r26-settings")
val extractSettingsArt = tasks.register("extractR26SettingsArt") {
 val archive = rootProject.file("Sophie-V26-five-icons.zip")
 inputs.file(archive)
 outputs.dir(settingsArt)
 doLast {
  ZipFile(archive).use { zip ->
   for (name in listOf("brain","groq","voice","language","clear_brain")) {
    val filename = "icon_${name}.png"
    val entries = zip.entries().asSequence().filter { !it.isDirectory && it.name.substringAfterLast('/') == filename }.toList()
    require(entries.size == 1) { "Missing or duplicate settings artwork: $filename" }
    val target = File(settingsArt.get().asFile, "settings/$filename")
    target.parentFile.mkdirs()
    zip.getInputStream(entries.single()).use { input -> target.outputStream().use { input.copyTo(it) } }
    require(javax.imageio.ImageIO.read(target) != null) { "Invalid settings artwork: $filename" }
   }
  }
 }
}
android.sourceSets.getByName("main").assets.srcDir(settingsArt)
tasks.named("preBuild") { dependsOn(extractSettingsArt) }

fun sha256File(file: File): String {
 val digest = MessageDigest.getInstance("SHA-256")
 file.inputStream().use { input -> val buffer = ByteArray(65536); while(true) { val n = input.read(buffer); if(n < 0) break; digest.update(buffer,0,n) } }
 return digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
}
