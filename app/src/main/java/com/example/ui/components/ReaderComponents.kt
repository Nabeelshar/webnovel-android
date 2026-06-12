package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Book
import com.example.model.Chapter
import com.example.model.ParagraphComment
import com.example.model.WebnovelRepository
import kotlinx.coroutines.launch

enum class ReaderTheme(val label: String, val bg: Color, val text: Color, val secondaryText: Color, val cardBg: Color) {
    DAY("Day", Color(0xFFF7F7F7), Color(0xFF1A1A1A), Color(0xFF757575), Color(0xFFEEEEEE)),
    SEPIA("Sepia", Color(0xFFF4EDD1), Color(0xFF5F4B32), Color(0xFF8C7355), Color(0xFFEADBBE)),
    MINT("Mint", Color(0xFFE1EDD7), Color(0xFF2D3E23), Color(0xFF5D7453), Color(0xFFD3E2C9)),
    NIGHT("Night", Color(0xFF121212), Color(0xFF8A8A8A), Color(0xFF5A5A5A), Color(0xFF1F1F1F))
}

enum class ReaderFont(val label: String, val family: FontFamily) {
    SYSTEM("System", FontFamily.Default),
    SERIF("Serif", FontFamily.Serif),
    SANS_SERIF("Sans-Serif", FontFamily.SansSerif)
}

