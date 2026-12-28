package com.erickmacena.retome

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ManifestoTest {
    private val manifesto = File("src/main/AndroidManifest.xml").readText()

    @Test
    fun `declara apenas permissoes necessarias`() {
        val permissoes =
            Regex("""<uses-permission\s+android:name="([^"]+)"""")
                .findAll(manifesto)
                .map { it.groupValues[1] }
                .toList()
        assertTrue(permissoes.contains("android.permission.POST_NOTIFICATIONS"))
        assertTrue(permissoes.contains("android.permission.PACKAGE_USAGE_STATS"))
        assertTrue(permissoes.contains("android.permission.FOREGROUND_SERVICE"))
        assertTrue(permissoes.contains("android.permission.FOREGROUND_SERVICE_SPECIAL_USE"))
        assertFalse(manifesto.contains("android.permission.INTERNET"))
        assertFalse(manifesto.contains("android.permission.QUERY_ALL_PACKAGES"))
        assertFalse(manifesto.contains("BIND_ACCESSIBILITY_SERVICE"))
        assertFalse(manifesto.contains("READ_EXTERNAL_STORAGE"))
        assertFalse(manifesto.contains("WRITE_EXTERNAL_STORAGE"))
        assertFalse(manifesto.contains("MANAGE_EXTERNAL_STORAGE"))
    }

    @Test
    fun `consultas de pacotes ficam restritas a launcher e content`() {
        assertTrue(manifesto.contains("<queries>"))
        val consultas =
            Regex("<intent>(.*?)</intent>", RegexOption.DOT_MATCHES_ALL)
                .findAll(manifesto)
                .map { it.groupValues[1] }
                .toList()
        assertTrue(
            consultas.any {
                it.contains("android.intent.action.MAIN") &&
                    it.contains("android.intent.category.LAUNCHER")
            },
        )
        assertTrue(
            consultas.any {
                it.contains("android.intent.action.VIEW") &&
                    it.contains("android:scheme=\"content\"")
            },
        )
        assertFalse(manifesto.contains("QUERY_ALL_PACKAGES"))
    }

    @Test
    fun `preserva titulo e componente principal`() {
        assertTrue(manifesto.contains("android:label=\"@string/app_name\""))
        assertTrue(manifesto.contains("android:name=\".MainActivity\""))
        assertTrue(manifesto.contains("android:exported=\"true\""))
    }

    @Test
    fun `declara servico de sessao restrito em primeiro plano`() {
        assertTrue(manifesto.contains("android:name=\".platform.sessao.ServicoSessao\""))
        assertTrue(manifesto.contains("android:exported=\"false\""))
        assertTrue(manifesto.contains("android:foregroundServiceType=\"specialUse\""))
        assertTrue(manifesto.contains("android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"))
    }

    @Test
    fun `declara FileProvider restrito ao cache de exportacao`() {
        assertTrue(manifesto.contains("androidx.core.content.FileProvider"))
        assertTrue(manifesto.contains("android:authorities=\"\${applicationId}.fileprovider\""))
        assertTrue(manifesto.contains("android:exported=\"false\""))
        assertTrue(manifesto.contains("android:grantUriPermissions=\"true\""))
        assertTrue(manifesto.contains("@xml/file_paths"))
        val caminhos = File("src/main/res/xml/file_paths.xml").readText()
        assertTrue(caminhos.contains("<cache-path"))
        assertTrue(caminhos.contains("path=\"exportacao/\""))
        assertFalse(caminhos.contains("<external-path"))
        assertFalse(caminhos.contains("<root-path"))
        assertFalse(caminhos.contains("files-path"))
    }
}
