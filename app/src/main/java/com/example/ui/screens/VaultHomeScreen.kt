package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.EngineeringBranch
import com.example.data.PaperState
import com.example.data.PyqPaper
import com.example.ui.SemesterStats
import com.example.ui.VaultFilters
import com.example.ui.components.FuturisticFilterChip
import com.example.ui.components.PyqPaperCard
import com.example.ui.motion.KineticCounter
import com.example.ui.motion.gsapStaggerEntrance
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.NovaMint
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun VaultHomeScreen(
    displayName: String,
    photoUrl: String?,
    allPapers: List<PyqPaper>,
    filteredPapers: List<PyqPaper>,
    paperStates: Map<String, PaperState>,
    semesterStats: List<SemesterStats>,
    filters: VaultFilters,
    onSearchChange: (String) -> Unit,
    onSelectSemester: (Int?) -> Unit,
    onSelectBranch: (EngineeringBranch?) -> Unit,
    onResetFilters: () -> Unit,
    onOpenPaper: (PyqPaper) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenAddPaper: () -> Unit,
    onNavigateProfile: () -> Unit
) {
    val listState = rememberLazyListState()
    // ScrollTrigger-inspired parallax offset for hero banner
    val heroParallax by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset * 0.35f
            else 140f
        }
    }

    val totalSolved = remember(paperStates) { paperStates.values.count { it.solved } }
    val totalSaved = remember(paperStates) { paperStates.values.count { it.bookmarked } }
    val firstName = displayName.substringBefore(" ").ifBlank { "Student" }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header Greeting + Avatar + Add Button
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerEntrance(index = 0),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WELCOME BACK",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Hi, $firstName",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ElectricCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenAddPaper)
                        .testTag("home_add_paper_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add Paper",
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "ADD",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(
                            1.5.dp,
                            Brush.linearGradient(listOf(ElectricCyan, QuantumViolet)),
                            CircleShape
                        )
                        .background(ObsidianElevated)
                        .clickable(onClick = onNavigateProfile)
                        .testTag("header_profile_avatar"),
                    contentAlignment = Alignment.Center
                ) {
                    if (!photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Profile avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = firstName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = ElectricCyan
                        )
                    }
                }
            }
        }

        // 2. Hero Parallax Banner with Kinetic Stats
        item(key = "hero_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .gsapStaggerEntrance(index = 1)
                    .clip(RoundedCornerShape(24.dp))
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(ElectricCyan.copy(alpha = 0.45f), QuantumViolet.copy(alpha = 0.35f))
                        ),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_vault_banner_1797954565809),
                    contentDescription = "NovaPYQ Vault Hero",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = heroParallax * 0.45f
                            scaleX = 1.06f
                            scaleY = 1.06f
                        }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to ObsidianVoid.copy(alpha = 0.94f),
                                0.58f to ObsidianVoid.copy(alpha = 0.72f),
                                1.0f to ObsidianVoid.copy(alpha = 0.25f)
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "LIVE PYQ COMMAND VAULT",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }

                    Column {
                        Text(
                            text = "Master Past Papers",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Sem 1–8 • 6 Engineering Branches",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        HeroStatBlock("PAPERS", allPapers.size, TextPrimary)
                        HeroStatBlock("SOLVED", totalSolved, NovaMint)
                        HeroStatBlock("SAVED", totalSaved, ElectricCyan)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = SolarAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Column {
                                Text("1d", style = MaterialTheme.typography.titleMedium, color = SolarAmber)
                                Text("STREAK", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }

        // 3. Futuristic Search Bar
        item(key = "search_bar") {
            OutlinedTextField(
                value = filters.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerEntrance(index = 2)
                    .testTag("search_pyq_input"),
                placeholder = {
                    Text(
                        text = "Search subjects, codes (CS401), topics…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = ElectricCyan)
                },
                trailingIcon = {
                    if (filters.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard.copy(alpha = 0.85f),
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = ElectricCyan
                )
            )
        }

        // 4. Orbital Semester Strip (All + Sem 1..8)
        item(key = "semester_strip") {
            Column(modifier = Modifier.gsapStaggerEntrance(index = 3)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SEMESTERS",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    if (filters.selectedSemester != null || filters.selectedBranch != null) {
                        Text(
                            text = "RESET",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onResetFilters)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FuturisticFilterChip(
                            label = "ALL (${allPapers.size})",
                            selected = filters.selectedSemester == null,
                            onClick = { onSelectSemester(null) },
                            modifier = Modifier.testTag("sem_chip_all")
                        )
                    }
                    items(semesterStats, key = { it.semester }) { stat ->
                        FuturisticFilterChip(
                            label = "SEM 0${stat.semester} (${stat.totalPapers})",
                            selected = filters.selectedSemester == stat.semester,
                            accentColor = if (stat.semester % 2 == 0) QuantumViolet else ElectricCyan,
                            onClick = {
                                onSelectSemester(
                                    if (filters.selectedSemester == stat.semester) null else stat.semester
                                )
                            },
                            modifier = Modifier.testTag("sem_chip_${stat.semester}")
                        )
                    }
                }
            }
        }

        // 5. Branch Filter Row
        item(key = "branch_strip") {
            LazyRow(
                modifier = Modifier.gsapStaggerEntrance(index = 4),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FuturisticFilterChip(
                        label = "ALL BRANCHES",
                        selected = filters.selectedBranch == null,
                        accentColor = NovaMint,
                        onClick = { onSelectBranch(null) }
                    )
                }
                items(EngineeringBranch.entries) { branch ->
                    FuturisticFilterChip(
                        label = branch.code,
                        selected = filters.selectedBranch == branch,
                        accentColor = NovaMint,
                        onClick = {
                            onSelectBranch(if (filters.selectedBranch == branch) null else branch)
                        },
                        modifier = Modifier.testTag("branch_chip_${branch.code}")
                    )
                }
            }
        }

        // 6. Results Header
        item(key = "results_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "QUESTION PAPERS",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.FilterList,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${filteredPapers.size} results",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }
            }
        }

        // 7. Paper List or Empty State
        if (filteredPapers.isEmpty()) {
            item(key = "empty_state") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianCard)
                        .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "No matching papers",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Try resetting filters or add a custom paper for this subject.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            itemsIndexed(
                items = filteredPapers,
                key = { _, paper -> paper.id }
            ) { idx, paper ->
                PyqPaperCard(
                    paper = paper,
                    paperState = paperStates[paper.id],
                    index = idx.coerceAtMost(8),
                    animationTrigger = "${filters.selectedSemester}-${filters.selectedBranch}-${filters.searchQuery}",
                    onOpenPaper = { onOpenPaper(paper) },
                    onToggleBookmark = { onToggleBookmark(paper.id) }
                )
            }
        }
    }
}

@Composable
private fun HeroStatBlock(label: String, value: Int, color: Color) {
    Column {
        KineticCounter(
            targetValue = value,
            style = MaterialTheme.typography.titleLarge,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}
