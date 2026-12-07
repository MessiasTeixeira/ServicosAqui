package com.example.servicosaqui.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.servicosaqui.model.TipoUsuario
import com.example.servicosaqui.viewmodels.ContaViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun ContaScreen(
    onEntrarClick: () -> Unit,
    onCadastrarClick: () -> Unit,
    onVerPerfilPublico: (String) -> Unit,
    viewModel: ContaViewModel = koinViewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    var editandoNome by remember { mutableStateOf(false) }
    var novoNome by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.carregar()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Conta",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp)
        )

        if (!estado.logado) {
            Text(
                text = "Entre para falar com prestadores pelo WhatsApp ou para anunciar seus serviços.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onEntrarClick, modifier = Modifier.fillMaxWidth()) {
                Text("Entrar")
            }
            OutlinedButton(onClick = onCadastrarClick, modifier = Modifier.fillMaxWidth()) {
                Text("Criar conta")
            }
        } else {
            if (estado.carregando) {
                CircularProgressIndicator()
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Avatar(nome = estado.usuario?.nome.orEmpty())
                    Text(
                        text = estado.usuario?.nome.orEmpty(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = estado.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = when (estado.usuario?.tipo) {
                                TipoUsuario.PRESTADOR -> "Prestador"
                                TipoUsuario.CLIENTE -> "Cliente"
                                else -> ""
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    TextButton(
                        onClick = {
                            novoNome = estado.usuario?.nome.orEmpty()
                            editandoNome = true
                        },
                        enabled = estado.usuario != null
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Editar nome", modifier = Modifier.padding(start = 6.dp))
                    }
                }
            }

            if (estado.temAnuncio) {
                Button(onClick = { onVerPerfilPublico(estado.uid) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Ver meu perfil público")
                }
            }

            if (estado.erro != null) {
                Text(text = estado.erro.orEmpty(), color = MaterialTheme.colorScheme.error)
            }

            OutlinedButton(onClick = viewModel::sair, modifier = Modifier.fillMaxWidth()) {
                Text("Sair")
            }
        }
    }

    if (editandoNome) {
        AlertDialog(
            onDismissRequest = { editandoNome = false },
            title = { Text("Editar nome") },
            text = {
                OutlinedTextField(
                    value = novoNome,
                    onValueChange = { novoNome = it },
                    label = { Text("Nome") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.salvarNome(novoNome)
                        editandoNome = false
                    }
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { editandoNome = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