@Composable
fun ImmersiveReaderEngine(
    book: Book,
    chapter: Chapter,
    onBack: () -> Unit,
    onChapterUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // 1. Interactive States
    var currentTheme by remember { mutableStateOf(ReaderTheme.DAY) }
    var currentFont by remember { mutableStateOf(ReaderFont.SYSTEM) }
    var fontSize by remember { mutableStateOf(18) }
    var isHUDVisible by remember { mutableStateOf(false) }
    var showFontSettings by remember { mutableStateOf(false) }

    // Comment Drawer State
    var selectedParagraphIndex by remember { mutableStateOf<Int?>(null) }
    var showCommentDrawer by remember { mutableStateOf(false) }

    // LazyColumn state for scrolling triggers
    val scrollState = rememberLazyListState()

    // Mock Paragraph Counts
    val commentsCount = remember { listOf(42, 18, 120, 31, 0, 52, 9) }

    // Wallet states
    var coinsBalance by remember { mutableStateOf(WebnovelRepository.userWallet.coins) }
    var vouchersBalance by remember { mutableStateOf(WebnovelRepository.userWallet.vouchers) }
    var isChapterUnlockedState by remember { mutableStateOf(!chapter.isLocked) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(currentTheme.bg)
    ) {
        // System Meta-Bar (Persistent high-fidelity overlay)
        SystemMetaBar(
            theme = currentTheme,
            scrollPercentage = if (chapter.paragraphs.isEmpty() || isChapterUnlockedState == false) 0f else {
                val totalItems = chapter.paragraphs.size
                val currentItem = scrollState.firstVisibleItemIndex
                val percentage = (currentItem.toFloat() / totalItems.toFloat() * 100f).coerceIn(0f, 100f)
                percentage
            },
            chapterTitle = "Ch ${chapter.number}: ${chapter.title}"
        )

        // Reading Content with Tap Area tracking
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 22.dp) // Leave spot for thin persistent Meta-Bar
                .pointerInput(isChapterUnlockedState) {
                    detectTapGestures(
                        onTap = { offset ->
                            val width = size.width
                            val height = size.height

                            // Horizontal boundaries: Left 35%, Center 30%, Right 35%
                            val isLeft = offset.x < width * 0.35f
                            val isRight = offset.x > width * 0.65f
                            val isTopOrBottom = offset.y < height * 0.15f || offset.y > height * 0.85f

                            when {
                                !isTopOrBottom && isLeft -> {
                                    // Touch backward turn
                                    coroutineScope.launch {
                                        val prevIndex = (scrollState.firstVisibleItemIndex - 1).coerceAtLeast(0)
                                        scrollState.animateScrollToItem(prevIndex)
                                        Toast.makeText(context, "Page Turn Backward", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                !isTopOrBottom && isRight -> {
                                    // Touch forward turn
                                    coroutineScope.launch {
                                        if (isChapterUnlockedState) {
                                            val nextIndex = (scrollState.firstVisibleItemIndex + 1).coerceAtMost(
                                                chapter.paragraphs.size + 1
                                            )
                                            scrollState.animateScrollToItem(nextIndex)
                                        } else {
                                            Toast.makeText(context, "Please unlock this chapter to read next pages.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                                else -> {
                                    // Center box - toggle HUD controls
                                    isHUDVisible = !isHUDVisible
                                    if (!isHUDVisible) showFontSettings = false
                                }
                            }
                        }
                    )
                }
        ) {
            LazyColumn(
                state = scrollState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp)
            ) {
                // Book Title Header
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = book.title,
                            fontFamily = currentFont.family,
                            color = currentTheme.secondaryText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Chapter ${chapter.number}: ${chapter.title}",
                            fontFamily = currentFont.family,
                            color = currentTheme.text,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Divider(
                            color = currentTheme.cardBg,
                            thickness = 1.dp,
                            modifier = Modifier
                                .width(80.dp)
                                .padding(vertical = 16.dp)
                        )
                    }
                }

                // Paragraph Blocks
                val totalParas = chapter.paragraphs.size
                val visibleParasCount = if (isChapterUnlockedState) totalParas else 1

                itemsIndexed(chapter.paragraphs.take(visibleParasCount)) { index, paragraph ->
                    val isFadedLast = !isChapterUnlockedState && index == 0
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Column {
                            // Text block with fade mask overlay if premium and locked
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = paragraph,
                                    fontSize = fontSize.sp,
                                    lineHeight = (fontSize * 1.8).sp,
                                    fontFamily = currentFont.family,
                                    fontStyle = if (chapter.isLocked && isFadedLast) FontStyle.Italic else FontStyle.Normal,
                                    color = currentTheme.text,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 40.dp) // spacing for comment bubble
                                        .alpha(if (isFadedLast) 0.5f else 1f)
                                )

                                // Clickable Comment Side indicator
                                val count = commentsCount.getOrElse(index) { 0 }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(currentTheme.cardBg)
                                        .clickable {
                                            selectedParagraphIndex = index
                                            showCommentDrawer = true
                                        }
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Chat,
                                            contentDescription = "Paragraph Comments",
                                            tint = currentTheme.secondaryText,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = count.toString(),
                                            fontSize = 10.sp,
                                            color = currentTheme.secondaryText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Continuous Scroll Paywall Trigger
                if (!isChapterUnlockedState) {
                    item {
                        ContinuousScrollPaywallBox(
                            theme = currentTheme,
                            chapterPrice = chapter.coinPrice,
                            coinsBalance = coinsBalance,
                            vouchersBalance = vouchersBalance,
                            onUnlock = {
                                if (vouchersBalance > 0) {
                                    vouchersBalance -= 1
                                    WebnovelRepository.userWallet.vouchers = vouchersBalance
                                    isChapterUnlockedState = true
                                    onChapterUnlocked()
                                    Toast.makeText(context, "Chapter unlocked with 1 Voucher!", Toast.LENGTH_LONG).show()
                                } else if (coinsBalance >= chapter.coinPrice) {
                                    coinsBalance -= chapter.coinPrice
                                    WebnovelRepository.userWallet.coins = coinsBalance
                                    isChapterUnlockedState = true
                                    onChapterUnlocked()
                                    Toast.makeText(context, "Chapter unlocked with 10 Coins!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Insufficient balance! Please Recharge Coins", Toast.LENGTH_LONG).show()
                                }
                            }
                        )
                    }
                }

                // Author's Note Section (Day / Dark Modes styled)
                if (isChapterUnlockedState && chapter.authorNote != null) {
                    item {
                        AuthorsNoteBox(
                            theme = currentTheme,
                            authorName = book.author,
                            noteText = chapter.authorNote
                        )
                    }
                }
            }
        }

        // Animated HUD controls
        AnimatedVisibility(
            visible = isHUDVisible,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
        ) {
            TopHUDBar(
                modifier = Modifier.align(Alignment.TopCenter),
                bookTitle = book.title,
                onBack = onBack
            )
        }

        AnimatedVisibility(
            visible = isHUDVisible,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            BottomHUDDrawer(
                modifier = Modifier.align(Alignment.BottomCenter),
                theme = currentTheme,
                font = currentFont,
                fontSize = fontSize,
                showFontSettings = showFontSettings,
                onToggleFontSettings = { showFontSettings = !showFontSettings },
                onThemeChange = { currentTheme = it },
                onFontChange = { currentFont = it },
                onChangeFontSize = { delta -> fontSize = (fontSize + delta).coerceIn(12, 32) },
                onContentsClick = {
                    Toast.makeText(context, "Loading contents catalogue...", Toast.LENGTH_SHORT).show()
                },
                onAudioClick = {
                    Toast.makeText(context, "Audio Mode - Speech Synthesizer Active", Toast.LENGTH_SHORT).show()
                },
                onCommentsClick = {
                    selectedParagraphIndex = 0
                    showCommentDrawer = true
                }
            )
        }

        // Sliding Right-To-Left Paragraph Comment Drawer Cover
        AnimatedVisibility(
            visible = showCommentDrawer,
            enter = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(300)) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(300)) + fadeOut(),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            val paragraphIndex = selectedParagraphIndex ?: 0
            val quoteText = chapter.paragraphs.getOrNull(paragraphIndex) ?: "Welcome, Reader!"
            ParagraphCommentDrawer(
                theme = currentTheme,
                paragraphIndex = paragraphIndex,
                quoteText = quoteText,
                onClose = { showCommentDrawer = false }
            )
        }
    }
}

