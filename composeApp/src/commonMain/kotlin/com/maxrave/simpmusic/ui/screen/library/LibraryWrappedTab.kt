package com.maxrave.simpmusic.ui.screen.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.maxrave.domain.data.type.MonthlyRecapItem
import com.maxrave.domain.utils.LocalResource
import com.maxrave.simpmusic.ui.component.GridLibraryPlaylist
import com.maxrave.simpmusic.ui.component.WrappedEntryCard
import com.maxrave.simpmusic.ui.navigation.destination.home.WrappedDestination
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.WrappedUiState
import com.maxrave.simpmusic.viewModel.WrappedViewModel
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.wrapped_recap_empty

private val CARD_GUTTER = 10.dp

@Composable
fun LibraryWrappedTab(
    navController: NavController,
    contentPadding: PaddingValues,
    recaps: LocalResource<List<MonthlyRecapItem>>,
    onScrolling: (onTop: Boolean) -> Unit = {},
    wrappedViewModel: WrappedViewModel = koinViewModel(),
    onReload: () -> Unit,
) {
    val wrappedState by wrappedViewModel.uiState.collectAsStateWithLifecycle()
    val availableYears by wrappedViewModel.availableYears.collectAsStateWithLifecycle()
    val selectedYear by wrappedViewModel.selectedYear.collectAsStateWithLifecycle()
    val ready = wrappedState as? WrappedUiState.Ready

    GridLibraryPlaylist(
        navController = navController,
        contentPadding = contentPadding,
        data = recaps,
        emptyText = Res.string.wrapped_recap_empty,
        onScrolling = onScrolling,
        header = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CARD_GUTTER, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Annual Dhun Wrapped",
                        style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                    if (availableYears.isNotEmpty()) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            availableYears.forEach { year ->
                                val isSelected = year == selectedYear
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (isSelected) Color.White else Color.White.copy(alpha = 0.14f),
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(50),
                                        )
                                        .clickable { wrappedViewModel.selectYear(year) }
                                        .padding(horizontal = 12.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = year.toString(),
                                        style = typo().labelSmall.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = if (isSelected) Color.Black else Color.White,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (ready != null) {
                    WrappedEntryCard(
                        wrapped = ready.wrapped,
                        onClick = { navController.navigate(WrappedDestination) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Monthly Recaps",
                    style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
        },
        onReload = onReload,
    )
}