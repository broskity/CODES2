package com.appsdevs.popit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation. background
import androidx.compose.foundation.border
import androidx.compose. foundation.clickable
import androidx.compose. foundation.layout. Arrangement
import androidx.compose.foundation. layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose. foundation.layout.Row
import androidx.compose.foundation.layout. Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout. fillMaxSize
import androidx.compose.foundation.layout. fillMaxWidth
import androidx.compose.foundation. layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose. foundation.layout.size
import androidx.compose.foundation.layout. width
import androidx. compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose. foundation.lazy.grid.LazyVerticalGrid
import androidx. compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation. shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx. compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose. material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime. Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime. remember
import androidx.compose.runtime.setValue
import androidx.compose. ui.Alignment
import androidx.compose. ui.Modifier
import androidx.compose. ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics. Brush
import androidx. compose.ui.graphics.Color
import androidx.compose.ui. text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui. unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window. DialogProperties

// ==================== BANNER COLOR SELECTOR ====================

@Composable
fun BannerColorSelector(
    currentColorId: Int,
    onColorSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(if (BannerColors.isAnimated(currentColorId)) 1 else 0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults. cardColors(containerColor = Color(0xFF1A1A2E)),
            elevation = CardDefaults. cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    . background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF2A1A4A), Color(0xFF1A1A2E))
                        )
                    )
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier. fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🎨", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Choose Banner",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text("✕", fontSize = 18.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Preview
                HorizontalProfileBanner(
                    bannerColorId = currentColorId,
                    width = 260.dp,
                    height = 100.dp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = BannerColors.getById(currentColorId).name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight. Bold,
                    color = if (BannerColors.isAnimated(currentColorId))
                        Color(0xFFFFD700) else BannerColors.getById(currentColorId).secondaryColor
                )

                if (BannerColors.isAnimated(currentColorId)) {
                    Text(
                        text = "✨ Animated",
                        fontSize = 11.sp,
                        color = Color(0xFFFFD700).copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier. height(16.dp))

                // Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color. Transparent,
                    contentColor = Color.White,
                    indicator = { tabPositions ->
                        TabRowDefaults. Indicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color(0xFFFF6D00)
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                "🎨 Static (${BannerColors. staticColors.size})",
                                color = if (selectedTab == 0) Color.White else Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                "✨ Animated (${BannerColors.animatedBanners.size})",
                                color = if (selectedTab == 1) Color(0xFFFFD700) else Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier. height(16.dp))

                // Content
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        . height(300.dp)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            val rows = BannerColors.staticColors.chunked(3)
                            rows.forEach { row ->
                                Row(
                                    modifier = Modifier. fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    row.forEach { bannerColor ->
                                        BannerThumbnail(
                                            bannerColorId = bannerColor.id,
                                            isSelected = bannerColor. id == currentColorId,
                                            onClick = { onColorSelected(bannerColor.id) }
                                        )
                                    }
                                    repeat(3 - row.size) {
                                        Spacer(modifier = Modifier.width(100.dp))
                                    }
                                }
                            }
                        }
                        1 -> {
                            Text(
                                text = "✨ Premium Animated Banners",
                                fontSize = 12.sp,
                                color = Color(0xFFFFD700),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            BannerColors.animatedBanners.forEach { banner ->
                                AnimatedBannerOption(
                                    banner = banner,
                                    isSelected = banner.id == currentColorId,
                                    onClick = { onColorSelected(banner.id) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier. height(16.dp))

                // Done button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text(
                        text = "✓ Done",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedBannerOption(
    banner:  BannerColor,
    isSelected:  Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "optionScale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFFFD700).copy(alpha = 0.15f)
            else Color(0xFF0F0F1A).copy(alpha = 0.5f)
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) Color(0xFFFFD700) else Color.White. copy(alpha = 0.2f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(55.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                HorizontalProfileBanner(
                    bannerColorId = banner.id,
                    width = 120.dp,
                    height = 55.dp
                )
            }

            Spacer(modifier = Modifier. width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = banner.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "✨ Animated Effect",
                    fontSize = 11.sp,
                    color = Color(0xFFFFD700).copy(alpha = 0.8f)
                )
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFD700)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✓", fontSize = 14.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==================== AVATAR SELECTOR DIALOG ====================

@Composable
fun AvatarSelectorDialog(
    currentAvatarId: Int,
    onAvatarSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(if (GeneratedAvatars.isAnimated(currentAvatarId)) 1 else 0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    . background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF2A1A4A), Color(0xFF1A1A2E))
                        )
                    )
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement. SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "👤", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Choose Avatar",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color. White
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text("✕", fontSize = 18.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Preview
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .border(3.dp, Color(0xFF4CAF50), CircleShape)
                ) {
                    GeneratedAvatar(
                        avatarId = currentAvatarId,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = GeneratedAvatars.getById(currentAvatarId).name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (GeneratedAvatars.isAnimated(currentAvatarId))
                        Color(0xFFFFD700) else Color.White
                )

                if (GeneratedAvatars.isAnimated(currentAvatarId)) {
                    Text(
                        text = "✨ Animated",
                        fontSize = 11.sp,
                        color = Color(0xFFFFD700).copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    indicator = { tabPositions ->
                        TabRowDefaults. Indicator(
                            modifier = Modifier. tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color(0xFF4CAF50)
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                "🎭 Static (${GeneratedAvatars. staticAvatars.size})",
                                color = if (selectedTab == 0) Color.White else Color. White.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                "✨ Animated (${GeneratedAvatars. animatedAvatars.size})",
                                color = if (selectedTab == 1) Color(0xFFFFD700) else Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Avatar grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        . weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val avatarList = if (selectedTab == 0)
                        GeneratedAvatars.staticAvatars
                    else
                        GeneratedAvatars.animatedAvatars

                    itemsIndexed(avatarList) { _, avatar ->
                        GeneratedAvatarThumbnail(
                            avatarId = avatar.id,
                            isSelected = avatar.id == currentAvatarId,
                            onClick = { onAvatarSelected(avatar.id) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Done button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults. buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text(
                        text = "✓ Done",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}