@Composable
fun SystemMetaBar(
    theme: ReaderTheme,
    scrollPercentage: Float,
    chapterTitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp)
            .background(theme.bg)
            .padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Device Time & Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "08:26",
                    fontSize = 11.sp,
                    color = theme.secondaryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "|",
                    fontSize = 11.sp,
                    color = theme.cardBg
                )
                Text(
                    text = chapterTitle,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = theme.secondaryText,
                    modifier = Modifier.widthIn(max = 140.dp)
                )
            }

            // Right Indicators
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${String.format("%.1f", scrollPercentage)}%",
                    fontSize = 11.sp,
                    color = theme.secondaryText,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.BatteryChargingFull,
                    contentDescription = "Battery",
                    tint = theme.secondaryText,
                    modifier = Modifier.size(14.dp)
                )
                Icon(
                    imageVector = Icons.Default.Wifi,
                    contentDescription = "Strength Map",
                    tint = theme.secondaryText,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun TopHUDBar(
    modifier: Modifier = Modifier,
    bookTitle: String,
    onBack: () -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = Color(0xCC000000), // Glassy black look
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Go Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = bookTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More Options",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun BottomHUDDrawer(
    modifier: Modifier = Modifier,
    theme: ReaderTheme,
    font: ReaderFont,
    fontSize: Int,
    showFontSettings: Boolean,
    onToggleFontSettings: () -> Unit,
    onThemeChange: (ReaderTheme) -> Unit,
    onFontChange: (ReaderFont) -> Unit,
    onChangeFontSize: (Int) -> Unit,
    onContentsClick: () -> Unit,
    onAudioClick: () -> Unit,
    onCommentsClick: () -> Unit
) {
    val context = LocalContext.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = Color(0xEC121212), // Premium Dark
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        tonalElevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            // Expansion Tray: Font Adjustment panel "Aa"
            AnimatedVisibility(
                visible = showFontSettings,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Row 1: Font Sizes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Font Size", color = Color.White, fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = { onChangeFontSize(-1) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(36.dp),
                                shape = CircleShape
                            ) {
                                Text("-", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "$fontSize",
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp),
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = { onChangeFontSize(1) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(36.dp),
                                shape = CircleShape
                            ) {
                                Text("+", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Row 2: Themes Palette selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Themes", color = Color.White, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReaderTheme.entries.forEach { selectedTheme ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(selectedTheme.bg)
                                        .border(
                                            width = if (theme == selectedTheme) 2.dp else 1.dp,
                                            color = if (theme == selectedTheme) Color(0xFF2196F3) else Color(0x66FFFFFF),
                                            shape = CircleShape
                                        )
                                        .clickable { onThemeChange(selectedTheme) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = selectedTheme.label.take(1),
                                        color = selectedTheme.text,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Row 3: Font Families Selection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Font Family", color = Color.White, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReaderFont.entries.forEach { rf ->
                                FilterChip(
                                    selected = font == rf,
                                    onClick = { onFontChange(rf) },
                                    label = { Text(rf.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        labelColor = Color.LightGray,
                                        selectedLabelColor = Color.White,
                                        selectedContainerColor = Color(0xFF1E52E6)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Divider(color = Color(0xFF222222))

            // Tab Rows (Contents, Progress, Audio, Aa, Comments)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                HUDIconButton(icon = Icons.Default.FormatListBulleted, label = "Contents", onClick = onContentsClick)
                HUDIconButton(
                    icon = Icons.Default.ZoomIn,
                    label = "A+ Text",
                    onClick = {
                        onChangeFontSize(1)
                        Toast.makeText(context, "Font Enlarged", Toast.LENGTH_SHORT).show()
                    }
                )
                HUDIconButton(icon = Icons.Default.Headset, label = "Audio Mode", onClick = onAudioClick)
                HUDIconButton(
                    icon = Icons.Default.TextFormat,
                    label = "Display Settings",
                    isActive = showFontSettings,
                    onClick = onToggleFontSettings
                )
                HUDIconButton(icon = Icons.AutoMirrored.Filled.Chat, label = "Comments", onClick = onCommentsClick)
            }
        }
    }
}

@Composable
fun HUDIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) Color(0xFF2196F3) else Color.White,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isActive) Color(0xFF2196F3) else Color.LightGray,
            fontSize = 11.sp
        )
    }
}

