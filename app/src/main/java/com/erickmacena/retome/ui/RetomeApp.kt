package com.erickmacena.retome.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.erickmacena.retome.data.permissoes.AndroidGerenciadorPermissoes
import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.data.preferencias.DataStorePreferenciasRepository
import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.data.preferencias.dataStorePreferencias
import com.erickmacena.retome.domain.configuracoes.Aparencia
import com.erickmacena.retome.ui.navigation.RetomeNavHost
import com.erickmacena.retome.ui.theme.RetomeTheme

@Composable
fun RetomeApp() {
    val contexto = LocalContext.current.applicationContext
    val repositorio = remember(contexto) { DataStorePreferenciasRepository(contexto.dataStorePreferencias) }
    val gerenciador = remember(contexto) { AndroidGerenciadorPermissoes(contexto) }
    RetomeApp(
        preferenciasRepository = repositorio,
        gerenciadorPermissoes = gerenciador,
    )
}

@Composable
fun RetomeApp(
    preferenciasRepository: PreferenciasRepository,
    gerenciadorPermissoes: GerenciadorPermissoes,
) {
    val contexto = LocalContext.current.applicationContext
    val dependencias =
        remember(contexto, preferenciasRepository, gerenciadorPermissoes) {
            RetomeDependencias.android(contexto, preferenciasRepository, gerenciadorPermissoes)
        }
    RetomeApp(
        preferenciasRepository = preferenciasRepository,
        gerenciadorPermissoes = gerenciadorPermissoes,
        dependencias = dependencias,
    )
}

@Composable
fun RetomeApp(
    preferenciasRepository: PreferenciasRepository,
    gerenciadorPermissoes: GerenciadorPermissoes,
    dependencias: RetomeDependencias,
) {
    val preferencias by
        preferenciasRepository.preferencias.collectAsStateWithLifecycle(initialValue = null)
    val aparencia = preferencias?.aparencia ?: Aparencia.PADRAO
    val escuro = aparencia.temaEscuro(isSystemInDarkTheme())
    AtualizarAparenciaBarrasSistema(escuro = escuro)
    RetomeTheme(darkTheme = escuro) {
        val cores = RetomeTheme.cores
        LaunchedEffect(dependencias) {
            dependencias.aoAbrir(preferenciasRepository)
        }
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = cores.bg,
            contentColor = cores.text,
        ) {
            val atuais = preferencias
            if (atuais != null) {
                RetomeNavHost(
                    preferenciasRepository = preferenciasRepository,
                    gerenciadorPermissoes = gerenciadorPermissoes,
                    preferenciasIniciais = atuais,
                    dependencias = dependencias,
                )
            } else {
                Box(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun AtualizarAparenciaBarrasSistema(escuro: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val atividade = view.context.buscarAtividade()
    SideEffect {
        if (atividade == null) return@SideEffect
        WindowCompat.getInsetsController(atividade.window, view).apply {
            isAppearanceLightStatusBars = !escuro
            isAppearanceLightNavigationBars = !escuro
        }
    }
}

private fun Context.buscarAtividade(): Activity? {
    var atual: Context? = this
    while (atual is ContextWrapper) {
        if (atual is Activity) return atual
        atual = atual.baseContext
    }
    return atual as? Activity
}
