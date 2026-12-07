package com.example.servicosaqui.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.servicosaqui.data.FavoritoEntity
import com.example.servicosaqui.viewmodels.FavoritosViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun FavoritosScreen(
    onFavoritoClick: (String) -> Unit,
    viewModel: FavoritosViewModel = koinViewModel()
) {
    val estado by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.carregar()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Favoritos",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 8.dp)
        )

        if (estado.erro != null) {
            Text(
                text = estado.erro.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(20.dp)
            )
        }

        if (estado.carregando && estado.favoritos.isEmpty()) {
            CircularProgressIndicator(modifier = Modifier.padding(20.dp))
        } else if (estado.favoritos.isEmpty() && estado.erro == null) {
            Text(
                text = "Nenhum favorito ainda. Abra um perfil e toque no coração para salvar.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(20.dp)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(estado.favoritos, key = { it.id }) { favorito ->
                CartaoFavorito(
                    favorito = favorito,
                    onClick = { onFavoritoClick(favorito.id) },
                    onRemoverClick = { viewModel.remover(favorito) }
                )
            }
        }
    }
}

@Composable
private fun CartaoFavorito(
    favorito: FavoritoEntity,
    onClick: () -> Unit,
    onRemoverClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                Text(
                    text = favorito.nome,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = favorito.categoria,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = favorito.areaAtendida,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onRemoverClick) {
                Icon(
                    Icons.Filled.Favorite,
                    contentDescription = "Remover dos favoritos",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