/* ==========================================================================
   Component B: Sliding Paragraph Comments Drawer
   ========================================================================== */
@Composable
fun ParagraphCommentDrawer(
    theme: ReaderTheme,
    paragraphIndex: Int,
    quoteText: String,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var isHotSelected by remember { mutableStateOf(true) }

    // State list initialized with mock comments
    val commentsList = remember(paragraphIndex) {
        mutableStateListOf<ParagraphComment>().apply {
            addAll(WebnovelRepository.mockComments[paragraphIndex] ?: emptyList())
        }
    }

    var textInput by remember { mutableStateOf("") }

    // Width of screen: slides out covering exactly 85% width
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.85f)
            .background(theme.bg)
            .border(width = 1.dp, color = theme.cardBg, shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
            .clickable(enabled = false) {} // block click throughs
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 60.dp) // allow spot for pinned comment drafting field
        ) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close comments",
                        tint = theme.text
                    )
                }
                Text(
                    text = "Paragraph Comments",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = theme.text
                )
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filters List",
                        tint = theme.secondaryText
                    )
                }
            }

            // High-fidelity Dual-Tab Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.clickable { isHotSelected = true },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Hot",
                        fontWeight = if (isHotSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isHotSelected) Color(0xFF1E52E6) else theme.secondaryText,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .height(2.dp)
                            .width(32.dp)
                            .background(if (isHotSelected) Color(0xFF1E52E6) else Color.Transparent)
                    )
                }

                Column(
                    modifier = Modifier.clickable { isHotSelected = false },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Latest",
                        fontWeight = if (!isHotSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (!isHotSelected) Color(0xFF1E52E6) else theme.secondaryText,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .height(2.dp)
                            .width(32.dp)
                            .background(if (!isHotSelected) Color(0xFF1E52E6) else Color.Transparent)
                    )
                }
            }

            Divider(color = theme.cardBg, modifier = Modifier.padding(top = 8.dp))

            // Selected Paragraph Quote block callout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.cardBg)
                    .border(
                        BorderStroke(1.dp, theme.bg),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(12.dp)
            ) {
                Row {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .background(Color(0xFF1E52E6))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "\"$quoteText\"",
                        fontStyle = FontStyle.Italic,
                        fontSize = 13.sp,
                        color = theme.text,
                        lineHeight = 18.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Divider(color = theme.cardBg)

            // list of Comments
            val filteredList = if (isHotSelected) commentsList.sortedByDescending { it.likes } else commentsList
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = "No Comments",
                            tint = theme.secondaryText,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No comments yet. Write the first note!",
                            color = theme.secondaryText,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    itemsIndexed(filteredList) { index, comment ->
                        CommentItem(theme = theme, comment = comment, onLike = {
                            val targetIndex = commentsList.indexOfFirst { it.id == comment.id }
                            if (targetIndex != -1) {
                                val item = commentsList[targetIndex]
                                commentsList[targetIndex] = item.copy(likes = item.likes + 1)
                            }
                        })
                    }
                }
            }
        }

        // drafting Box pinned to bottom
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = theme.bg,
            tonalElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Add comment...", fontSize = 13.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input_field"),
                    shape = RoundedCornerShape(24.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = theme.cardBg,
                        unfocusedContainerColor = theme.cardBg,
                        disabledContainerColor = theme.cardBg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            commentsList.add(
                                ParagraphComment(
                                    id = "new_comment_${commentsList.size}",
                                    userName = "LoverOfNovels",
                                    avatarInitial = "L",
                                    avatarColor = Color(0xFF10B981),
                                    timestamp = "Just Now",
                                    text = textInput,
                                    likes = 0,
                                    isHot = false
                                )
                            )
                            textInput = ""
                            Toast.makeText(context, "Comment published!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .background(Color(0xFF1E52E6), CircleShape)
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send Comment",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CommentItem(
    theme: ReaderTheme,
    comment: ParagraphComment,
    onLike: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // User Meta Avatar block
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(comment.avatarColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = comment.avatarInitial,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = comment.userName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = theme.text
                        )
                        if (comment.isHot) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE11D48), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "HOT",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    Text(
                        text = comment.timestamp,
                        fontSize = 11.sp,
                        color = theme.secondaryText
                    )
                }
            }

            // Upvote section
            Row(
                modifier = Modifier
                    .clickable { onLike() }
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ThumbUp,
                    contentDescription = "Like",
                    tint = theme.secondaryText,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = comment.likes.toString(),
                    fontSize = 11.sp,
                    color = theme.secondaryText,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Comment body Text
        Text(
            text = comment.text,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = theme.text,
            modifier = Modifier.padding(start = 44.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Quick Reply marker
        Row(
            modifier = Modifier.padding(start = 44.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Reply",
                fontSize = 12.sp,
                color = Color(0xFF1E52E6),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable {}
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                "Report",
                fontSize = 11.sp,
                color = theme.secondaryText,
                modifier = Modifier.clickable {}
            )
        }

        Divider(color = theme.cardBg, modifier = Modifier.padding(top = 12.dp))
    }
}

/* ==========================================================================
   Component C: Continuous-Scroll Multi-Currency Integrated Paywall Box
   ========================================================================== */
@Composable
fun ContinuousScrollPaywallBox(
    theme: ReaderTheme,
    chapterPrice: Int,
    coinsBalance: Int,
    vouchersBalance: Int,
    onUnlock: () -> Unit
) {
    var autoUnlockNext by remember { mutableStateOf(false) }

    // Multi-currency calculation
    val canPayWithVoucher = vouchersBalance >= 1
    val voucherDeductValue = if (canPayWithVoucher) 10 else 0
    val outstandingCoinsDue = if (canPayWithVoucher) 0 else chapterPrice

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
    ) {
        // Gradient Fade Text Block (smooth fade overlay transition)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            theme.bg.copy(alpha = 0.0f),
                            theme.bg.copy(alpha = 0.7f),
                            theme.bg
                        )
                    )
                )
        )

        // Lock Card Content Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = theme.cardBg),
            border = BorderStroke(1.dp, theme.secondaryText.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Padlock Icon with gold halo background
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color(0xFFFFB300).copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Chapter Locked",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Chapter Locked",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = theme.text
                )

                Text(
                    text = "Support the author by unlocking the continuation of this epic struggle.",
                    fontSize = 12.sp,
                    color = theme.secondaryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Currency Headers Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Coin balance Pill
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Color(0xFFFFB300), RoundedCornerShape(24.dp))
                            .background(Color(0xFFFFB300).copy(alpha = 0.08f))
                            .padding(vertical = 8.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Paid,
                            contentDescription = "Coins",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Coins: $coinsBalance",
                            color = theme.text,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Voucher badge Pill
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Color(0xFF2196F3), RoundedCornerShape(24.dp))
                            .background(Color(0xFF2196F3).copy(alpha = 0.08f))
                            .padding(vertical = 8.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = "Vouchers",
                            tint = Color(0xFF2196F3),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Vouchers: $vouchersBalance",
                            color = theme.text,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Calculation Breakdown Box style
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.bg)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Chapter Premium Price:", fontSize = 12.sp, color = theme.secondaryText)
                        Text("$chapterPrice Coins", fontSize = 12.sp, color = theme.text, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Voucher Auto-Deduct:", fontSize = 12.sp, color = theme.secondaryText)
                        Text(
                            if (canPayWithVoucher) "-1 Voucher (-10 Coins val)" else "0 Vouchers",
                            fontSize = 12.sp,
                            color = if (canPayWithVoucher) Color(0xFF4CAF50) else theme.secondaryText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Divider(color = theme.cardBg, modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Outstanding Due:", fontSize = 13.sp, color = theme.text, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$outstandingCoinsDue Coins",
                            fontSize = 15.sp,
                            color = Color(0xFFFFB300),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Auto Unlock switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { autoUnlockNext = !autoUnlockNext }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = autoUnlockNext,
                        onCheckedChange = { autoUnlockNext = it },
                        colors = CheckboxDefaults.colors(checkedColor = Color(0xFF1E52E6))
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Auto-unlock next chapters with Coins/Vouchers",
                        fontSize = 12.sp,
                        color = theme.secondaryText
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Core Primary CTA
                Button(
                    onClick = onUnlock,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("unlock_chapter_button"),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canPayWithVoucher) Color(0xFF1E52E6) else Color(0xFFFFB300)
                    )
                ) {
                    Text(
                        text = if (canPayWithVoucher) "Unlock Chapter with 1 Voucher" else "Unlock with $chapterPrice Coins",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Secondary CTA split buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onUnlock,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, theme.secondaryText)
                    ) {
                        Text("Use Fast Pass", fontSize = 11.sp, color = theme.text, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = onUnlock,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, theme.secondaryText)
                    ) {
                        Text("Watch Ad to Unlock", fontSize = 11.sp, color = theme.text, maxLines = 1)
                    }
                }
            }
        }
    }
}

