package com.chapuza.chapuzappandroid.features.search.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chapuza.chapuzappandroid.R
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButton
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButtonVariant
import com.chapuza.chapuzappandroid.core.ui.components.ChapuChip
import com.chapuza.chapuzappandroid.core.ui.components.ChapuEmptyState
import com.chapuza.chapuzappandroid.core.ui.components.ProfessionalCard
import com.chapuza.chapuzappandroid.core.ui.theme.ChapuZappAndroidTheme
import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.SectorDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.ServicioDto

@Composable
fun SearchScreen(
    onBackClick: () -> Unit = {},
    onProfessionalClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val sectors by viewModel.sectors.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SearchContent(
        filters = filters,
        sectors = sectors,
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onSectorSelected = viewModel::onSectorSelected,
        onMaxPriceSelected = viewModel::onMaxPriceSelected,
        onMinRatingSelected = viewModel::onMinRatingSelected,
        onClearFilters = viewModel::clearFilters,
        onRetry = viewModel::retry,
        onLoadMore = viewModel::loadNextPage,
        onBackClick = onBackClick,
        onProfessionalClick = onProfessionalClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchContent(
    filters: SearchFilterState,
    sectors: List<SectorDto>,
    uiState: SearchUiStateSealed,
    onQueryChange: (String) -> Unit,
    onSectorSelected: (String?) -> Unit,
    onMaxPriceSelected: (Int?) -> Unit,
    onMinRatingSelected: (Double?) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onBackClick: () -> Unit,
    onProfessionalClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasActiveFilters = filters.query.isNotBlank() ||
        filters.selectedSector != null ||
        filters.maxPrice != null ||
        filters.minRating != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // 1. Barra de búsqueda con botón de volver atrás
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.professional_back_content_description),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (filters.query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_hint),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        BasicTextField(
                            value = filters.query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (filters.query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.size(20.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.search_clear),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // Filtros rápidos contra la API
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            sectors.forEach { sector ->
                ChapuChip(
                    text = sector.nombre,
                    selected = filters.selectedSector == sector.nombre,
                    onClick = { onSectorSelected(sector.nombre) },
                )
            }
            ChapuChip(
                text = "Hasta 35 €",
                selected = filters.maxPrice == 35,
                onClick = { onMaxPriceSelected(35) },
            )
            ChapuChip(
                text = "Hasta 50 €",
                selected = filters.maxPrice == 50,
                onClick = { onMaxPriceSelected(50) },
            )
            ChapuChip(
                text = "4+ ★",
                selected = filters.minRating == 4.0,
                onClick = { onMinRatingSelected(4.0) },
            )
            if (hasActiveFilters) {
                ChapuChip(
                    text = "Limpiar",
                    selected = false,
                    onClick = onClearFilters,
                )
            }
        }

        // 2. Sección de Búsquedas recientes
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.search_recent_title),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.search_clear),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { },
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                ),
            ) {
                val recentSearches = listOf(
                    "Cambiar grifo" to "1",
                    "Electricista urgente" to "2",
                    "Pintar salón" to "3",
                )

                recentSearches.forEachIndexed { index, (item, professionalId) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProfessionalClick(professionalId) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_history),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    if (index < recentSearches.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            thickness = 1.dp,
                        )
                    }
                }
            }
        }

        // 3. Sección "POPULARES CERCA DE TI"
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.search_popular_title),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val popularSearches = listOf(
                "Fontanero 24 h",
                "Cerrajero urgente",
                "Instalar aire",
                "Montar muebles",
                "Atasco",
                "Pintar piso",
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                popularSearches.forEach { popular ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        onClick = { onQueryChange(popular) },
                    ) {
                        Text(
                            text = popular,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        // 4. Resultados desde la API
        when (uiState) {
            is SearchUiStateSealed.Loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            is SearchUiStateSealed.Empty -> {
                ChapuEmptyState(
                    icon = Icons.Outlined.Search,
                    title = "Sin resultados",
                    message = "No hemos encontrado profesionales con esos filtros",
                    buttonText = if (hasActiveFilters) "Limpiar filtros" else null,
                    onClick = if (hasActiveFilters) onClearFilters else null,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                )
            }

            is SearchUiStateSealed.Error -> {
                ChapuEmptyState(
                    icon = Icons.Outlined.Warning,
                    title = "Error al buscar profesionales",
                    message = uiState.message,
                    buttonText = "Reintentar",
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                )
            }

            is SearchUiStateSealed.Success -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

@Preview(showBackground = true, showSystemUi = true, locale = "es")
@Composable
private fun SearchScreenPreview() {
    ChapuZappAndroidTheme {
        SearchContent(
            filters = SearchFilterState(),
            sectors = listOf(SectorDto(1, "Fontanería"), SectorDto(2, "Electricidad")),
            uiState = SearchUiStateSealed.Success(
                professionals = listOf(
                    ProfesionalDto(
                        idProfesional = 1,
                        nombre = "Javier Moreno",
                        ciudad = "Málaga",
                        sector = SectorDto(4, "Carpintería"),
                        valoracionMedia = 4.9,
                        servicios = listOf(ServicioDto(7, "Montaje de muebles", precio = 30.0, duracionMin = 90)),
                    ),
                ),
                hasMore = false,
            ),
            onQueryChange = {},
            onSectorSelected = {},
            onMaxPriceSelected = {},
            onMinRatingSelected = {},
            onClearFilters = {},
            onRetry = {},
            onLoadMore = {},
            onBackClick = {},
            onProfessionalClick = {},
        )
    }
}
