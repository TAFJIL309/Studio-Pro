package com.example.feature.billing

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feature.editor.MainViewModel

@Composable
fun BillingScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedPlanIsAnnual by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A0A0A))
                    .statusBarsPadding()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AI Studio Premium",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }
        },
        containerColor = Color(0xFF0A0A0A)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon header
            item {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF9E00FF), Color(0xFF00E5FF))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = "Premium Badge",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // Big Typography Headline
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Unlock Unlimited Creative Power",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Experience professional 8K AI enhancements, generative fills, sky replacements, and fully unlocked background engines with zero speed limits.",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }

            // Current State Badge (Free / PRO)
            item {
                Box(
                    modifier = Modifier
                        .background(
                            if (uiState.isProUser) Color(0xFF00E5FF).copy(0.12f) else Color.DarkGray.copy(0.3f),
                            RoundedCornerShape(30.dp)
                        )
                        .border(
                            1.dp,
                            if (uiState.isProUser) Color(0xFF00E5FF).copy(0.4f) else Color.Gray.copy(0.2f),
                            RoundedCornerShape(30.dp)
                        )
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (uiState.isProUser) "ACTIVE SUBSCRIBER: PRO UNLOCKED" else "CURRENT PLAN: FREE TIER",
                        color = if (uiState.isProUser) Color(0xFF00E5FF) else Color.LightGray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Annual vs Monthly Tab selector
            item {
                Row(
                    modifier = Modifier
                        .background(Color(0xFF141414), RoundedCornerShape(24.dp))
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selectedPlanIsAnnual) Color(0xFF1E1E1E) else Color.Transparent)
                            .clickable { selectedPlanIsAnnual = true }
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "ANNUAL (SAVE 40%)",
                            color = if (selectedPlanIsAnnual) Color.White else Color.Gray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (!selectedPlanIsAnnual) Color(0xFF1E1E1E) else Color.Transparent)
                            .clickable { selectedPlanIsAnnual = false }
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "MONTHLY",
                            color = if (!selectedPlanIsAnnual) Color.White else Color.Gray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Plan details box
            item {
                val priceText = if (selectedPlanIsAnnual) "$29.99 / year" else "$4.99 / month"
                val subtitleText = if (selectedPlanIsAnnual) "Saves $30 annually, billed once a year" else "Cancel anytime, billed monthly"

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF141414))
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(Color(0xFF9E00FF).copy(0.4f), Color(0xFF00E5FF).copy(0.4f))
                            ),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (selectedPlanIsAnnual) "Annual Premium Pass" else "Monthly Pro Pass",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = subtitleText,
                                    color = Color.Gray,
                                    fontSize = 10.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = priceText,
                                    color = Color(0xFF00E5FF),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color(0xFF222222))
                        Spacer(modifier = Modifier.height(16.dp))

                        // Features list
                        PremiumFeatureItem("Unlimited 8K AI Enhancements & upscale")
                        PremiumFeatureItem("Full Generative Fill & Object Replacer access")
                        PremiumFeatureItem("Full HD Sky Replacement (Sunset, Galaxy, stars)")
                        PremiumFeatureItem("Advanced Professional Face & Skin Retouch")
                        PremiumFeatureItem("Studio Background matting templates")
                        PremiumFeatureItem("No watermark, lossless export")
                        PremiumFeatureItem("100% Ad-Free professional darkroom UI")
                    }
                }
            }

            // Interactive Subscribe Trigger button
            item {
                Button(
                    onClick = {
                        viewModel.toggleProUser()
                        onNavigateBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9E00FF)
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = "Subscribe", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.isProUser) "SWITCH TO FREE TRIAL" else "UPGRADE INSTANTLY (MOCK GOOGLE PLAY)",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Legal Footer Links
            item {
                Text(
                    text = "Billed securely via Google Play. Subscription auto-renews at the end of each billing cycle. You can modify or cancel your plan in your Google Play account configurations anytime.",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun PremiumFeatureItem(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Feature Unlocked",
            tint = Color(0xFF00E5FF),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp
        )
    }
}
