package com.cleary.app.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.cleary.app.photo.PhotoStore
import com.cleary.app.ui.theme.ClearyRadius
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A stored photo, loaded off the main thread. Shows an empty box while loading. */
@Composable
fun StoredImage(
    name: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    maxPx: Int = 1200
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, name, maxPx) {
        value = withContext(Dispatchers.IO) { PhotoStore.load(context, name, maxPx) }
    }
    val loaded = bitmap
    if (loaded != null) {
        Image(bitmap = loaded, contentDescription = null, modifier = modifier, contentScale = contentScale)
    } else {
        Box(modifier)
    }
}

/** 40 dp rounded thumbnail, the same size as IconTile / LetterTile. */
@Composable
fun PhotoTile(name: String, modifier: Modifier = Modifier) {
    StoredImage(
        name = name,
        modifier = modifier.size(40.dp).clip(RoundedCornerShape(ClearyRadius.md)),
        contentScale = ContentScale.Crop,
        maxPx = 160
    )
}

/** A photo shown inside a card or question: full width, kept in proportion, rounded. */
@Composable
fun PhotoBlock(name: String, modifier: Modifier = Modifier) {
    StoredImage(
        name = name,
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(ClearyRadius.md)),
        contentScale = ContentScale.FillWidth
    )
}

/**
 * One optional photo for a form: "Add photo" opens the phone's picker; once chosen it shows the file
 * name with a Remove button. [pickedName] is null while nothing is chosen.
 */
@Composable
fun PhotoPickRow(
    label: String,
    pickedName: String?,
    onPicked: (Uri, String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onPicked(uri, PhotoStore.displayName(context, uri) ?: "photo")
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (pickedName == null) label else "$label: $pickedName",
            style = MaterialTheme.typography.bodyMedium,
            color = if (pickedName == null) clearyMuted() else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        if (pickedName == null) {
            TextButton(onClick = { launcher.launch("image/*") }) { Text("Add photo") }
        } else {
            TextButton(onClick = onClear) { Text("Remove") }
        }
    }
}
