package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.EngineeringBranch
import com.example.data.PaperState
import com.example.data.PyqPaper
import com.example.ui.SemesterStats
import com.example.ui.components.FuturisticFilterChip
import com.example.ui.components.PyqPaperCard
import com.example.ui.motion.HolographicGlassCard
import com.example.ui.motion.OrbitalProgressRing
import com.example.ui.motion.gsapStaggerEntrance
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NovaMint
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SemestersScreen(
    allPapers: List<PyqPaper>,
    paperStates: Map<String, PaperState>,
    semesterStats: List<SemesterStats>,
    onOpenPaper: (PyqPaper) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenAddPaper: () -> Unit
) {
    var activeSemester by remember { mutableStateOf<Int?>(null) }
    var activeBranch by remember { mutableStateOf<EngineeringBranch?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = activeSemester,
            transitionSpec = {
                if (targetState != null) {
                    (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 4 } + fadeOut())
                } else {
                    (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                        (slideOutHorizontally { it / 4 } + fadeOut())
                }
            },
            label = "semester_drilldown"
        ) { selectedSem ->
            if (selectedSem == null) {
                // All 8 Semesters Matrix View
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "ALL SEMESTERS",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan,
                        modifier = Modifier.gsapStaggerEntrance(0)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Select Your Semester",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary,
                        modifier = Modifier.gsapStaggerEntrance(1)
                    )
                    Text(
                        text = "Complete 4-year B.Tech / Engineering archive",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.gsapStaggerEntrance(2)
                    )

                    Spacer(Modifier.height(18.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 156.dp),
                        contentPadding = PaddingValues(bottom = 120.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(semesterStats, key = { _, s -> s.semester }) { idx, stat ->
                            val accent = when (stat.semester % 4) {
                                1 -> ElectricCyan
                                2 -> QuantumViolet
                                3 -> NovaMint
                                else -> SolarAmber
                            }
                            HolographicGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(172.dp)
                                    .gsapStaggerEntrance(index = idx)
                                    .testTag("semester_grid_card_${stat.semester}"),
                                accentColor = accent,
                                onClick = {
                                    activeBranch = null
                                    activeSemester = stat.semester
                                },
                                contentPadding = 16.dp
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "SEM 0${stat.semester}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = accent
                                        )
                                        Box(contentAlignment = Alignment.Center) {
                                            OrbitalProgressRing(
                                                progress = stat.completionFraction,
                                                modifier = Modifier.size(44.dp),
                                                strokeWidth = 4.dp,
                                                accentColor = accent
                                            )
                                            Text(
                                                text = "${(stat.completionFraction * 100).toInt()}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextPrimary
                                            )
                                        }
                                    }

                                    Column {
                                        Text(
                                            text = "Year ${(stat.semester + 1) / 2}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "${stat.totalPapers} Papers",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${stat.solvedPapers} solved • ${stat.bookmarkedPapers} saved",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Drill-Down Paper List for Selected Semester
                val semPapers = remember(allPapers, selectedSem, activeBranch) {
                    allPapers.filter {
                        it.semester == selectedSem && (activeBranch == null || it.branch == activeBranch)
                    }
                }
                androidx.activity.compose.BackHandler {
                    activeSemester = null
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(
                                onClick = { activeSemester = null },
                                modifier = Modifier.testTag("semester_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to semesters",
                                    tint = ElectricCyan
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = "YEAR ${(selectedSem + 1) / 2}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan
                                )
                                Text(
                                    text = "Semester $selectedSem Vault",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FuturisticFilterChip(
                                    label = "ALL",
                                    selected = activeBranch == null,
                                    onClick = { activeBranch = null }
                                )
                            }
                            items(EngineeringBranch.entries) { branch ->
                                FuturisticFilterChip(
                                    label = branch.code,
                                    selected = activeBranch == branch,
                                    accentColor = QuantumViolet,
                                    onClick = {
                                        activeBranch = if (activeBranch == branch) null else branch
                                    }
                                )
                            }
                        }
                    }

                    if (semPapers.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.25f)),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "No ${activeBranch?.code ?: ""} papers in Sem $selectedSem yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Tap + below to add your own question paper to this semester.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(semPapers, key = { _, p -> p.id }) { idx, paper ->
                            PyqPaperCard(
                                paper = paper,
                                paperState = paperStates[paper.id],
                                index = idx.coerceAtMost(8),
                                animationTrigger = "$selectedSem-$activeBranch",
                                onOpenPaper = { onOpenPaper(paper) },
                                onToggleBookmark = { onToggleBookmark(paper.id) }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenAddPaper,
            containerColor = ElectricCyan,
            contentColor = ObsidianVoid,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 104.dp)
                .testTag("semesters_add_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add custom PYQ paper")
        }
    }
}
