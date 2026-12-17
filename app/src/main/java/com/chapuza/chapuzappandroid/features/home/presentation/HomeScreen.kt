package com.chapuza.chapuzappandroid.features.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButton
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButtonVariant
import com.chapuza.chapuzappandroid.core.ui.components.ChapuChip
import com.chapuza.chapuzappandroid.core.ui.components.ChapuEmptyState
import com.chapuza.chapuzappandroid.core.ui.components.ChapuIcon
import com.chapuza.chapuzappandroid.core.ui.components.ChapuTextField
import com.chapuza.chapuzappandroid.core.ui.components.ProfessionalCard
import com.chapuza.chapuzappandroid.core.ui.theme.ChapuZappAndroidTheme
import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.SectorDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.ServicioDto

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onProfessionalClick: (String) -> Unit = {},
    onSearchClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sectors by viewModel.sectors.collectAsStateWithLifecycle()
    val selectedSector by viewModel.selectedSector.collectAsStateWithLifecycle()

    HomeContent(
        uiState = uiState,
        sectors = sectors,
        selectedSector = selectedSector,
        onCategorySelect = viewModel::selectCategory,
        onRetry = viewModel::retry,
        onLoadMore = viewModel::loadNextPage,
        onProfessionalClick = onProfessionalClick,
        onSearchClick = onSearchClick,
        modifier = modifier,
    )
}

@Composable
private fun HomeContent(
    uiState: HomeUiStateSealed,
    sectors: List<SectorDto>,
    selectedSector: String?,
    onCategorySelect: (String?) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onProfessionalClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val userName = "Ana"
    val location = "Málaga · Campanillas"
    val categories: List<String?> = listOf(null) + sectors.map { it.nombre }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Cabecera
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hola, $userName",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ChapuIcon(onClick = {}, modifier = modifier)
        }

        // Buscador
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable(onClick = onSearchClick),
        ) {
            ChapuTextField(
                value = "",
                onValueChange = {},
                label = "Buscar fontanero, electricista...",
                leadingIcon = Icons.Outlined.Search,
                enabled = false,
            )
        }

        // Chips de categorías en 2 filas con scroll horizontal
        Column(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            categories.chunked(((categories.size + 1) / 2).coerceAtLeast(1)).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { category ->
                        ChapuChip(
                            text = category ?: "Todos",
                            selected = selectedSector == category,
                            onClick = { onCategorySelect(category) },
                        )
                    }
                }
            }
        }

        // Título sección
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Disponibles ahora",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            ChapuButton(
                text = "Ver todos",
                onClick = {},
                variant = ChapuButtonVariant.Text,
            )
        }

        // Tarjetas de profesionales desde la API
        when (uiState) {
            is HomeUiStateSealed.Loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            is HomeUiStateSealed.Empty -> {
                ChapuEmptyState(
                    icon = Icons.Outlined.Search,
                    title = "No hay profesionales disponibles",
                    message = "Prueba a seleccionar otra categoría",
                    buttonText = "Ver todos",
                    onClick = { onCategorySelect(null) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
                )
            }

            is HomeUiStateSealed.Error -> {
                ChapuEmptyState(
                    icon = Icons.Outlined.Warning,
                    title = "Error al cargar profesionales",
                    message = uiState.message,
                    buttonText = "Reintentar",
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
                )
            }

            is HomeUiStateSealed.Success -> {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    uiState.professionals.forEach { pro ->
                        val minPrice = pro.servicios.minOfOrNull { it.precio }
                        val priceText = if (minPrice != null) "desde ${minPrice.toInt()} €/h" else "Consultar"
                        val zone = pro.ciudad ?: pro.direccion
                        val subtitle = if (!zone.isNullOrBlank()) "${pro.sector.nombre} · $zone" else pro.sector.nombre

                        ProfessionalCard(
                            name = pro.nombre,
                            subtitle = subtitle,
                            rating = pro.valoracionMedia.toFloat(),
                            price = priceText,
                            onClick = { onProfessionalClick(pro.idProfesional.toString()) },
                        )
                    }
                    if (uiState.hasMore) {
                        ChapuButton(
                            text = if (uiState.isLoadingMore) "Cargando..." else "Cargar más",
                            onClick = onLoadMore,
                            enabled = !uiState.isLoadingMore,
                            variant = ChapuButtonVariant.Secondary,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    ChapuZappAndroidTheme {
        HomeContent(
            uiState = HomeUiStateSealed.Success(
                professionals = listOf(
                    ProfesionalDto(
                        idProfesional = 1,
                        nombre = "Javier Moreno",
                        ciudad = "Málaga",
                        sector = SectorDto(1, "Fontanería"),
                        valoracionMedia = 4.9,
                        servicios = listOf(ServicioDto(1, "Cambio de grifo", precio = 25.0, duracionMin = 60)),
                    ),
                ),
                hasMore = false,
            ),
            sectors = listOf(SectorDto(1, "Fontanería"), SectorDto(2, "Electricidad")),
            selectedSector = null,
            onCategorySelect = {},
            onRetry = {},
            onLoadMore = {},
            onProfessionalClick = {},
            onSearchClick = {},
        )
    }
}