/* ==========================================================================
   Component D: AuthorsNoteBox
   ========================================================================== */
@Composable
fun AuthorsNoteBox(
    theme: ReaderTheme,
    authorName: String,
    noteText: String
) {
    var powersCount by remember { mutableStateOf(245) }
    var giftsCount by remember { mutableStateOf(14) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = theme.cardBg),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Author Initials Avatar
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3F51B5)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = authorName.take(1),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Author's Note",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = theme.text
                    )
                    Text(
                        text = "Creator: $authorName",
                        fontSize = 11.sp,
                        color = theme.secondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = noteText,
                fontStyle = FontStyle.Italic,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = theme.text
            )

            Spacer(modifier = Modifier.height(16.dp))

            Divider(color = theme.bg, thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))

            // Action Solicitation pills side-by-side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { powersCount += 1 },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E52E6).copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(20.dp),
                    elevation = null
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AcUnit,
                            contentDescription = "Power Stone",
                            tint = Color(0xFF1E52E6),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Vote Stone ($powersCount)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E52E6)
                        )
                    }
                }

                Button(
                    onClick = { giftsCount += 1 },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300).copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(20.dp),
                    elevation = null
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Gold Trophy Gift",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Gift Author ($giftsCount)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE49B00)
                        )
                    }
                }
            }
        }
    }
}

