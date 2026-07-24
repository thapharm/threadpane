package com.threadpane.app.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import com.threadpane.app.data.mockComments
import com.threadpane.app.model.Comment
import com.threadpane.app.model.FeedDestination
import com.threadpane.app.model.Post
import com.threadpane.app.ui.theme.ThreadOrange

private val CardShape = RoundedCornerShape(16.dp)

private data class WindowPosture(
    val isTabletop: Boolean = false,
    val isBook: Boolean = false,
)

@Composable
fun ThreadPaneApp(
    activity: Activity,
    viewModel: ThreadPaneViewModel = viewModel(),
) {
    val posture by produceState(
        initialValue = WindowPosture(),
        key1 = activity,
    ) {
        WindowInfoTracker.getOrCreate(activity)
            .windowLayoutInfo(activity)
            .collect { layoutInfo ->
                val fold = layoutInfo.displayFeatures
                    .filterIsInstance<FoldingFeature>()
                    .firstOrNull()
                value = WindowPosture(
                    isTabletop = fold?.state == FoldingFeature.State.HALF_OPENED &&
                        fold.orientation == FoldingFeature.Orientation.HORIZONTAL,
                    isBook = fold?.state == FoldingFeature.State.HALF_OPENED &&
                        fold.orientation == FoldingFeature.Orientation.VERTICAL,
                )
            }
    }

    ThreadPaneRoot(viewModel = viewModel, posture = posture)
}

@Composable
private fun ThreadPaneRoot(
    viewModel: ThreadPaneViewModel,
    posture: WindowPosture,
) {
    val feedListState = rememberLazyListState()
    val commentsListState = rememberLazyListState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            when {
                posture.isTabletop -> TabletopShell(
                    viewModel = viewModel,
                    commentsListState = commentsListState,
                )

                maxWidth >= 600.dp -> ExpandedShell(
                    viewModel = viewModel,
                    feedListState = feedListState,
                    commentsListState = commentsListState,
                    bookMode = posture.isBook,
                )

                else -> CompactShell(
                    viewModel = viewModel,
                    feedListState = feedListState,
                    commentsListState = commentsListState,
                )
            }
        }
    }
}

@Composable
private fun CompactShell(
    viewModel: ThreadPaneViewModel,
    feedListState: LazyListState,
    commentsListState: LazyListState,
) {
    if (viewModel.compactDetailOpen) {
        BackHandler(onBack = viewModel::closeCompactDetail)
        Column(Modifier.fillMaxSize()) {
            CompactDetailHeader(
                community = viewModel.selectedPost.community,
                onBack = viewModel::closeCompactDetail,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            PostDetailPane(
                post = viewModel.selectedPost,
                modifier = Modifier.fillMaxSize(),
                commentsListState = commentsListState,
                onVote = { viewModel.toggleVote(viewModel.selectedPost.id) },
                onSave = { viewModel.toggleSaved(viewModel.selectedPost.id) },
            )
        }
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CompactFeedHeader(
                destination = viewModel.destination,
                onDestinationSelected = viewModel::selectDestination,
            )
        },
        bottomBar = {
            CompactBottomBar(
                destination = viewModel.destination,
                onDestinationSelected = viewModel::selectDestination,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { contentPadding ->
        FeedList(
            posts = viewModel.visiblePosts,
            selectedPostId = viewModel.selectedPost.id,
            listState = feedListState,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            compact = true,
            onPostSelected = { viewModel.selectPost(it, openCompactDetail = true) },
            onVote = viewModel::toggleVote,
            onSave = viewModel::toggleSaved,
        )
    }
}

@Composable
private fun ExpandedShell(
    viewModel: ThreadPaneViewModel,
    feedListState: LazyListState,
    commentsListState: LazyListState,
    bookMode: Boolean,
) {
    Row(Modifier.fillMaxSize()) {
        ExpandedNavigationRail(
            destination = viewModel.destination,
            onDestinationSelected = viewModel::selectDestination,
        )
        VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))

        Column(
            modifier = Modifier
                .weight(if (bookMode) 0.48f else 0.44f)
                .fillMaxHeight(),
        ) {
            ExpandedFeedHeader(
                destination = viewModel.destination,
                bookMode = bookMode,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            FeedList(
                posts = viewModel.visiblePosts,
                selectedPostId = viewModel.selectedPost.id,
                listState = feedListState,
                modifier = Modifier.fillMaxSize(),
                compact = false,
                onPostSelected = { viewModel.selectPost(it, openCompactDetail = false) },
                onVote = viewModel::toggleVote,
                onSave = viewModel::toggleSaved,
            )
        }

        VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.75f))
        PostDetailPane(
            post = viewModel.selectedPost,
            modifier = Modifier
                .weight(if (bookMode) 0.52f else 0.56f)
                .fillMaxHeight(),
            commentsListState = commentsListState,
            onVote = { viewModel.toggleVote(viewModel.selectedPost.id) },
            onSave = { viewModel.toggleSaved(viewModel.selectedPost.id) },
        )
    }
}

