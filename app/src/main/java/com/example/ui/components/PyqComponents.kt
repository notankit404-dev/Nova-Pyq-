package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DifficultyLevel
import com.example.data.PaperState
import com.example.data.PyqPaper
import com.example.ui.motion.HolographicGlassCard
import com.example.ui.motion.gsapStaggerEntrance
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NovaMint
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PyqPaperCard(
    paper: PyqPaper,
    paperState: PaperState?,
    index: Int,
    onOpenPaper: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
    animationTrigger: Any = Unit
) {
    val solved = paperState?.solved == true
    val bookmarked = paperState?.bookmarked == true
    val accent = when {
        solved -> NovaMint
        paper.customUploaded -> SolarAmber
        paper.difficulty == DifficultyLevel.TOUGH -> QuantumViolet
        else -> ElectricCyan
    }

    HolographicGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .gsapStaggerEntrance(index = index, trigger = animationTrigger)
            .testTag("paper_card_${paper.id}"),
        accentColor = accent,
        onClick = onOpenPaper,
        contentPadding = 16.dp
    ) {
        Column {
            // Top Meta Row: Course Code + Year + Branch + Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = paper.subjectCode,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "SEM 0${paper.semester} • ${paper.branch.code} • ${paper.year}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_btn_${paper.id}")
                ) {
                    Icon(
                        imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (bookmarked) "Remove bookmark" else "Bookmark paper",
                        tint = if (bookmarked) ElectricCyan else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Subject Title
            Text(
                text = paper.subjectName,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(10.dp))

            // Tags + Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TagBadge(paper.examType.label, ObsidianElevated, TextPrimary)
                TagBadge(
                    paper.difficulty.label,
                    accent.copy(alpha = 0.14f),
                    accent
                )
                if (paper.customUploaded) {
                    TagBadge(
                        "MY UPLOAD",
                        SolarAmber.copy(alpha = 0.15f),
                        SolarAmber,
                        icon = Icons.Rounded.CloudUpload
                    )
                }
                if (solved) {
                    Spacer(Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Solved",
                            tint = NovaMint,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "SOLVED",
                            style = MaterialTheme.typography.labelSmall,
                            color = NovaMint
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Footer Metadata
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${paper.durationMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${paper.questions.size} Qs • ${paper.totalMarks} Marks",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.85f))
                )
            }
        }
    }
}

@Composable
fun TagBadge(
    label: String,
    background: Color,
    contentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(11.dp)
            )
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor
        )
    }
}

@Composable
fun FuturisticFilterChip(
    label: String,
    selected: Boolean,
    accentColor: Color = ElectricCyan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accentColor.copy(alpha = 0.2f) else ObsidianElevated.copy(alpha = 0.72f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) accentColor else Color(0xFF23324D)
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) accentColor else TextSecondary
            )
        }
    }
}
