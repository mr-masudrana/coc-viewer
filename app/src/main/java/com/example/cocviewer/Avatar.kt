package com.example.cocviewer

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val avatarCache = LruCache<String, ImageBitmap>(128)

private fun loadAvatar(ctx: Context, path: String): ImageBitmap? {
    avatarCache.get(path)?.let { return it }
    return try {
        ctx.assets.open(path).use { BitmapFactory.decodeStream(it) }?.asImageBitmap()?.also { avatarCache.put(path, it) }
    } catch (e: Exception) {
        null
    }
}

/** Item picture in a rounded box. Keeps its size even when there is no picture, so rows stay aligned. */
@Composable
fun Avatar(name: String, modifier: Modifier = Modifier, bb: Boolean = false, level: Int = 0, size: Dp = 40.dp) {
    val ctx = LocalContext.current.applicationContext
    val path = avatarPath(name, bb, level)
    val bmp by produceState<ImageBitmap?>(initialValue = path?.let { avatarCache.get(it) }, path) {
        if (value == null && path != null) value = withContext(Dispatchers.IO) { loadAvatar(ctx, path) }
    }
    Box(
        modifier.size(size).clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        bmp?.let { Image(it, contentDescription = name, modifier = Modifier.size(size).padding(2.dp), contentScale = ContentScale.Fit) }
    }
}
