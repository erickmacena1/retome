plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.detekt) apply false
}

fun caminhoWindows(caminho: java.io.File): String? {
    try {
        val processo = ProcessBuilder("wslpath", "-w", caminho.absolutePath)
            .redirectErrorStream(true)
            .start()
        val saida = processo.inputStream.bufferedReader().use { it.readText() }.trim()
        if (processo.waitFor() == 0 && saida.isNotEmpty()) return saida
    } catch (_: Exception) {
        // segue para o fallback do WSL
    }
    val distro = System.getenv("WSL_DISTRO_NAME") ?: return null
    return "\\\\wsl.localhost\\$distro" + caminho.absolutePath.replace("/", "\\")
}

val apkDebug = layout.projectDirectory.file("app/build/outputs/apk/debug/app-debug.apk").asFile
val abrirPasta = providers.gradleProperty("abrir").isPresent

tasks.register("apk") {
    group = "build"
    description = "Gera o APK de debug do app e imprime o caminho do arquivo e da pasta (WSL e Windows)."
    dependsOn(":app:assembleDebug")
    doLast {
        if (!apkDebug.isFile) {
            throw GradleException("APK não encontrado em ${apkDebug.absolutePath}")
        }
        val pasta = apkDebug.parentFile
        val apkWin = caminhoWindows(apkDebug)
        val pastaWin = caminhoWindows(pasta)

        println()
        println("APK gerado: ${apkDebug.absolutePath}")
        println("Pasta:      ${pasta.absolutePath}")
        if (apkWin != null && pastaWin != null) {
            println("APK (Windows):   $apkWin")
            println("Pasta (Windows): $pastaWin")
        }
        if (abrirPasta && pastaWin != null) {
            try {
                ProcessBuilder("explorer.exe", pastaWin).start()
            } catch (_: Exception) {
                // em ambiente sem Windows/Explorer apenas imprime os caminhos
            }
        }
    }
}
