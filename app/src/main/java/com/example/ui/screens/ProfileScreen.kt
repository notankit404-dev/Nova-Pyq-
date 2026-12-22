package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.EngineeringBranch
import com.example.data.UserProfile
import com.example.ui.SemesterStats
import com.example.ui.components.FuturisticFilterChip
import com.example.ui.motion.GlowingProgressBar
import com.example.ui.motion.HolographicGlassCard
import com.example.ui.motion.gsapStaggerEntrance
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NovaMint
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    displayName: String,
    email: String?,
    photoUrl: String?,
    profile: UserProfile?,
    semesterStats: List<SemesterStats>,
    onUpdatePreferences: (EngineeringBranch, Int) -> Unit,
    onSignOut: () -> Unit
) {
    val activeBranch = EngineeringBranch.fromCode(profile?.branch)
    val activeSemester = (profile?.selectedSemester ?: 1L).toInt().coerceIn(1, 8)
    val totalSolved = semesterStats.sumOf { it.solvedPapers }
    val totalPapers = semesterStats.sumOf { it.totalPapers }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Account Hero Card
        item {
            HolographicGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerEntrance(0),
                accentColor = ElectricCyan,
                contentPadding = 20.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .border(
                                2.dp,
                                Brush.linearGradient(listOf(ElectricCyan, QuantumViolet)),
                                CircleShape
                            )
                            .background(ObsidianElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "Google profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = displayName.take(1).uppercase().ifBlank { "S" },
                                style = MaterialTheme.typography.headlineLarge,
                                color = ElectricCyan
                            )
                        }
                    }

                    Spacer(Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = NovaMint,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "GOOGLE VERIFIED",
                                style = MaterialTheme.typography.labelSmall,
                                color = NovaMint
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = displayName.ifBlank { "Student" },
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        if (!email.isNullOrBlank()) {
                            Text(
                                text = email,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Branch & Semester Default Preferences
        item {
            HolographicGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerEntrance(1),
                accentColor = QuantumViolet,
                contentPadding = 16.dp
            ) {
                Column {
                    Text(
                        text = "ACADEMIC PROFILE",
                        style = MaterialTheme.typography.labelMedium,
                        color = QuantumViolet
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Default Branch", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EngineeringBranch.entries) { branch ->
                            FuturisticFilterChip(
                                label = branch.code,
                                selected = activeBranch == branch,
                                accentColor = QuantumViolet,
                                onClick = { onUpdatePreferences(branch, activeSemester) }
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Active Semester", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items((1..8).toList()) { sem ->
                            FuturisticFilterChip(
                                label = "SEM 0$sem",
                                selected = activeSemester == sem,
                                accentColor = ElectricCyan,
                                onClick = { onUpdatePreferences(activeBranch, sem) }
                            )
                        }
                    }
                }
            }
        }

        // Overall Mastery Bars Across All 8 Semesters
        item {
            HolographicGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .gsapStaggerEntrance(2),
                accentColor = NovaMint,
                contentPadding = 16.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SEMESTER MASTERY",
                            style = MaterialTheme.typography.labelMedium,
                            color = NovaMint
                        )
                        Text(
                            text = "$totalSolved / $totalPapers SOLVED",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    semesterStats.forEach { stat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SEM 0${stat.semester}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                modifier = Modifier.width(56.dp)
                            )
                            GlowingProgressBar(
                                progress = stat.completionFraction,
                                modifier = Modifier.weight(1f),
                                startColor = if (stat.semester % 2 == 0) QuantumViolet else ElectricCyan,
                                endColor = NovaMint
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "${stat.solvedPapers}/${stat.totalPapers}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.width(34.dp)
                            )
                        }
                    }
                }
            }
        }

        // Sign Out Button
        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .gsapStaggerEntrance(3)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CrimsonPulse.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonPulse)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Sign out of Google",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}
