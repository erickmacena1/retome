package com.erickmacena.retome.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.erickmacena.retome.data.permissoes.AndroidGerenciadorPermissoes
import com.erickmacena.retome.data.permissoes.GerenciadorPermissoes
import com.erickmacena.retome.data.preferencias.DataStorePreferenciasRepository
import com.erickmacena.retome.data.preferencias.PreferenciasRepository
import com.erickmacena.retome.data.preferencias.dataStorePreferencias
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
    RetomeTheme {
        val cores = RetomeTheme.cores
        val preferencias by
            preferenciasRepository.preferencias.collectAsStateWithLifecycle(initialValue = null)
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
