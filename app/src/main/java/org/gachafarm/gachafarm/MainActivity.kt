package org.gachafarm.gachafarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.gachafarm.gachafarm.ui.catalog.CatalogScreen
import org.gachafarm.gachafarm.ui.catalog.CatalogViewModel
import org.gachafarm.gachafarm.ui.simulation.SimulationScreen
import org.gachafarm.gachafarm.ui.simulation.SimulationViewModel
import org.gachafarm.gachafarm.ui.theme.BgColor
import org.gachafarm.gachafarm.ui.theme.BgMidColor
import org.gachafarm.gachafarm.ui.theme.GachaFarmTheme
import org.gachafarm.gachafarm.ui.theme.GreenColor
import org.gachafarm.gachafarm.ui.theme.MonoFontFamily
import org.gachafarm.gachafarm.ui.theme.MutedColor
import org.gachafarm.gachafarm.ui.theme.TextColor

/**
 * MainActivity — host untuk tab Simulasi & Katalog.
 *
 * Adaptasi dari main.py GachaTabbedPanel (TabbedPanel dengan 2 tab).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GachaFarmTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Simulasi", "Katalog")

    val simulationViewModel: SimulationViewModel = viewModel()
    val catalogViewModel: CatalogViewModel = viewModel()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        // Tab row — adaptasi dari GachaTabbedPanel tab_pos="top_mid"
        TabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier.background(BgMidColor),
            containerColor = BgMidColor,
            contentColor = GreenColor,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = GreenColor,
                )
            },
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontFamily = MonoFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == index) GreenColor else MutedColor,
                        )
                    },
                    selectedContentColor = GreenColor,
                    unselectedContentColor = MutedColor,
                )
            }
        }

        // Content — tampilkan screen sesuai tab yang dipilih
        when (selectedTab) {
            0 -> SimulationScreen(viewModel = simulationViewModel)
            1 -> CatalogScreen(
                viewModel = catalogViewModel,
                onSaveSuccess = {
                    // Reload simulation viewmodel agar chance/multiplier & plant data ter-update
                    simulationViewModel.reloadAfterCatalogSave()
                },
                onResetSuccess = {
                    // Reload simulation viewmodel agar chance/multiplier & plant data ter-update
                    simulationViewModel.reloadAfterCatalogSave()
                },
            )
        }
    }
}
