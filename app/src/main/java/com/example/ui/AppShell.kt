package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.signOut
import com.example.data.PyqPaper
import com.example.data.PyqRepository
import com.example.data.UiState
import com.example.ui.motion.CyberGridBackground
import com.example.ui.screens.AddPaperSheet
import com.example.ui.screens.PaperDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SemestersScreen
import com.example.ui.screens.VaultHomeScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

private enum class NovaDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    VAULT("vault", "Vault", Icons.Rounded.Home, Icons.Outlined.Home),
    SEMESTERS("semesters", "Semesters", Icons.Rounded.GridView, Icons.Outlined.GridView),
    SAVED("saved", "Saved", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder),
    PROFILE("profile", "Profile", Icons.Rounded.Person, Icons.Outlined.PersonOutline)
}

@Composable
fun AppShell(currentUser: FirebaseUser) {
    val uid = currentUser.uid
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: PyqViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PyqViewModel(
                    repository = PyqRepository(db),
                    currentUserId = uid,
                    initialDisplayName = currentUser.displayName ?: "Student",
                    initialEmail = currentUser.email,
                    initialPhotoUrl = currentUser.photoUrl?.toString()
                )
            }
        }
    )

    val allPapers by viewModel.allPapers.collectAsStateWithLifecycle()
    val filteredPapers by viewModel.filteredPapers.collectAsStateWithLifecycle()
    val paperStates by viewModel.paperStates.collectAsStateWithLifecycle()
    val semesterStats by viewModel.semesterStats.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val userProfileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(NovaDestination.VAULT) }
    var selectedPaper by remember { mutableStateOf<PyqPaper?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    // If a paper is open, show full-screen interactive exam viewer
    val activePaper = selectedPaper
    if (activePaper != null) {
        PaperDetailScreen(
            paper = activePaper,
            paperState = paperStates[activePaper.id],
            isSaving = isSaving,
            onBack = { selectedPaper = null },
            onToggleBookmark = { viewModel.toggleBookmark(activePaper.id) },
            onToggleSolved = { viewModel.toggleSolved(activePaper.id) },
            onSaveNote = { note -> viewModel.savePersonalNote(activePaper.id, note) },
            onDeleteCustom = {
                viewModel.deleteCustomPaper(activePaper.id) {
                    selectedPaper = null
                }
            }
        )
        return
    }

    val profile = (userProfileState as? UiState.Success)?.data

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        CyberGridBackground()

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            if (useRail) {
                NavigationRail(
                    containerColor = ObsidianSurface.copy(alpha = 0.92f),
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(Modifier.height(16.dp))
                    NovaDestination.entries.forEach { dest ->
                        val isSelected = currentTab == dest
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { currentTab = dest },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ObsidianVoid,
                                selectedTextColor = ElectricCyan,
                                indicatorColor = ElectricCyan,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            ),
                            modifier = Modifier.testTag("nav_${dest.route}")
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        (fadeIn() + slideInHorizontally { it / 16 }) togetherWith
                            (fadeOut() + slideOutHorizontally { -it / 16 })
                    },
                    label = "tab_switch"
                ) { tab ->
                    when (tab) {
                        NovaDestination.VAULT -> VaultHomeScreen(
                            displayName = profile?.displayName ?: currentUser.displayName ?: "Student",
                            photoUrl = profile?.photoUrl?.ifBlank { null } ?: currentUser.photoUrl?.toString(),
                            allPapers = allPapers,
                            filteredPapers = filteredPapers,
                            paperStates = paperStates,
                            semesterStats = semesterStats,
                            filters = filters,
                            onSearchChange = viewModel::setSearchQuery,
                            onSelectSemester = viewModel::selectSemesterFilter,
                            onSelectBranch = viewModel::selectBranchFilter,
                            onResetFilters = viewModel::resetFilters,
                            onOpenPaper = { selectedPaper = it },
                            onToggleBookmark = viewModel::toggleBookmark,
                            onOpenAddPaper = { showAddSheet = true },
                            onNavigateProfile = { currentTab = NovaDestination.PROFILE }
                        )

                        NovaDestination.SEMESTERS -> SemestersScreen(
                            allPapers = allPapers,
                            paperStates = paperStates,
                            semesterStats = semesterStats,
                            onOpenPaper = { selectedPaper = it },
                            onToggleBookmark = viewModel::toggleBookmark,
                            onOpenAddPaper = { showAddSheet = true }
                        )

                        NovaDestination.SAVED -> SavedScreen(
                            allPapers = allPapers,
                            paperStates = paperStates,
                            onOpenPaper = { selectedPaper = it },
                            onToggleBookmark = viewModel::toggleBookmark
                        )

                        NovaDestination.PROFILE -> ProfileScreen(
                            displayName = profile?.displayName ?: currentUser.displayName ?: "Student",
                            email = profile?.email?.ifBlank { null } ?: currentUser.email,
                            photoUrl = profile?.photoUrl?.ifBlank { null } ?: currentUser.photoUrl?.toString(),
                            profile = profile,
                            semesterStats = semesterStats,
                            onUpdatePreferences = viewModel::updatePreferences,
                            onSignOut = {
                                signOut(credentialManager, scope)
                            }
                        )
                    }
                }

                // Floating Glassmorphic Bottom Navigation Bar (Compact screens)
                if (!useRail) {
                    FloatingGlassBottomBar(
                        currentTab = currentTab,
                        onSelectTab = { currentTab = it },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (useRail) 20.dp else 94.dp, start = 16.dp, end = 16.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianCard,
                        contentColor = TextPrimary,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        AddPaperSheet(
            isSaving = isSaving,
            onDismiss = { showAddSheet = false },
            onSubmit = { code, name, branch, sem, year, type, diff, dur, marks, qRaw ->
                viewModel.addCustomPaper(
                    subjectCode = code,
                    subjectName = name,
                    branch = branch,
                    semester = sem,
                    year = year,
                    examType = type,
                    difficulty = diff,
                    durationMinutes = dur,
                    totalMarks = marks,
                    questionsRaw = qRaw,
                    onComplete = { showAddSheet = false }
                )
            }
        )
    }
}

@Composable
private fun FloatingGlassBottomBar(
    currentTab: NovaDestination,
    onSelectTab: (NovaDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(ElectricCyan.copy(alpha = 0.38f), QuantumViolet.copy(alpha = 0.32f))
                ),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        color = ObsidianCard.copy(alpha = 0.94f),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NovaDestination.entries.forEach { dest ->
                val selected = currentTab == dest
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (selected) {
                                Brush.horizontalGradient(
                                    listOf(ElectricCyan.copy(alpha = 0.24f), QuantumViolet.copy(alpha = 0.2f))
                                )
                            } else {
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .clickable { onSelectTab(dest) }
                        .padding(horizontal = if (selected) 14.dp else 10.dp, vertical = 10.dp)
                        .testTag("nav_${dest.route}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                        tint = if (selected) ElectricCyan else TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    if (selected) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                    }
                }
            }
        }
    }
}
