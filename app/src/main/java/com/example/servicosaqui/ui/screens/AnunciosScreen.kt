package com.example.servicosaqui.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import com.example.servicosaqui.model.Anuncio
import com.example.servicosaqui.viewmodels.AnunciosViewModel

@Composable
fun AnunciosScreen(
    onEntrarClick: () -> Unit,
    onEditarClick: () -> Unit,
    viewModel: AnunciosViewModel = koinViewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    var confirmarExclusao by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.carregar()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Meu anúncio",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp)
        )

        if (estado.carregando) {
            CircularProgressIndicator()
        } else if (estado.erro != null) {
            Text(text = estado.erro.orEmpty(), color = MaterialTheme.colorScheme.error)
            Button(onClick = { viewModel.carregar() }) {
                Text("Tentar de novo")
            }
        } else if (!estado.logado) {
            Text(
                text = "Entre com uma conta de Prestador para anunciar seus serviços.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onEntrarClick) {
                Text("Entrar")
            }
        } else if (!estado.prestador) {
            Text(
                text = "Sua conta é de Cliente. Só Prestadores publicam anúncios.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else if (estado.anuncio == null) {
            Text(
                text = "Você ainda não tem um anúncio. Crie o seu para aparecer no catálogo.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onEditarClick) {
                Text("Criar meu anúncio")
            }
        } else {
            estado.anuncio?.let { anuncio ->
                CartaoGerenciarAnuncio(
                    anuncio = anuncio,
                    onClick = onEditarClick,
                    onAtivoChange = { viewModel.alternarAtivo() },
                    onExcluirClick = { confirmarExclusao = true }
                )
                Text(
                    text = "Toque no anúncio para editar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (confirmarExclusao) {
        AlertDialog(
            onDismissRequest = { confirmarExclusao = false },
            title = { Text("Excluir anúncio") },
            text = { Text("Excluir seu anúncio? Essa ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.excluir()
                        confirmarExclusao = false
                    }
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarExclusao = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun CartaoGerenciarAnuncio(
    anuncio: Anuncio,
    onClick: () -> Unit,
    onAtivoChange: () -> Unit,
    onExcluirClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = anuncio.nome,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${anuncio.categoria} · ${anuncio.areaAtendida}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (anuncio.ativo) "Ativo" else "Inativo",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Switch(checked = anuncio.ativo, onCheckedChange = { onAtivoChange() })
            IconButton(onClick = onExcluirClick) {
                Icon(Icons.Filled.Delete, contentDescription = "Excluir ${anuncio.nome}")
            }
        }
    }
}
