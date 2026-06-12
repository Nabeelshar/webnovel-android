package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Book
import com.example.model.WebnovelRepository
import com.example.ui.components.GamifiedCheckInGrid

enum class BottomTab(val routeLabel: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    LIBRARY("Library", Icons.Default.AutoStories),
    FEATURED("Featured", Icons.Default.Explore),
    CREATE("Create", Icons.Default.Create),
    PROFILE("Profile", Icons.Default.Person)
}

@Composable
fun MainBottomTabShell(
    onBookClick: (Book) -> Unit,
    onDirectReadClick: (Book) -> Unit
) {
    var selectedTab by remember { mutableStateOf(BottomTab.FEATURED) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                BottomTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab.routeLabel, fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.routeLabel) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF1E52E6),
                            selectedTextColor = Color(0xFF1E52E6),
                            indicatorColor = Color(0xFF1E52E6).copy(alpha = 0.12f),
                            unselectedIconColor = Color(0xFF757575),
                            unselectedTextColor = Color(0xFF757575)
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.routeLabel.lowercase()}")
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                BottomTab.LIBRARY -> LibraryTabScreen(onBookClick = onBookClick)
                BottomTab.FEATURED -> FeaturedTabScreen(onBookClick = onBookClick)
                BottomTab.CREATE -> CreateTabScreen()
                BottomTab.PROFILE -> ProfileTabScreen()
            }
        }
    }
}

/* ==========================================================================
   Library Screen Tab (Dense 3-column Cover grid)
   ========================================================================== */