/* ==========================================================================
   Component E: Gamified Weekly Check-In Grid
   ========================================================================== */
@Composable
fun GamifiedCheckInGrid(
    modifier: Modifier = Modifier,
    onClaimSuccess: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var checkInStreak by remember { mutableStateOf(3) } // Days 1 to 3 pre-checked

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1E293B), // Slate-800
                        Color(0xFF0F172A)  // Slate-900
                    )
                )
            )
            .border(
                width = 1.2.dp,
                color = Color(0xFF334155),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Missions",
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Celestial Check-in Quest",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
            Text(
                "Streak: $checkInStreak/7 Days",
                color = Color(0xFF38BDF8), // Light Sky Blue
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 7-column horizontal row layout fitting on compact devices
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            for (day in 1..7) {
                val isClaimed = day <= checkInStreak
                val isNextDayToClaim = day == checkInStreak + 1
                val isDay7 = day == 7

                val cellBrush = when {
                    isClaimed -> androidx.compose.ui.graphics.SolidColor(Color(0xFF059669))
                    isDay7 -> Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706)))
                    isNextDayToClaim -> androidx.compose.ui.graphics.SolidColor(Color(0xFF334155))
                    else -> androidx.compose.ui.graphics.SolidColor(Color(0xFF1E293B).copy(alpha = 0.6f))
                }

                Box(
                    modifier = Modifier
                        .weight(if (isDay7) 1.5f else 1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(cellBrush)
                        .border(
                            width = 1.1.dp,
                            color = when {
                                isClaimed -> Color(0xFF34D399)
                                isDay7 -> Color(0xFFFFD700)
                                isNextDayToClaim -> Color(0xFF38BDF8)
                                else -> Color.Transparent
                            },
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            if (day == checkInStreak + 1) {
                                checkInStreak = day
                                Toast
                                    .makeText(
                                        context,
                                        "Checked-In Day $day! +5 Coins awarded.",
                                        Toast.LENGTH_SHORT
                                    )
                                    .show()
                                WebnovelRepository.userWallet.coins += 5
                                onClaimSuccess?.invoke()
                            } else if (day > checkInStreak + 1) {
                                Toast
                                    .makeText(context, "Must claim Day ${checkInStreak + 1} first!", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "d$day",
                            fontSize = 9.sp,
                            color = if (isClaimed) Color.White else Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (isClaimed) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Day Checked",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (isDay7) Icons.Default.CardGiftcard else Icons.Default.Paid,
                                contentDescription = "Active Coins Reward",
                                tint = if (isDay7) Color(0xFFFFE082) else if (isNextDayToClaim) Color(0xFF38BDF8) else Color(0xFF64748B),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
