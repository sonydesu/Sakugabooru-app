package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.ui.SakugaViewModel
import com.example.ui.components.VideoPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    postId: Int,
    viewModel: SakugaViewModel,
    onNavigateBack: () -> Unit
) {
    val posts by viewModel.posts.collectAsState()
    val savedPosts by viewModel.savedPosts.collectAsState()
    
    val post = remember(postId, posts, savedPosts) {
        posts.find { it.id == postId } ?: savedPosts.find { it.id == postId }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Post ${post?.id ?: ""}", color = MaterialTheme.colorScheme.onBackground) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
                actions = {
                    if (post != null) {
                        val isSavedFlow = viewModel.isPostSaved(post.id).collectAsState(initial = false)
                        val isSaved by isSavedFlow
                        
                        IconButton(onClick = { viewModel.downloadMedia(post) }) {
                            Icon(Icons.Default.Download, contentDescription = "Download to Device", tint = MaterialTheme.colorScheme.onBackground)
                        }
                        IconButton(onClick = { viewModel.toggleSave(post, isSaved) }) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (isSaved) "Remove from saved" else "Save for offline",
                                tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            if (post == null) {
                Text("Post not found.", color = MaterialTheme.colorScheme.onBackground)
            } else {
                val isVideo = post.fileExt == "mp4" || post.fileExt == "webm"
                if (isVideo) {
                    VideoPlayer(
                        videoUrl = post.fileUrl,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = post.fileUrl,
                        contentDescription = "Full Image",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
