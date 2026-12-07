package com.example.servicosaqui.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import com.example.servicosaqui.viewmodels.PerfilViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    id: String,
    onVoltar: () -> Unit,
    onPrecisaLogin: () -> Unit,
    viewModel: PerfilViewModel = koinViewModel()
) {
    val estado by viewModel.uiState.collectAsState()

    val uriHandler = LocalUriHandler.current

    LaunchedEffect(id) {
        viewModel.carregar(id)
    }

    LaunchedEffect(estado.precisaLogin) {
        if (estado.precisaLogin) {
            viewModel.navegacaoFeita()
            onPrecisaLogin()
        }
    }

    LaunchedEffect(estado.linkWhatsapp) {
        estado.linkWhatsapp?.let { link ->
            viewModel.navegacaoFeita()
            uriHandler.openUri(link)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { Text("Perfil") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (estado.anuncio != null) {
                        IconButton(onClick = { viewModel.alternarFavorito() }) {
                            Icon(
                                if (estado.favorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (estado.favorito) "Remover dos favoritos" else "Salvar nos favoritos",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (estado.carregando) {
                CircularProgressIndicator()
            }

            estado.anuncio?.let { anuncio ->
                Text(
                    text = anuncio.nome,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = anuncio.categoria,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Área atendida",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(text = anuncio.areaAtendida, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = "Sobre o serviço",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(text = anuncio.descricao, style = MaterialTheme.typography.bodyLarge)

                Button(
                    onClick = viewModel::contatar,
                    enabled = !estado.buscandoContato,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (estado.buscandoContato) "Buscando contato..." else "Contatar pelo WhatsApp")
                }
                Text(
                    text = "O número só aparece para quem está logado e abre direto no WhatsApp.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (estado.erroContato != null) {
                    Text(text = estado.erroContato.orEmpty(), color = MaterialTheme.colorScheme.error)
                }
            }

            if (estado.erro != null) {
                Text(text = estado.erro.orEmpty(), color = MaterialTheme.colorScheme.error)
                Button(onClick = { viewModel.carregar(id) }) {
                    Text("Tentar de novo")
                }
            }
        }
    }
}