@Composable
private fun TabletopShell(
    viewModel: ThreadPaneViewModel,
    commentsListState: LazyListState,
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandMark()
            Spacer(Modifier.width(10.dp))
            Text(
                text = "ThreadPane",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            AssistChip(
                onClick = {},
                label = { Text("Tabletop mode") },
                colors = AssistChipDefaults.assistChipColors(
                    labelColor = MaterialTheme.colorScheme.primary,
                ),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                ),
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        TabletopPostSummary(
            post = viewModel.selectedPost,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            onVote = { viewModel.toggleVote(viewModel.selectedPost.id) },
            onSave = { viewModel.toggleSaved(viewModel.selectedPost.id) },
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .width(72.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outline),
            )
        }
        CommentsPane(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            commentsListState = commentsListState,
        )
    }
}

@Composable
private fun CompactFeedHeader(
    destination: FeedDestination,
    onDestinationSelected: (FeedDestination) -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 6.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrandMark()
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "ThreadPane",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More options")
                }
            }
            DestinationTabs(
                destination = destination,
                onDestinationSelected = onDestinationSelected,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        }
    }
}

@Composable
private fun ExpandedFeedHeader(
    destination: FeedDestination,
    bookMode: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = destination.label,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = if (bookMode) "Book posture" else "Your communities",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = {}) {
            Icon(Icons.Default.Search, contentDescription = "Search")
        }
        IconButton(onClick = {}) {
            Icon(Icons.Default.Sort, contentDescription = "Sort posts")
        }
    }
}

@Composable
private fun CompactDetailHeader(
    community: String,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back to feed")
        }
        Text(
            text = community,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = {}) {
            Icon(Icons.Default.Share, contentDescription = "Share")
        }
        IconButton(onClick = {}) {
            Icon(Icons.Default.MoreVert, contentDescription = "More options")
        }
    }
}

