package org.gachafarm.gachafarm.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.gachafarm.gachafarm.ui.theme.CellDarkColor
import org.gachafarm.gachafarm.ui.theme.CellLightColor
import org.gachafarm.gachafarm.ui.theme.HeaderRowColor
import org.gachafarm.gachafarm.ui.theme.LabelColor
import org.gachafarm.gachafarm.ui.theme.MonoFontFamily
import org.gachafarm.gachafarm.ui.theme.TextColor

/**
 * Reusable Compose components — adaptasi dari widget Kivy di main.py.
 *
 * Visual style IDENTIK dengan versi Kivy:
 *   - Dark background (#07090b)
 *   - Card dengan rounded corner 6dp
 *   - Accent bar hijau di kiri card
 *   - Monospace font
 *   - Cell stat dengan label kecil + value besar
 */

// ═══════════════════════════════════════════════════════════════
//  SectionCard — kartu dengan title + accent bar hijau
//  Adaptasi dari _build_card() main.py baris 2419-2434
// ═══════════════════════════════════════════════════════════════
@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    accentColor: Color = org.gachafarm.gachafarm.ui.theme.AccentGreenColor,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(org.gachafarm.gachafarm.ui.theme.CardBgColor)
    ) {
        // Accent bar (4dp lebar, full height)
        Box(
            modifier = Modifier
                .width(4.dp)
                .background(accentColor)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                color = TextColor,
                fontFamily = MonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            content()
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  StatCell — cell statistik dengan label kecil + value besar
//  Adaptasi dari _make_stat_cell() main.py baris 2441-2451
// ═══════════════════════════════════════════════════════════════
@Composable
fun StatCell(
    label: String,
    value: String,
    valueColor: Color = TextColor,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(CellDarkColor)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            color = LabelColor,
            fontFamily = MonoFontFamily,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            color = valueColor,
            fontFamily = MonoFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ═══════════════════════════════════════════════════════════════
//  StatsGrid — grid StatCell dengan jumlah kolom configurable
//  Adaptasi dari StatsCard main.py baris 1814-1818
// ═══════════════════════════════════════════════════════════════
@Composable
fun StatsGrid(
    stats: List<Triple<String, String, Color>>,
    columns: Int = 4,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        stats.chunked(columns).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                row.forEach { (label, value, color) ->
                    StatCell(
                        label = label,
                        value = value,
                        valueColor = color,
                        modifier = Modifier.weight(1f),
                    )
                }
                // Fill sisa kolom jika row tidak penuh
                repeat(columns - row.size) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  DataTable — tabel sederhana (header + baris)
//  Adaptasi dari _build_table() main.py baris 2453-2484
// ═══════════════════════════════════════════════════════════════
@Composable
fun DataTable(
    headers: List<String>,
    rows: List<List<String>>,
    colWeights: List<Float>,
    rowColors: List<Color>? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(HeaderRowColor)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            headers.forEachIndexed { i, h ->
                Text(
                    text = h,
                    color = LabelColor,
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(colWeights[i]),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        // Data rows
        rows.forEachIndexed { rIdx, row ->
            val bgColor = if (rIdx % 2 == 0) CellLightColor else CellDarkColor
            val textColor = rowColors?.getOrNull(rIdx) ?: TextColor
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(bgColor)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                row.forEachIndexed { i, cellVal ->
                    Text(
                        text = cellVal,
                        color = textColor,
                        fontFamily = MonoFontFamily,
                        fontSize = 9.sp,
                        modifier = Modifier.weight(colWeights[i]),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  GrandTotalCard — kartu grand total di akhir hasil simulasi
//  Adaptasi dari GrandTotalCard main.py baris 2302-2308
// ═══════════════════════════════════════════════════════════════
@Composable
fun GrandTotalCard(
    totalText: String,
    subText: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(org.gachafarm.gachafarm.ui.theme.AccentGreenColor)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                text = "GRAND TOTAL",
                color = org.gachafarm.gachafarm.ui.theme.BgColor,
                fontFamily = MonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subText,
                color = org.gachafarm.gachafarm.ui.theme.BgColor.copy(alpha = 0.8f),
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
            )
        }
        Text(
            text = totalText,
            color = org.gachafarm.gachafarm.ui.theme.BgColor,
            fontFamily = MonoFontFamily,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

// ═══════════════════════════════════════════════════════════════
//  LabeledTextField — TextField dengan label di atas
//  Untuk form editor katalog
// ═══════════════════════════════════════════════════════════════
@Composable
fun LabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            color = LabelColor,
            fontFamily = MonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
        )
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontFamily = MonoFontFamily,
                fontSize = 13.sp,
                color = TextColor,
            ),
            singleLine = true,
            isError = isError,
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextColor,
                unfocusedTextColor = TextColor,
                focusedBorderColor = org.gachafarm.gachafarm.ui.theme.GreenColor,
                unfocusedBorderColor = org.gachafarm.gachafarm.ui.theme.BorderColor,
                cursorColor = org.gachafarm.gachafarm.ui.theme.GreenColor,
                focusedContainerColor = CellDarkColor,
                unfocusedContainerColor = CellDarkColor,
            ),
            shape = RoundedCornerShape(4.dp),
        )
    }
}

// ═══════════════════════════════════════════════════════════════
//  StepHeader — label "LANGKAH N — TITLE" di atas section
//  Adaptasi dari Label "LANGKAH 1 — KATEGORI TANAMAN" di main.py KV
// ═══════════════════════════════════════════════════════════════
@Composable
fun StepHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = LabelColor,
        fontFamily = MonoFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier,
    )
}
