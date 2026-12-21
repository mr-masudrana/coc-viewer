package com.example.cocviewer

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val bitmapCache = LruCache<String, ImageBitmap>(120)

/** assets থেকে ছবি লোড করে দেখায়। path null হলে কিছুই দেখায় না। */
@Composable
fun GameImage(
    path: String?,
    modifier: Modifier = Modifier.size(40.dp),
    description: String? = null
) {
    val ctx = LocalContext.current
    val bmp by produceState<ImageBitmap?>(initialValue = path?.let { bitmapCache.get(it) }, path) {
        if (path == null) { value = null; return@produceState }
        bitmapCache.get(path)?.let { value = it; return@produceState }
        val loaded = withContext(Dispatchers.IO) {
            runCatching { ctx.assets.open(path).use { BitmapFactory.decodeStream(it) } }
                .getOrNull()?.asImageBitmap()
        }
        if (loaded != null) bitmapCache.put(path, loaded)
        value = loaded
    }
    bmp?.let {
        Image(bitmap = it, contentDescription = description, modifier = modifier, contentScale = ContentScale.Fit)
    }
}
