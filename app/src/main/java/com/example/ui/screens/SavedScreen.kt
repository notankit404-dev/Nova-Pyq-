package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.PaperState
import com.example.data.PyqPaper
import com.example.ui.components.PyqPaperCard
import com.example.ui.motion.gsapStaggerEntrance
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.NovaMint
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SavedScreen(
    allPapers: List<PyqPaper>,
    paperStates: Map<String, PaperState>,
    onOpenPaper: (PyqPaper) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Saved, 1 = Solved, 2 = My Uploads

    val displayed = remember(allPapers, paperStates, activeTab) {
        when (activeTab) {
            0 -> allPapers.filter { paperStates[it.id]?.bookmarked == true }
            1 -> allPapers.filter { paperStates[it.id]?.solved == true }
            else -> allPapers.filter { it.customUploaded }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.gsapStaggerEntrance(0)) {
                Text(
                    text = "REVISION DECK",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Your Cloud Collection",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerEntrance(1),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SavedTabPill(
                    label = "SAVED",
                    selected = activeTab == 0,
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = 0 }
                )
                SavedTabPill(
                    label = "SOLVED",
                    selected = activeTab == 1,
                    accent = NovaMint,
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = 1 }
                )
                SavedTabPill(
                    label = "UPLOADS",
                    selected = activeTab == 2,
                    accent = SolarAmber,
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = 2 }
                )
            }
        }

        if (displayed.isEmpty()) {
            item {
                val (icon, title, subtitle) = when (activeTab) {
                    0 -> Triple(
                        Icons.Rounded.BookmarkBorder,
                        "No Saved Papers Yet",
                        "Bookmark any paper across Semesters 1–8 to access it quickly during exam week."
                    )
                    1 -> Triple(
                        Icons.Rounded.CheckCircleOutline,
                        "No Solved Papers Yet",
                        "Open any question paper and mark it solved to grow your mastery rings."
                    )
                    else -> Triple(
                        Icons.Rounded.CloudUpload,
                        "No Custom Uploads",
                        "Use the Add button on the Vault or Semesters screen to upload your own exam sets."
                    )
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            itemsIndexed(displayed, key = { _, p -> p.id }) { idx, paper ->
                PyqPaperCard(
                    paper = paper,
                    paperState = paperStates[paper.id],
                    index = idx.coerceAtMost(8),
                    animationTrigger = activeTab,
                    onOpenPaper = { onOpenPaper(paper) },
                    onToggleBookmark = { onToggleBookmark(paper.id) }
                )
            }
        }
    }
}

@Composable
private fun SavedTabPill(
    label: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else ObsidianElevated.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, if (selected) accent else HairlineBorder)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) accent else TextSecondary
            )
        }
    }
}
