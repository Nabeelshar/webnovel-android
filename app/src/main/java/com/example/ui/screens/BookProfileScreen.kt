package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Book
import com.example.model.Chapter
import com.example.model.WebnovelRepository

enum class ProfileSubTab { ABOUT, CHAPTERS }

@Composable
fun BookProfileScreen(
    book: Book,
    onBack: () -> Unit,
    onReadNow: (Book, Int) -> Unit
) {
    val context = LocalContext.current
    var activeSubTab by remember { mutableStateOf(ProfileSubTab.ABOUT) }
    var inLibraryState by remember { mutableStateOf(false) }

    // Synopsis expansion state
    var isSynopsisExpanded by remember { mutableStateOf(false) }

    // Chapters list database
    val chaptersList = remember(book.id) { WebnovelRepository.chaptersMap[book.id] ?: emptyList() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 72.dp) // Leave height space for split sticky dock
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Blur Hero Panel (35% viewport relative mockup)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                book.colorStart.copy(alpha = 0.95f),
                                book.colorEnd.copy(alpha = 0.8f)
                            )
                        )
                    )
            ) {
                // Top Custom Navigation bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go Back Home",
                            tint = Color.White
                        )
                    }

                    Row {
                        IconButton(
                            onClick = {},
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.3f), CircleShape)
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = "Share book info", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {},
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.3f), CircleShape)
                        ) {
                            Icon(imageVector = Icons.Default.MoreVert, contentDescription = "More config", tint = Color.White)
                        }
                    }
                }

                // Centered visual contents (Unblurred book cover 3:4 aspect, absolute bold titles)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Unblurred Cover card ratio 3:4
                    Card(
                        modifier = Modifier
                            .width(100.dp)
                            .aspectRatio(0.75f),
                        shape = RoundedCornerShape(8.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(colors = listOf(book.colorStart, book.colorEnd)))
                        ) {
                            // Left-edge spine shadow for 3D book feel
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(7.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.3f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                    .align(Alignment.CenterStart)
                            )
                            // Dynamic highlight overlay for book texture
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.15f),
                                                Color.Black.copy(alpha = 0.15f)
                                            )
                                        )
                                    )
                            )
                            // Cover Emoji central illustration
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    book.iconEmoji,
                                    fontSize = 42.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.title,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Author: ${book.author}",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        // Genre list tag
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = book.genre,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // High Fidelity Metadata Metrics Bar (Views, Rating, Chapter count)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ProfileMetricValue(topLabel = "⭐ ${book.rating}", subLabel = "14.3k votes")
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ProfileMetricValue(topLabel = book.views, subLabel = "Page Views")
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ProfileMetricValue(topLabel = "${book.chapterCount}", subLabel = "Chapters")
                }
            }

            // 2. Dual Tab Selector Engine [About] [Chapters] with custom animate transition
            Row(
                modifier = Modifier
                    .fillModifier()
                    .padding(top = 16.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .clickable { activeSubTab = ProfileSubTab.ABOUT }
                        .testTag("sub_tab_about"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "About",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (activeSubTab == ProfileSubTab.ABOUT) Color(0xFF1E52E6) else Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .height(3.dp)
                            .width(48.dp)
                            .background(if (activeSubTab == ProfileSubTab.ABOUT) Color(0xFF1E52E6) else Color.Transparent)
                    )
                }

                Column(
                    modifier = Modifier
                        .clickable { activeSubTab = ProfileSubTab.CHAPTERS }
                        .testTag("sub_tab_chapters"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Chapters (${chaptersList.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (activeSubTab == ProfileSubTab.CHAPTERS) Color(0xFF1E52E6) else Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .height(3.dp)
                            .width(72.dp)
                            .background(if (activeSubTab == ProfileSubTab.CHAPTERS) Color(0xFF1E52E6) else Color.Transparent)
                    )
                }
            }

            HorizontalDivider(color = Color(0xFFEEEEEE), modifier = Modifier.padding(horizontal = 16.dp))

            Spacer(modifier = Modifier.height(16.dp))

            // Body Display switching
            Crossfade(targetState = activeSubTab, label = "tab_crossfade") { subTab ->
                when (subTab) {
                    ProfileSubTab.ABOUT -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                "Synopsis",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFF111827)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = book.synopsis,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = Color(0xFF4B5563),
                                    maxLines = if (isSynopsisExpanded) 100 else 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!isSynopsisExpanded) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .height(24.dp)
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        Color(0xFFF8FAFC)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isSynopsisExpanded) "Show Less" else "Show More",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E52E6),
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .clickable { isSynopsisExpanded = !isSynopsisExpanded }
                                    .padding(vertical = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // High-fidelity User Review Cards Row
                            Text(
                                "Latest User Reviews (5⭐)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFF111827)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ReviewCardItem(user = "GamerGod", comment = "The absolute supreme cultivation of system logic! Fast paced and fun.", initials = "G", avatarColor = Color(0xFFEF4444))
                                ReviewCardItem(user = "DaisyC", comment = "Can't get enough of Gu Beichen's cold demeanor. Highly addictive romance, give me more fast passes!", initials = "D", avatarColor = Color(0xFFEC4899))
                                ReviewCardItem(user = "SovereignX", comment = "Procedural world details are immaculate. A high recommendation for fans of Solo leveling.", initials = "S", avatarColor = Color(0xFF8B5CF6))
                            }
                        }
                    }

                    ProfileSubTab.CHAPTERS -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Chapter Index List",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF111827)
                                )
                                Text(
                                    "Sort Ascending ↑",
                                    fontSize = 11.sp,
                                    color = Color(0xFF1E52E6),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            chaptersList.forEach { chapter ->
                                ChapterRowItem(
                                    chapter = chapter,
                                    onClick = {
                                        onReadNow(book, chapter.number)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Absolute Pinned Double-Action Sticky Dock
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding(),
            color = Color.White,
            tonalElevation = 16.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left 25% Library Outlined btn
                OutlinedButton(
                    onClick = {
                        inLibraryState = !inLibraryState
                        val msg = if (inLibraryState) "Saved to Library Catalog!" else "Removed from Library"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("add_to_library_button"),
                    border = BorderStroke(1.5.dp, if (inLibraryState) Color(0xFF10B981) else Color(0xFF1E52E6)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (inLibraryState) Color(0xFFE8F5E9) else Color.Transparent
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (inLibraryState) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = "Add library list icon",
                            tint = if (inLibraryState) Color(0xFF2E7D32) else Color(0xFF1E52E6)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (inLibraryState) "Added" else "Library",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (inLibraryState) Color(0xFF2E7D32) else Color(0xFF1E52E6)
                        )
                    }
                }

                // Right 75% Solid Action READ NOW btn
                Button(
                    onClick = {
                        onReadNow(book, 1) // Start from chapter 1
                    },
                    modifier = Modifier
                        .weight(3f)
                        .height(48.dp)
                        .testTag("read_now_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E52E6)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Read Now (Ch 1)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileMetricValue(topLabel: String, subLabel: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = topLabel,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF111827)
        )
        Text(
            text = subLabel,
            fontSize = 10.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun ReviewCardItem(
    user: String,
    comment: String,
    initials: String,
    avatarColor: Color
) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
        border = BorderStroke(1.dp, Color(0xFFEEEEEE)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(avatarColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initials, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(user, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF111827))
                    Row {
                        repeat(5) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = "Star rating feedback", tint = Color(0xFFF2A100), modifier = Modifier.size(10.dp))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = comment,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = Color(0xFF4B5563),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ChapterRowItem(
    chapter: Chapter,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
        border = BorderStroke(1.dp, Color(0xFFEEEEEE)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chapter ${chapter.number}: ${chapter.title}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF111827)
                )
                Text(
                    text = "Released ${chapter.createDate} • Free to Read",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            if (chapter.isLocked) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Chapter locked premium padlock",
                    tint = Color(0xFFF2A100),
                    modifier = Modifier
                        .size(16.dp)
                        .testTag("padlock_icon")
                )
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Read chapter",
                    tint = Color.LightGray,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
