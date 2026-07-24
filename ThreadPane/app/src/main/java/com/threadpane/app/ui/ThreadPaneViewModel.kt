package com.threadpane.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.threadpane.app.data.mockPosts
import com.threadpane.app.model.FeedDestination
import com.threadpane.app.model.Post

class ThreadPaneViewModel : ViewModel() {
    var posts by mutableStateOf(mockPosts)
        private set

    var destination by mutableStateOf(FeedDestination.Home)
        private set

    var selectedPostId by mutableStateOf(mockPosts.first().id)
        private set

    var compactDetailOpen by mutableStateOf(false)
        private set

    val selectedPost: Post
        get() = posts.firstOrNull { it.id == selectedPostId } ?: posts.first()

    val visiblePosts: List<Post>
        get() = when (destination) {
            FeedDestination.Home -> posts
            FeedDestination.Popular -> posts.sortedByDescending(Post::score)
            FeedDestination.Saved -> posts.filter(Post::isSaved)
        }

    fun selectDestination(value: FeedDestination) {
        destination = value
        compactDetailOpen = false
    }

    fun selectPost(postId: String, openCompactDetail: Boolean) {
        selectedPostId = postId
        compactDetailOpen = openCompactDetail
    }

    fun closeCompactDetail() {
        compactDetailOpen = false
    }

    fun toggleVote(postId: String) {
        posts = posts.map { post ->
            if (post.id == postId) {
                post.copy(
                    isVoted = !post.isVoted,
                    score = post.score + if (post.isVoted) -1 else 1,
                )
            } else {
                post
            }
        }
    }

    fun toggleSaved(postId: String) {
        posts = posts.map { post ->
            if (post.id == postId) post.copy(isSaved = !post.isSaved) else post
        }
    }
}
