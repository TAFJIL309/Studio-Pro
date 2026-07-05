package com.example.feature.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.data.ProjectEntity
import com.example.feature.editor.MainViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToEditor: () -> Unit,
    onNavigateToCamera: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToBilling: () -> Unit
) {
    val projects by viewModel.projects.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF050505))
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Studio Pro",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "AI CREATIVE CLOUD",
                            color = Color(0xFF818CF8), // Indigo-400
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // PRO Badge
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF6366F1).copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFF6366F1).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .clickable { onNavigateToBilling() }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "PRO",
                                color = Color(0xFF93C5FD), // Light blue text
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Avatar settings entry
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E293B)) // slate-800
                                .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                                .clickable { onNavigateToSettings() },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.sweepGradient(
                                            listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A0A0A).copy(0.9f))
                    .navigationBarsPadding()
                    .border(width = 1.dp, color = Color.White.copy(0.05f))
                    .padding(horizontal = 32.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left menu: Home
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clickable { /* Already home */ }
                            .padding(8.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.size(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(modifier = Modifier.width(20.dp).height(2.dp).background(Color(0xFF818CF8)))
                            Box(modifier = Modifier.width(20.dp).height(2.dp).background(Color(0xFF818CF8)))
                            Box(modifier = Modifier.width(20.dp).height(2.dp).background(Color(0xFF818CF8)))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "HOME",
                            color = Color(0xFF818CF8),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    // Middle FAB: Custom floating gradient button
                    Box(
                        modifier = Modifier
                            .offset(y = (-20).dp)
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
                                )
                            )
                            .clickable {
                                // Add/Create action: loads landscape sample and enters editor
                                viewModel.loadSamplePhoto("Landscape")
                                onNavigateToEditor()
                            }
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color(0xFF050505)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "New Project",
                                    tint = Color.Black,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Right menu: Camera / Capture
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clickable { onNavigateToCamera() }
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Camera",
                            tint = Color.White.copy(alpha = 0.4f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "CAMERA",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        },
        containerColor = Color(0xFF050505)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Hero premium dynamic Banner: AI Photo Enhancer
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1A1A2E), Color(0xFF121212))
                            )
                        )
                        .border(1.dp, Color.White.copy(0.05f), RoundedCornerShape(24.dp))
                        .clickable {
                            viewModel.loadSamplePhoto("Landscape")
                            onNavigateToEditor()
                        }
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Left column
                        Column(
                            modifier = Modifier
                                .weight(1.8f)
                                .fillMaxHeight()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF818CF8)) // Indigo-400
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "NEW MODEL V4.2",
                                    color = Color(0xFF818CF8),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 1.sp
                                )
                            }
                            Text(
                                text = "AI Photo\nEnhancer",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 28.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = "Restore details, fix blur, and upscale to 8K in seconds.",
                                color = Color(0xFF94A3B8), // slate-400
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                        
                        // Right column: split-slider photo layout
                        Box(
                            modifier = Modifier
                                .weight(1.2f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp))
                        ) {
                            AsyncImage(
                                model = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&q=80&w=400",
                                contentDescription = "AI Enhancer preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            // Split line slider simulation
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(0.5f)
                                    .align(Alignment.CenterStart)
                                    .border(
                                        width = 1.dp,
                                        color = Color.White,
                                        shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
                                    )
                                    .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp))
                            ) {
                                AsyncImage(
                                    model = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&q=10&w=400",
                                    contentDescription = "Blurred source",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }

            // Quick Tools Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tool 1: Retouch
                    QuickToolItem(
                        label = "Retouch",
                        onClick = {
                            viewModel.loadSamplePhoto("Portrait")
                            onNavigateToEditor()
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .border(2.dp, Color(0xFF818CF8), RoundedCornerShape(4.dp))
                        )
                    }

                    // Tool 2: BG Eraser
                    QuickToolItem(
                        label = "BG Eraser",
                        onClick = {
                            viewModel.loadSamplePhoto("Portrait")
                            onNavigateToEditor()
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(12.dp)
                                .background(Color(0xFFC084FC).copy(0.4f), RoundedCornerShape(2.dp))
                                .border(1.dp, Color(0xFFC084FC), RoundedCornerShape(2.dp))
                        )
                    }

                    // Tool 3: Generative
                    QuickToolItem(
                        label = "Generative",
                        onClick = {
                            viewModel.loadSamplePhoto("E-commerce")
                            onNavigateToEditor()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoFixHigh,
                            contentDescription = "Generative",
                            tint = Color(0xFF38BDF8), // sky-400
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Tool 4: Filters
                    QuickToolItem(
                        label = "Filters",
                        onClick = {
                            viewModel.loadSamplePhoto("Landscape")
                            onNavigateToEditor()
                        }
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.size(20.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Box(modifier = Modifier.size(9.dp).background(Color(0xFF34D399), RoundedCornerShape(1.dp)))
                                Box(modifier = Modifier.size(9.dp).background(Color(0xFF34D399).copy(0.5f), RoundedCornerShape(1.dp)))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Box(modifier = Modifier.size(9.dp).background(Color(0xFF34D399).copy(0.3f), RoundedCornerShape(1.dp)))
                                Box(modifier = Modifier.size(9.dp).background(Color(0xFF34D399).copy(0.1f), RoundedCornerShape(1.dp)))
                            }
                        }
                    }
                }
            }

            // Extra Tool Shortcuts bar
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        ShortcutPill("Sky Swap", Icons.Default.FilterHdr) {
                            viewModel.loadSamplePhoto("Landscape")
                            onNavigateToEditor()
                        }
                    }
                    item {
                        ShortcutPill("Manual Editor", Icons.Default.Tune) {
                            viewModel.loadSamplePhoto("Landscape")
                            onNavigateToEditor()
                        }
                    }
                    item {
                        ShortcutPill("Collage Maker", Icons.Default.PhotoAlbum) {
                            viewModel.loadSamplePhoto("Landscape")
                            onNavigateToEditor()
                        }
                    }
                    item {
                        ShortcutPill("AI Camera", Icons.Default.Camera) {
                            onNavigateToCamera()
                        }
                    }
                }
            }

            // TRY SAMPLE CONTEST PRESETS
            item {
                Text(
                    text = "Try Creative Templates",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        SampleTemplateCard("Landscape Sunset", "Mountain & golden sky", "Landscape", viewModel, onNavigateToEditor)
                    }
                    item {
                        SampleTemplateCard("Fashion Model", "Studio light backdrop", "Portrait", viewModel, onNavigateToEditor)
                    }
                    item {
                        SampleTemplateCard("Luxury Product", "Sleek obsidian pedestal", "E-commerce", viewModel, onNavigateToEditor)
                    }
                }
            }

            // RECENT PROJECTS HEADER
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RECENT PROJECTS",
                        color = Color(0xFFCBD5E1), // slate-300
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    if (projects.isNotEmpty()) {
                        Text(
                            text = "${projects.size} saved",
                            color = Color(0xFF818CF8), // Indigo-400
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Recent Projects content
            if (projects.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF121212))
                            .border(1.dp, Color.White.copy(0.05f), RoundedCornerShape(16.dp))
                            .clickable {
                                viewModel.loadSamplePhoto("Landscape")
                                onNavigateToEditor()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Add project",
                                tint = Color.Gray,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "No projects yet. Tap any tool to start!",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                items(projects) { project ->
                    ProjectRow(
                        project = project,
                        onClick = {
                            viewModel.openProject(project)
                            onNavigateToEditor()
                        },
                        onDelete = {
                            viewModel.deleteProject(project.id)
                        }
                    )
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun QuickToolItem(
    label: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .width(72.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(0.05f))
                .border(1.dp, Color.White.copy(0.1f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }
        Text(
            text = label,
            color = Color(0xFF94A3B8), // slate-400
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ShortcutPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(Color.White.copy(0.05f), RoundedCornerShape(20.dp))
            .border(1.dp, Color.White.copy(0.05f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF818CF8), // Indigo-400
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun SampleTemplateCard(
    title: String,
    description: String,
    type: String,
    viewModel: MainViewModel,
    onNavigateToEditor: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(160.dp)
            .height(110.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF121212))
            .border(1.dp, Color.White.copy(0.05f), RoundedCornerShape(14.dp))
            .clickable {
                viewModel.loadSamplePhoto(type)
                onNavigateToEditor()
            }
            .padding(14.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Column {
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                color = Color(0xFF94A3B8), // slate-400
                fontSize = 10.sp,
                lineHeight = 12.sp
            )
        }
    }
}

@Composable
fun ProjectRow(
    project: ProjectEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val formatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    val dateString = formatter.format(Date(project.modifiedTime))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF121212))
            .border(1.dp, Color.White.copy(0.05f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Render local project thumbnail
            val imageFile = File(project.currentImagePath)
            if (imageFile.exists()) {
                AsyncImage(
                    model = imageFile,
                    contentDescription = project.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Project",
                        tint = Color.LightGray
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Edited $dateString • Project",
                    color = Color(0xFF64748B), // slate-500
                    fontSize = 10.sp
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Project",
                    tint = Color(0xFFEF4444).copy(0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