@Composable
private fun DestinationTabs(
    destination: FeedDestination,
    onDestinationSelected: (FeedDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FeedDestination.entries.forEach { item ->
            val selected = item == destination
            TextButton(
                onClick = { onDestinationSelected(item) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.textButtonColors(
                    containerColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Transparent
                    },
                    contentColor = if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                ),
            ) {
                Text(item.label, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CompactBottomBar(
    destination: FeedDestination,
    onDestinationSelected: (FeedDestination) -> Unit,
) {
    BottomAppBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentPadding = PaddingValues(horizontal = 8.dp),
    ) {
        FeedDestination.entries.forEach { item ->
            val icon = when (item) {
                FeedDestination.Home -> Icons.Default.Home
                FeedDestination.Popular -> Icons.Default.LocalFireDepartment
                FeedDestination.Saved -> Icons.Default.BookmarkBorder
            }
            androidx.compose.material3.NavigationBarItem(
                selected = destination == item,
                onClick = { onDestinationSelected(item) },
                icon = { Icon(icon, contentDescription = item.label) },
                label = { Text(item.label) },
            )
        }
    }
}

@Composable
private fun ExpandedNavigationRail(
    destination: FeedDestination,
    onDestinationSelected: (FeedDestination) -> Unit,
) {
    NavigationRail(
        modifier = Modifier
            .widthIn(min = 80.dp)
            .fillMaxHeight(),
        containerColor = MaterialTheme.colorScheme.surface,
        header = {
            Column(
                modifier = Modifier.padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BrandMark()
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "ThreadPane",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            }
        },
    ) {
        Spacer(Modifier.weight(0.35f))
        FeedDestination.entries.forEach { item ->
            val icon = when (item) {
                FeedDestination.Home -> Icons.Default.Home
                FeedDestination.Popular -> Icons.Default.LocalFireDepartment
                FeedDestination.Saved -> Icons.Default.BookmarkBorder
            }
            NavigationRailItem(
                selected = destination == item,
                onClick = { onDestinationSelected(item) },
                icon = { Icon(icon, contentDescription = item.label) },
                label = { Text(item.label) },
                colors = NavigationRailItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            )
        }
        Spacer(Modifier.weight(1f))
        NavigationRailItem(
            selected = false,
            onClick = {},
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") },
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun BrandMark() {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.linearGradient(
                    listOf(ThreadOrange, MaterialTheme.colorScheme.primaryContainer),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "T",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun FeedList(
    posts: List<Post>,
    selectedPostId: String,
    listState: LazyListState,
    compact: Boolean,
    onPostSelected: (String) -> Unit,
    onVote: (String) -> Unit,
    onSave: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (posts.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.BookmarkBorder,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Text("No saved posts yet", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Tap the bookmark on a post to keep it here.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(
            start = if (compact) 10.dp else 12.dp,
            end = if (compact) 10.dp else 12.dp,
            top = 12.dp,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(items = posts, key = Post::id) { post ->
            PostCard(
                post = post,
                selected = !compact && selectedPostId == post.id,
                compact = compact,
                onClick = { onPostSelected(post.id) },
                onVote = { onVote(post.id) },
                onSave = { onSave(post.id) },
            )
        }
    }
}

@Composable
private fun PostCard(
    post: Post,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    onVote: () -> Unit,
    onSave: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (selected) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = CardShape,
                    )
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick),
        shape = CardShape,
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f)
            },
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
            CommunityLine(
                community = post.community,
                age = post.age,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = post.title,
                style = if (compact) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
            if (post.mediaLabel != null) {
                Spacer(Modifier.height(10.dp))
                MediaPreview(
                    label = post.mediaLabel,
                    colors = post.mediaColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .aspectRatio(if (compact) 1.9f else 2.05f),
                )
            } else {
                Spacer(Modifier.height(7.dp))
                Text(
                    text = post.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
            PostActionStrip(
                post = post,
                onVote = onVote,
                onSave = onSave,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CommunityLine(
    community: String,
    age: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = community.removePrefix("r/").take(1).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Spacer(Modifier.width(7.dp))
        Text(
            text = community,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = age,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        Icon(
            Icons.Default.MoreVert,
            contentDescription = "Post options",
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MediaPreview(
    label: String,
    colors: List<Color>,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(colors)),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(110.dp)
                .height(68.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.48f))
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.2f),
                    RoundedCornerShape(10.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            )
        }
        Text(
            text = "ThreadPane preview",
            color = Color.White.copy(alpha = 0.72f),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
        )
    }
}

@Composable
private fun PostActionStrip(
    post: Post,
    onVote: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(start = 5.dp, end = 5.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ActionButton(
            icon = Icons.Default.ArrowUpward,
            label = post.score.toString(),
            selected = post.isVoted,
            contentDescription = "Upvote",
            onClick = onVote,
        )
        ActionButton(
            icon = Icons.Default.ChatBubbleOutline,
            label = post.commentCount.toString(),
            contentDescription = "Comments",
            onClick = {},
        )
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onSave) {
            Icon(
                imageVector = if (post.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = if (post.isSaved) "Remove saved post" else "Save post",
                tint = if (post.isSaved) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    selected: Boolean = false,
) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
        colors = ButtonDefaults.textButtonColors(
            contentColor = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        ),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(19.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun PostDetailPane(
    post: Post,
    modifier: Modifier,
    commentsListState: LazyListState,
    onVote: () -> Unit,
    onSave: () -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        state = commentsListState,
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item(key = "post-${post.id}") {
            Column(modifier = Modifier.padding(20.dp)) {
                CommunityLine(community = post.community, age = post.age)
                Spacer(Modifier.height(14.dp))
                Text(post.title, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = post.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (post.mediaLabel != null) {
                    Spacer(Modifier.height(16.dp))
                    MediaPreview(
                        label = post.mediaLabel,
                        colors = post.mediaColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2.15f),
                    )
                }
                Spacer(Modifier.height(4.dp))
                PostActionStrip(
                    post = post,
                    onVote = onVote,
                    onSave = onSave,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        }
        item(key = "comments-header") {
            CommentsHeader(commentCount = post.commentCount)
        }
        items(items = mockComments, key = Comment::id) { comment ->
            CommentRow(comment)
            HorizontalDivider(
                modifier = Modifier.padding(start = (18 + comment.depth * 22).dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
            )
        }
        item(key = "comment-box") {
            CommentComposer()
        }
    }
}

@Composable
private fun CommentsHeader(commentCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Comments",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "$commentCount · Best",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(5.dp))
        Icon(
            Icons.Default.Sort,
            contentDescription = "Sort comments",
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CommentsPane(
    modifier: Modifier,
    commentsListState: LazyListState,
) {
    LazyColumn(
        modifier = modifier.background(MaterialTheme.colorScheme.surface),
        state = commentsListState,
        contentPadding = PaddingValues(bottom = 20.dp),
    ) {
        item { CommentsHeader(commentCount = 128) }
        items(items = mockComments, key = Comment::id) { comment ->
            CommentRow(comment)
            HorizontalDivider(
                modifier = Modifier.padding(start = (18 + comment.depth * 22).dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
            )
        }
        item { CommentComposer() }
    }
}

@Composable
private fun CommentRow(comment: Comment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = (18 + comment.depth * 22).dp,
                end = 16.dp,
                top = 13.dp,
                bottom = 12.dp,
            ),
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(68.dp)
                .clip(CircleShape)
                .background(comment.accent.copy(alpha = 0.75f)),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(comment.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = comment.author.removePrefix("u/").take(1).uppercase(),
                        color = Color(0xFF111111),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                    )
                }
                Spacer(Modifier.width(7.dp))
                Text(
                    text = comment.author,
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = comment.age,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(7.dp))
            Text(comment.body, style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
            ) {
                Text(
                    text = "Reply",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(12.dp))
                Icon(
                    Icons.Default.ArrowUpward,
                    contentDescription = "Upvote comment",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = comment.score.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun CommentComposer() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 16.dp),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        onClick = {},
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Add a comment…",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Icon(
                Icons.Default.ChatBubbleOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TabletopPostSummary(
    post: Post,
    modifier: Modifier,
    onVote: () -> Unit,
    onSave: () -> Unit,
) {
    Row(
        modifier = modifier.padding(18.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Column(modifier = Modifier.weight(0.48f)) {
            CommunityLine(community = post.community, age = post.age)
            Spacer(Modifier.height(10.dp))
            Text(post.title, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                text = post.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            PostActionStrip(post = post, onVote = onVote, onSave = onSave)
        }
        if (post.mediaLabel != null) {
            MediaPreview(
                label = post.mediaLabel,
                colors = post.mediaColors,
                modifier = Modifier
                    .weight(0.52f)
                    .fillMaxHeight(),
            )
        }
    }
}

@Preview(
    name = "Unfolded",
    widthDp = 920,
    heightDp = 700,
    showBackground = true,
)
@Composable
private fun UnfoldedPreview() {
    com.threadpane.app.ui.theme.ThreadPaneTheme(darkTheme = true) {
        ThreadPaneRoot(
            viewModel = ThreadPaneViewModel(),
            posture = WindowPosture(),
        )
    }
}

@Preview(
    name = "Cover screen",
    widthDp = 360,
    heightDp = 780,
    showBackground = true,
)
@Composable
private fun CoverPreview() {
    com.threadpane.app.ui.theme.ThreadPaneTheme(darkTheme = true) {
        ThreadPaneRoot(
            viewModel = ThreadPaneViewModel(),
            posture = WindowPosture(),
        )
    }
}