@Composable
fun LibraryTabScreen(
    onBookClick: (Book) -> Unit
) {
    val booksList = WebnovelRepository.books

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
    ) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "My Library",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF111827)
                )
                Text(
                    text = "Sync offline completed readings",
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            }
            IconButton(
                onClick = {},
                modifier = Modifier.background(Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Sort library",
                    tint = Color(0xFF1F2937)
                )
            }
        }

        // Library grid of books
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                // Horizontal quick actions box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE0E7FF).copy(alpha = 0.5f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E52E6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Update,
                                contentDescription = "Sync",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Automatic Reading Sync", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF312E81))
                            Text("Fast sync 3 stories in background", fontSize = 11.sp, color = Color(0xFF4F46E5))
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Arrow right",
                        tint = Color(0xFF3F51B5)
                    )
                }
            }

            // 3-Column layout representation built nicely with nested Rows
            items(1) {
                val chunks = booksList.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    chunks.forEach { rowBooks ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (book in rowBooks) {
                                Box(modifier = Modifier.weight(1f)) {
                                    LibraryBookCard(book = book, onClick = { onBookClick(book) })
                                }
                            }
                            // Fill remaining space if the row is incomplete
                            val rem = 3 - rowBooks.size
                            if (rem > 0) {
                                for (i in 0 until rem) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryBookCard(
    book: Book,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        // Book Cover relative box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.75f) // 3:4 aspect ratio
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(colors = listOf(book.colorStart, book.colorEnd)))
                .border(1.dp, Color(0xFFE5E7EB).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
        ) {
            // Left-edge spine shadow for 3D book feel
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Transparent
                            )
                        )
                    )
                    .align(Alignment.CenterStart)
            )

            // Dynamic texture overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.12f),
                                Color.Black.copy(alpha = 0.15f)
                            )
                        )
                    )
            )

            // Stylized background graphics
            Text(
                text = book.iconEmoji,
                fontSize = 40.sp,
                modifier = Modifier
                    .alpha(0.4f)
                    .align(Alignment.Center)
            )

            // Absolute overlays on top
            // 1. Updated Ribbon flag top-left
            if (book.isUpdated) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .background(
                            Color.Red,
                            RoundedCornerShape(bottomEnd = 8.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "UPDATED",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }

            // 2. Numeric pending badge bottom-right
            if (book.unreadBadge != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .background(Color.Red, CircleShape)
                        .size(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = book.unreadBadge,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Book initials styled centrally on covers with a subtle background capsule
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = book.title.split(" ").take(2).map { it.first() }.joinToString(""),
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Book title & details underneath cover
        Text(
            text = book.title,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = Color(0xFF1F2937)
        )
        Text(
            text = book.author,
            fontSize = 11.sp,
            color = Color(0xFF6B7280),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/* ==========================================================================
   Discovery Tab Screen (Featured Top bar toggle, Blurred backgrounds)
   ========================================================================== */
@Composable
fun FeaturedTabScreen(
    onBookClick: (Book) -> Unit
) {
    val booksList = WebnovelRepository.books
    var isMaleSelected by remember { mutableStateOf(true) }
    var activeSliderIndex by remember { mutableStateOf(0) }
    val featuredBook = booksList[activeSliderIndex]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Top App Bar Discovery Hub
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Male / Female toggle left
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFF3F4F6))
                        .padding(2.dp)
                ) {
                    Text(
                        text = "Male",
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isMaleSelected) Color(0xFF1E52E6) else Color.Transparent)
                            .clickable { isMaleSelected = true }
                            .padding(vertical = 6.dp, horizontal = 16.dp),
                        color = if (isMaleSelected) Color.White else Color(0xFF4B5563),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Female",
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (!isMaleSelected) Color(0xFFE11D48) else Color.Transparent)
                            .clickable { isMaleSelected = false }
                            .padding(vertical = 6.dp, horizontal = 16.dp),
                        color = if (!isMaleSelected) Color.White else Color(0xFF4B5563),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                // Search, History Clock on Right
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search novs", tint = Color(0xFF1F2937))
                    }
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Default.History, contentDescription = "History clock", tint = Color(0xFF1F2937))
                    }
                }
            }
        }

        // Active Banner slider carousel
        item {
            // Floating, padded glowing Banner Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(205.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                featuredBook.colorStart.copy(alpha = 0.9f),
                                featuredBook.colorEnd.copy(alpha = 0.95f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(16.dp)
            ) {
                // Interactive swipe/selection indicator row
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    booksList.forEachIndexed { idx, _ ->
                        Box(
                            modifier = Modifier
                                .clickable { activeSliderIndex = idx }
                                .size(if (idx == activeSliderIndex) 14.dp else 8.dp, 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (idx == activeSliderIndex) Color.White else Color.White.copy(alpha = 0.4f))
                        )
                    }
                }

                // Card info inside carousel sliding screen
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 12.dp) // Leave spacer height for indicators
                        .clickable { onBookClick(featuredBook) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Small Book cover card representation (aspect ratio 3:4)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight(0.85f)
                            .aspectRatio(0.75f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.linearGradient(colors = listOf(featuredBook.colorStart, featuredBook.colorEnd)))
                            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(5.dp)
                                .background(Brush.horizontalGradient(colors = listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent)))
                                .align(Alignment.CenterStart)
                        )
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(featuredBook.iconEmoji, fontSize = 28.sp)
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "FEATURED SPOTLIGHT",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = featuredBook.title,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Author: ${featuredBook.author}",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = featuredBook.synopsis,
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 10.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 13.sp
                        )
                    }
                }
            }
        }

        // Section header
        item {
            Box(
                modifier = Modifier
                    .fillModifier()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Trending Ranking Charts",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = Color(0xFF1E2937)
                    )
                    Text(
                        "See All",
                        fontSize = 12.sp,
                        color = Color(0xFF1E52E6),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // "Grid of 3" ranking screen list items
        itemsIndexed(booksList) { index, book ->
            val rankColor = when (index) {
                0 -> Color(0xFFFFD700) // Gold
                1 -> Color(0xFF94A3B8) // Silver
                2 -> Color(0xFFCD7F32) // Bronze
                else -> Color(0xFFE2E8F0) // Cool Slate
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onBookClick(book) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Massive semi-transparent ranking number behind cover image
                    Box(
                        modifier = Modifier.size(80.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        // Giant ranking backdrop text
                        Text(
                            text = (index + 1).toString(),
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Black,
                            color = rankColor.copy(alpha = if (index < 3) 0.65f else 0.45f),
                            modifier = Modifier.offset(x = (-4).dp, y = (-8).dp)
                        )

                        // Unblurred book cover layout shifted right
                        Box(
                            modifier = Modifier
                                .size(54.dp, 72.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.linearGradient(colors = listOf(book.colorStart, book.colorEnd)))
                                .border(1.dp, Color(0xFFE5E7EB).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .align(Alignment.CenterEnd)
                        ) {
                            // Left-edge spine shadow for 3D book feel
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(4.5.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.25f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                    .align(Alignment.CenterStart)
                            )
                            // Content
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(book.iconEmoji, fontSize = 20.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.title,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = Color(0xFF111827),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "by ${book.author} | • ${book.genre}",
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        // Custom tiny color genre status bar tag
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFE0E7FF))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "TOP ${index + 1}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E52E6)
                                )
                            }
                            Text(
                                text = "⭐ ${book.rating} (${book.reviewsCount} reviews)",
                                fontSize = 11.sp,
                                color = Color(0xFFD97706),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = "Trending rising indicator",
                        tint = when (index) {
                            0 -> Color(0xFFE11D48) // Rose-600
                            1 -> Color(0xFF4F46E5) // Indigo-600
                            else -> Color.Gray
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// Extension to cleanly define modifier filling
fun Modifier.fillModifier(): Modifier = this.fillMaxWidth()

/* ==========================================================================
   Create Tab Screen (Mock Writer Portal Metrics with diagrams)
   ========================================================================== */
@Composable
fun CreateTabScreen() {
    var isWritingDraft by remember { mutableStateOf(false) }
    var draftTitle by remember { mutableStateOf("") }
    var draftContent by remember { mutableStateOf("") }
    val writtenDrafts = remember { mutableStateListOf(
        "Ch 1: Shadow Monarch Return - Draft",
        "Celestial Alchemist - Arc 2 Plot Notes",
        "Mu Xiaoruan Rebirth Timeline Notes"
    ) }
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "Writer's Studio Portal",
            fontWeight = FontWeight.Black,
            fontSize = 24.sp,
            color = Color(0xFF111827)
        )
        Text(
            "Draft stories and track publishing income statistics",
            fontSize = 12.sp,
            color = Color(0xFF6B7280)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Core interactive metrics block card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Selected: 'All Published Stories'", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Gray)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE8F5E9))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Active Tier: GOLD", color = Color(0xFF2E7D32), fontWeight = FontWeight.Black, fontSize = 10.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Metric grids: [Views, Collections, Income]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CreateMetricItem(
                        modifier = Modifier.weight(1f),
                        title = "Views",
                        metric = "1.24M",
                        lineColor = Color(0xFF1E52E6)
                    )

                    CreateMetricItem(
                        modifier = Modifier.weight(1f),
                        title = "Collections",
                        metric = "48.2K",
                        lineColor = Color(0xFF10B981)
                    )

                    CreateMetricItem(
                        modifier = Modifier.weight(1f),
                        title = "Net Income",
                        metric = "$412.50",
                        lineColor = Color(0xFFF2A100)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Animated Quick Draft Form Panel
        AnimatedVisibility(
            visible = isWritingDraft,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, Color(0xFF1E52E6).copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Compose Local Draft",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = Color(0xFF1E52E6)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = draftTitle,
                        onValueChange = { draftTitle = it },
                        label = { Text("Draft/Chapter Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("e.g. Chapter 7: The Final Stand") }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = draftContent,
                        onValueChange = { draftContent = it },
                        label = { Text("Story Content / Rough Notes") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        placeholder = { Text("Write your legendary prose or system outlines here...") }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                isWritingDraft = false
                                draftTitle = ""
                                draftContent = ""
                            }
                        ) {
                            Text("Cancel", color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (draftTitle.isBlank()) {
                                    android.widget.Toast.makeText(context, "Please enter a draft title", android.widget.Toast.LENGTH_SHORT).show()
                                } else {
                                    writtenDrafts.add(0, draftTitle.trim())
                                    android.widget.Toast.makeText(context, "Draft '$draftTitle' saved locally!", android.widget.Toast.LENGTH_SHORT).show()
                                    isWritingDraft = false
                                    draftTitle = ""
                                    draftContent = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E52E6))
                        ) {
                            Text("Save Draft", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Draft Toggle trigger
        if (!isWritingDraft) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillModifier()
                        .clickable { isWritingDraft = true }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFE0E7FF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.NoteAdd, contentDescription = "New chapter", tint = Color(0xFF1E52E6))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Create New Story Draft", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Draft outlines or raw concepts", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                    Button(
                        onClick = { isWritingDraft = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E52E6))
                    ) {
                        Text("Draft", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Display list of Saved Drafts
        Text(
            "My Local Drafts (${writtenDrafts.size})",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color(0xFF4B5563),
            modifier = Modifier.padding(vertical = 8.dp)
        )

        if (writtenDrafts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No drafts written yet. Tap above to start!", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            writtenDrafts.forEach { draft ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "Draft icon",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = draft,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF111827),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                writtenDrafts.remove(draft)
                                android.widget.Toast.makeText(context, "Draft deleted", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete draft",
                                tint = Color(0xFFEF4444).copy(alpha = 0.8f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun CreateMetricItem(
    modifier: Modifier = Modifier,
    title: String,
    metric: String,
    lineColor: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(title, fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(metric, fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF111827))

            Spacer(modifier = Modifier.height(10.dp))

            // Custom vector canvas path sparkline mockup
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
            ) {
                // Subtle horizontal background grid dashed lines
                val numGridLines = 2
                for (j in 0 until numGridLines) {
                    val y = size.height * (j + 1) / (numGridLines + 1)
                    drawLine(
                        color = Color(0xFFEEEEEE),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }

                val pathPoints = listOf(
                    Offset(0f, size.height * 0.8f),
                    Offset(size.width * 0.2f, size.height * 0.55f),
                    Offset(size.width * 0.4f, size.height * 0.7f),
                    Offset(size.width * 0.6f, size.height * 0.35f),
                    Offset(size.width * 0.8f, size.height * 0.45f),
                    Offset(size.width, size.height * 0.15f)
                )

                // Fill Path under sparkline
                val fillPath = androidx.compose.ui.graphics.Path().apply {
                    moveTo(0f, size.height)
                    lineTo(pathPoints[0].x, pathPoints[0].y)
                    for (i in 1 until pathPoints.size) {
                        lineTo(pathPoints[i].x, pathPoints[i].y)
                    }
                    lineTo(size.width, size.height)
                    close()
                }

                // Smooth area gradient fill
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.4f),
                            Color.Transparent
                        )
                    )
                )

                // The sparkline itself
                for (i in 0 until pathPoints.size - 1) {
                    drawLine(
                        color = lineColor,
                        start = pathPoints[i],
                        end = pathPoints[i + 1],
                        strokeWidth = 2.dp.toPx()
                    )
                }

                // Glowing tracker dot at final data node
                drawCircle(
                    color = Color.White,
                    radius = 4.dp.toPx(),
                    center = pathPoints.last()
                )
                drawCircle(
                    color = lineColor,
                    radius = 2.5.dp.toPx(),
                    center = pathPoints.last()
                )
            }
        }
    }
}

/* ==========================================================================
   Profile Screen Tab (User credentials, VIP status, Vouchers, Gamified Grid)
   ========================================================================== */
@Composable
fun ProfileTabScreen() {
    var coins by remember { mutableStateOf(WebnovelRepository.userWallet.coins) }
    var vouchers by remember { mutableStateOf(WebnovelRepository.userWallet.vouchers) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Bio Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E52E6)),
                contentAlignment = Alignment.Center
            ) {
                Text("LN", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("LoverOfNovels", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color(0xFF111827))
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFB300), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("VIP 4", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }
                }
                Text("Member ID: #4512904", fontSize = 11.sp, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Wallet Balances box ("Vouchers: 1 | Coins: dynamic")
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Wallet Balance", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Paid, contentDescription = "Coins", tint = Color(0xFFFFB300))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Coins: $coins", fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }

                    Text("|", color = Color(0xFFEEEEEE))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ReceiptLong, contentDescription = "Vouchers", tint = Color(0xFF2196F3))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Vouchers: $vouchers", fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }

                    Button(
                        onClick = {
                            // Add extra custom coins dynamically for test fun if desired
                            WebnovelRepository.userWallet.coins += 10
                            coins = WebnovelRepository.userWallet.coins
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300))
                    ) {
                        Text("Recharge (+10)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Gamified 7-Day Check-In Block
        GamifiedCheckInGrid(
            onClaimSuccess = {
                coins = WebnovelRepository.userWallet.coins
                vouchers = WebnovelRepository.userWallet.vouchers
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Horizontal items for daily missions
        Text(
            "Account Options & Settings",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color(0xFF4B5563),
            modifier = Modifier.padding(vertical = 8.dp)
        )

        ProfileMenuOption(icon = Icons.Default.AutoAwesome, label = "Weekly Mission Quests", badge = "2 Left")
        ProfileMenuOption(icon = Icons.Default.Security, label = "Account Guard Protection", badge = "Secured")
        ProfileMenuOption(icon = Icons.Default.HelpOutline, label = "Help Center & Forums", badge = null)
    }
}

@Composable
fun ProfileMenuOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    badge: String?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillModifier()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = label, tint = Color(0xFF1E52E6))
                Spacer(modifier = Modifier.width(12.dp))
                Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
            }
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE0E7FF))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(badge, color = Color(0xFF1E52E6), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next arrow", tint = Color.LightGray)
            }
        }
    }
}
